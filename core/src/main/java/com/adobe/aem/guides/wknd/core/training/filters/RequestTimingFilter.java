package com.adobe.aem.guides.wknd.core.training.filters;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

import org.apache.sling.api.SlingHttpServletRequest;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * DEMO (Module 4, performance, and the caching deep dive).
 * Logs how long AEM took to render each WKND page to logs/training.log.
 * Reload a page several times: every request reaches AEM on the local SDK.
 * Behind a dispatcher and CDN, a cached page never reaches this filter at all,
 * which is the point of caching.
 */
@Component(service = Filter.class, property = {
        "sling.filter.scope=REQUEST",
        "sling.filter.pattern=/content/wknd/.*",
        "service.ranking:Integer=-700"
})
public class RequestTimingFilter implements Filter {

    private static final Logger LOG = LoggerFactory.getLogger(RequestTimingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        long start = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            if (request instanceof SlingHttpServletRequest) {
                SlingHttpServletRequest slingRequest = (SlingHttpServletRequest) request;
                LOG.info("Training timing: {} {} rendered in {} ms",
                        slingRequest.getMethod(), slingRequest.getRequestURI(), ms);
            }
        }
    }

    @Override
    public void init(FilterConfig filterConfig) {
        // nothing to set up
    }

    @Override
    public void destroy() {
        // nothing to clean up
    }
}
