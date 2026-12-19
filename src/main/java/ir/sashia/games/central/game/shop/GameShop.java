package ir.sashia.games.central.game.shop;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "game_shop_items")
public record GameShop(
        @Id
        Long id
) {
}
