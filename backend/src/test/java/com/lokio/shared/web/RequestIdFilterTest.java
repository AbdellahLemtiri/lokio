package com.lokio.shared.web;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class RequestIdFilterTest {

	private final RequestIdFilter filter = new RequestIdFilter();

	@Test
	void generatesRequestIdWhenHeaderMissingAndClearsMdc() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<String> mdcInsideChain = new AtomicReference<>();

		FilterChain chain = (req, res) -> mdcInsideChain.set(MDC.get(RequestIdFilter.MDC_REQUEST_ID_KEY));

		filter.doFilter(request, response, chain);

		assertThat(mdcInsideChain.get()).isNotBlank();
		assertThat(response.getHeader(RequestIdFilter.REQUEST_ID_HEADER)).isEqualTo(mdcInsideChain.get());
		assertThat(MDC.get(RequestIdFilter.MDC_REQUEST_ID_KEY)).isNull();
	}

	@Test
	void propagatesProvidedRequestIdAndClearsMdc() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader(RequestIdFilter.REQUEST_ID_HEADER, "req-12345");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<String> mdcInsideChain = new AtomicReference<>();

		FilterChain chain = (req, res) -> mdcInsideChain.set(MDC.get(RequestIdFilter.MDC_REQUEST_ID_KEY));

		filter.doFilter(request, response, chain);

		assertThat(mdcInsideChain.get()).isEqualTo("req-12345");
		assertThat(response.getHeader(RequestIdFilter.REQUEST_ID_HEADER)).isEqualTo("req-12345");
		assertThat(MDC.get(RequestIdFilter.MDC_REQUEST_ID_KEY)).isNull();
	}
}
