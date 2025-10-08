package com.dashboard.SOFFT.Dashboard;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"token.secret.key=testSecretKeyForJwtThatIsAtLeast256BitsLongForHS256Algorithm",
		"token.expiration=3600000"
})
class SofftDashboardApplicationTests {

	@Test
	void contextLoads() {
	}

}
