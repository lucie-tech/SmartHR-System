package Smart_HR.Employee;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:postgresql://localhost:5432/smarthr_db",
		"spring.datasource.username=lucie",
		"spring.datasource.password=Lucy1234",
		"spring.datasource.driver-class-name=org.postgresql.Driver",
		"spring.jpa.hibernate.ddl-auto=update"
})
class EmployeeApplicationTests {

	@Test
	void contextLoads() {
	}
}