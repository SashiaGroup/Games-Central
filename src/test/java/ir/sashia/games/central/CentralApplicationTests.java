package ir.sashia.games.central;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class CentralApplicationTests {

	@Test
	void usesIsolatedDatabaseAndLocalIsoTime(@Autowired DataSource dataSource,
	                                        @Autowired Clock clock,
	                                        @Autowired ObjectMapper mapper) throws Exception {
		try (var connection = dataSource.getConnection()) {
			assertThat(connection.getMetaData().getURL()).startsWith("jdbc:h2:mem:").doesNotContain("central-dev");
		}
		assertThat(clock.getZone()).isEqualTo(ZoneId.of("Asia/Tehran"));
		assertThat(ZoneId.systemDefault()).isEqualTo(clock.getZone());
		var date = LocalDateTime.of(2026, 12, 20, 23, 45, 12);
		assertThat(mapper.writeValueAsString(date)).isEqualTo("\"2026-12-20T23:45:12\"");
	}

}
