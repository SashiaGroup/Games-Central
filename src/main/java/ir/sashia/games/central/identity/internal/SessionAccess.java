package ir.sashia.games.central.identity.internal;

import ir.sashia.games.central.game.GameAvailability;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class SessionAccess {
    private final GameAvailability games;
    private final EntityManager entities;
    private final Clock clock;

    @Transactional(readOnly = true)
    public boolean isActive(UUID gameId, UUID accountId, UUID sessionId) {
        return entities.createQuery("""
                select count(s) from Session s, Account a
                where s.id = :session and s.gameId = :game and s.accountId = :account
                  and s.revokedAt is null and s.expiresAt > :now
                  and a.id = s.accountId and a.gameId = s.gameId and a.status = :active
                  and not exists (select b.id from AccountBan b
                      where b.gameId = a.gameId and b.accountId = a.id and b.revokedAt is null
                        and b.startsAt <= :now and (b.endsAt is null or b.endsAt > :now))
                """, Long.class)
                .setParameter("session", sessionId)
                .setParameter("game", gameId)
                .setParameter("account", accountId)
                .setParameter("now", LocalDateTime.now(clock))
                .setParameter("active", Account.Status.ACTIVE)
                .getSingleResult() == 1 && games.isActive(gameId);
    }
}
