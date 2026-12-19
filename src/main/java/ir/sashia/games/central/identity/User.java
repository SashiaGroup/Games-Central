package ir.sashia.games.central.identity;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table(name = "users")
public record User(
        @Id
        Long id,
        String firstName,
        String lastName,
        Gender gender,
        @CreatedDate
        LocalDateTime createdAt
) {
}
