package ir.sashia.games.central;

import ir.sashia.games.central.audit.internal.AuditEntry;
import ir.sashia.games.central.catalog.internal.ItemDefinition;
import ir.sashia.games.central.game.internal.Game;
import ir.sashia.games.central.identity.internal.Account;
import ir.sashia.games.central.identity.internal.Credential;
import ir.sashia.games.central.inventory.internal.ItemStack;
import ir.sashia.games.central.player.internal.Player;
import ir.sashia.games.central.player.internal.PlayerProfile;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DomainPersistenceTests {

    @PersistenceContext
    private EntityManager em;

    @Test
    void recordsAuthenticatedAccountAndLeavesSystemActorEmpty() {
        var game = game("A");
        var actor = account(game, "first");
        var jwt = Jwt.withTokenValue("fixture").header("alg", "HS256")
                .subject(actor.getId().toString()).claim("game_id", game.getId().toString()).build();
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
        SecurityContextHolder.setContext(context);
        try {
            var entry = audit(game);
            em.clear();
            assertThat(em.find(AuditEntry.class, entry.getId()).getActorId()).isEqualTo(actor.getId());
            assertThat(entry.getCreatedAt()).isNotNull();
        } finally {
            SecurityContextHolder.clearContext();
        }
        assertThat(audit(game).getActorId()).isNull();
    }

    private AuditEntry audit(Game game) {
        return persist(AuditEntry.builder().gameId(game.getId()).targetId(game.getId())
                .action("UPDATE").targetType("GAME").correlationId(UUID.randomUUID()).build());
    }

    @Test
    void verifiesAllModulesAndMappings() {
        var modules = ApplicationModules.of(CentralApplication.class);
        modules.verify();
        assertThat(modules.stream().count()).isEqualTo(13);
        assertThat(em.getMetamodel().getEntities().stream()
                .filter(entity -> entity.getJavaType().getPackageName().startsWith("ir.sashia.games.central.")))
                .hasSize(42);
    }

    @Test
    void normalizesPersianTextOnWriteAndPreservesTechnicalValues() {
        var game = game("كيان");
        var owner = player(account(game, "first"));
        var profile = persist(PlayerProfile.builder()
                .gameId(game.getId()).playerId(owner.getId())
                .displayName("علي‌كيان۱۲۳").avatarKey("كيان").build());
        em.clear();

        assertThat(em.createNativeQuery("select display_name from player.player_profiles where id = ?1")
                .setParameter(1, profile.getId()).getSingleResult()).isEqualTo("علی‌کیان۱۲۳");
        var stored = em.find(PlayerProfile.class, profile.getId());
        assertThat(stored.getDisplayName()).isEqualTo("علی‌کیان۱۲۳");
        assertThat(stored.getAvatarKey()).isEqualTo("كيان");
        assertThat(stored.getTitle()).isNull();
        var storedGame = em.find(Game.class, game.getId());
        assertThat(storedGame.getName()).isEqualTo("کیان");
        assertThat(storedGame.getCode()).isEqualTo("كيان");
    }

    @Test
    void preservesLocalLoginTimeAfterReload() {
        var login = LocalDateTime.of(2026, 12, 20, 23, 45, 12);
        var account = persist(Account.builder().gameId(game("A").getId())
                .type(Account.Type.REGISTERED).status(Account.Status.ACTIVE)
                .onboardingKey("first").lastLoginAt(login).build());
        em.clear();

        var reloaded = em.find(Account.class, account.getId());
        assertThat(reloaded.getLastLoginAt()).isEqualTo(login);
        assertThat(reloaded.getCreatedAt()).isNotNull();
    }

    @Test
    void guestUpgradePreservesAccountAndPlayerAcrossReload() {
        var game = game("A");
        var guest = account(game, "first");
        var player = player(guest);
        var login = credential(guest, Credential.Provider.GUEST);
        em.remove(login);
        credential(guest, Credential.Provider.EMAIL);
        guest.upgradeGuest();
        em.flush();
        em.clear();

        assertThat(em.find(Account.class, guest.getId()).getType()).isEqualTo(Account.Type.REGISTERED);
        assertThat(em.find(Player.class, player.getId()).getAccountId()).isEqualTo(guest.getId());
    }

    @Test
    void sameLoginIsIndependentAcrossGamesButUniqueWithinOneGame() {
        var first = game("A");
        credential(account(first, "one"), Credential.Provider.EMAIL);
        credential(account(game("B"), "one"), Credential.Provider.EMAIL);
        var duplicate = account(first, "two");
        assertThatThrownBy(() -> credential(duplicate, Credential.Provider.EMAIL))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void rejectsItemFromAnotherGame() {
        var owner = player(account(game("A"), "first"));
        var item = persist(ItemDefinition.builder().gameId(game("B").getId())
                .code("potion").title("Potion").ownership(ItemDefinition.Ownership.STACKABLE).active(true).build());
        var stack = ItemStack.builder().gameId(owner.getGameId()).playerId(owner.getId())
                .itemId(item.getId()).quantity(1).build();
        assertThatThrownBy(() -> persist(stack)).isInstanceOf(ConstraintViolationException.class);
    }

    private Game game(String code) {
        return persist(Game.builder().code(code).name(code).status(Game.Status.ACTIVE).build());
    }

    private Account account(Game game, String key) {
        return persist(Account.builder().gameId(game.getId()).onboardingKey(key)
                .type(Account.Type.GUEST).status(Account.Status.ACTIVE).build());
    }

    private Credential credential(Account account, Credential.Provider provider) {
        return persist(Credential.builder().gameId(account.getGameId()).accountId(account.getId())
                .provider(provider).subject("same@example.test").secretHash("test-hash").build());
    }

    private Player player(Account account) {
        return persist(Player.builder().gameId(account.getGameId()).accountId(account.getId())
                .playerCode("one").status(Player.Status.ACTIVE).build());
    }

    private <T> T persist(T entity) {
        em.persist(entity);
        em.flush();
        return entity;
    }
}
