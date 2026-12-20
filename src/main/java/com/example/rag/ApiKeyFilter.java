package com.example.rag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * First line of defence before the API is reachable from the internet: /chat requires the header
 * {@code X-API-Key} to match the configured key (env var APP_API_KEY). It fails closed: with no key
 * configured, every /chat call is rejected. /actuator/health stays open for load balancer health checks.
 *
 * A key inside a mobile app can be extracted, so this is a guard against casual abuse, not real user auth.
 */
@Component
public class ApiKeyFilter extends OncePerRequestFilter {

	static final String HEADER = "X-API-Key";

	private final byte[] expectedKey;

	public ApiKeyFilter(@Value("${app.api-key:}") String apiKey) {
		this.expectedKey = apiKey.getBytes(StandardCharsets.UTF_8);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getRequestURI();
		return !(path.equals("/chat") || path.startsWith("/chat/"));
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String provided = request.getHeader(HEADER);
		if (expectedKey.length > 0 && provided != null
				&& MessageDigest.isEqual(expectedKey, provided.getBytes(StandardCharsets.UTF_8))) {
			chain.doFilter(request, response);
			return;
		}
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.getWriter().write("{\"error\":\"missing or invalid API key\"}");
	}

}
