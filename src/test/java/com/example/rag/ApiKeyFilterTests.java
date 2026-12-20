package com.example.rag;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class ApiKeyFilterTests {

	private int call(ApiKeyFilter filter, String path, String key) throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", path);
		request.setRequestURI(path);
		if (key != null) {
			request.addHeader(ApiKeyFilter.HEADER, key);
		}
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();
		filter.doFilter(request, response, chain);
		boolean passed = chain.getRequest() != null;
		return passed ? 200 : response.getStatus();
	}

	@Test
	void rejectsMissingKey() throws Exception {
		assertThat(call(new ApiKeyFilter("secret"), "/chat", null)).isEqualTo(401);
	}

	@Test
	void rejectsWrongKey() throws Exception {
		assertThat(call(new ApiKeyFilter("secret"), "/chat/stream", "nope")).isEqualTo(401);
	}

	@Test
	void acceptsCorrectKey() throws Exception {
		assertThat(call(new ApiKeyFilter("secret"), "/chat", "secret")).isEqualTo(200);
		assertThat(call(new ApiKeyFilter("secret"), "/chat/stream", "secret")).isEqualTo(200);
	}

	@Test
	void failsClosedWhenNoKeyConfigured() throws Exception {
		assertThat(call(new ApiKeyFilter(""), "/chat", "")).isEqualTo(401);
		assertThat(call(new ApiKeyFilter(""), "/chat", "anything")).isEqualTo(401);
	}

	@Test
	void healthEndpointStaysOpen() throws Exception {
		assertThat(call(new ApiKeyFilter("secret"), "/actuator/health", null)).isEqualTo(200);
	}

}
