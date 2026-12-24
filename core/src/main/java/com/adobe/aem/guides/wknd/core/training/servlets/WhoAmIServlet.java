package com.adobe.aem.guides.wknd.core.training.servlets;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

import javax.servlet.Servlet;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;

/**
 * DEMO (caching deep dive: personal content).
 *
 * The page that holds the "Training: personal greeting" component can be cached
 * by the CDN and the dispatcher, because it holds nothing personal. The browser
 * then calls {component path}.whoami.json, and only this small response is
 * personal. It is marked private and no-store so no shared cache keeps it,
 * and the dispatcher has a rule that never caches *.whoami.json.
 *
 * This is a resource-type servlet: Sling picks it from the resource type,
 * the "whoami" selector and the "json" extension of the URL.
 */
@Component(service = Servlet.class, property = {
        "sling.servlet.resourceTypes=wknd/components/training/personal-greeting",
        "sling.servlet.selectors=whoami",
        "sling.servlet.extensions=json",
        "sling.servlet.methods=GET"
})
public class WhoAmIServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        String userId = request.getResourceResolver().getUserID();
        String now = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        // Never store this in a shared cache (CDN, dispatcher) or the browser cache.
        response.setHeader("Cache-Control", "private, no-store, max-age=0");
        // Tells AEM's dispatcher not to cache this response.
        response.setHeader("Dispatcher", "no-cache");

        response.getWriter().write("{\"userId\":\"" + escape(userId) + "\",\"servedAt\":\"" + now + "\"}");
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
