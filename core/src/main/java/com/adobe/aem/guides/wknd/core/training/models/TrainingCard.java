package com.adobe.aem.guides.wknd.core.training.models;

import java.util.Calendar;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import com.adobe.aem.guides.wknd.core.training.GreetingService;
import com.adobe.cq.export.json.ComponentExporter;
import com.adobe.cq.export.json.ExporterConstants;
import com.day.cq.wcm.api.Page;

/**
 * DEMO (Module 1 stack, developer track, headless).
 *
 * One Sling Model serves two components:
 * - "Training: server-side card" renders it in HTL on the server.
 * - "Training: client-side card" renders the same data in the browser,
 *   by fetching this model as JSON: {component path}.model.json
 *
 * The @ValueMapValue fields come from the author's dialog (stored in the JCR),
 * the GreetingService comes from OSGi, and currentPage comes from Sling.
 */
@Model(adaptables = SlingHttpServletRequest.class,
        adapters = { TrainingCard.class, ComponentExporter.class },
        resourceType = { TrainingCard.RT_SERVER, TrainingCard.RT_CLIENT },
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME,
        extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class TrainingCard implements ComponentExporter {

    static final String RT_SERVER = "wknd/components/training/server-card";
    static final String RT_CLIENT = "wknd/components/training/client-card";

    @ValueMapValue
    private String title;

    @ValueMapValue
    private String text;

    @ScriptVariable(injectionStrategy = org.apache.sling.models.annotations.injectorspecific.InjectionStrategy.OPTIONAL)
    private Page currentPage;

    @SlingObject
    private Resource resource;

    @OSGiService
    private GreetingService greetingService;

    private String renderedAt;

    @PostConstruct
    protected void init() {
        renderedAt = String.format("%tT", Calendar.getInstance());
    }

    public String getTitle() {
        return StringUtils.defaultIfBlank(title, "Edit me: open the dialog and add a title");
    }

    public String getText() {
        return StringUtils.defaultString(text);
    }

    public String getPageTitle() {
        return currentPage != null ? currentPage.getTitle() : "";
    }

    public String getGreeting() {
        return greetingService != null ? greetingService.getGreeting() : "";
    }

    public String getEnvironment() {
        return greetingService != null ? greetingService.getEnvironmentLabel() : "";
    }

    /** Server time when the model was built: shows whether a response came from cache. */
    public String getRenderedAt() {
        return renderedAt;
    }

    public String getJsonUrl() {
        return resource.getPath() + ".model.json";
    }

    @Override
    public String getExportedType() {
        return resource.getResourceType();
    }
}
