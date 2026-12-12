package com.lokio.shared.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Servlet filter that extracts or generates an {@code X-Request-Id} header
 * and binds it to the SLF4J MDC under {@code requestId} for the request lifecycle.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

	public static final String REQUEST_ID_HEADER = "X-Request-Id";
	public static final String MDC_REQUEST_ID_KEY = "requestId";
	private static final int MAX_REQUEST_ID_LENGTH = 128;

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain
	) throws ServletException, IOException {
		String requestId = resolveRequestId(request.getHeader(REQUEST_ID_HEADER));
		MDC.put(MDC_REQUEST_ID_KEY, requestId);
		response.setHeader(REQUEST_ID_HEADER, requestId);
		try {
			filterChain.doFilter(request, response);
		} finally {
			MDC.remove(MDC_REQUEST_ID_KEY);
		}
	}

	private String resolveRequestId(String headerValue) {
		if (headerValue == null) {
			return UUID.randomUUID().toString();
		}
		String sanitized = headerValue.replaceAll("[\\r\\n]", "").trim();
		if (sanitized.isEmpty()) {
			return UUID.randomUUID().toString();
		}
		return sanitized.length() > MAX_REQUEST_ID_LENGTH
				? sanitized.substring(0, MAX_REQUEST_ID_LENGTH)
				: sanitized;
	}
}
	