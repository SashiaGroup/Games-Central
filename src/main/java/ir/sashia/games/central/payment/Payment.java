package ir.sashia.games.central.payment;

import org.springframework.data.annotation.Id;

public record Payment(
        @Id
        Long id
) {
}
