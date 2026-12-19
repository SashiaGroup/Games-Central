package ir.sashia.games.central.game.shop;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Table(name = "shop")
public record Shop(
        @Id
        Long id,
        Long gameId,
        Long itemId,
        BigDecimal price
) {
}
