package com.adobe.aem.guides.wknd.core.training.impl;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import com.adobe.aem.guides.wknd.core.training.GreetingService;

/**
 * DEMO (Module 1): an OSGi component with a typed configuration.
 * Open /system/console/configMgr and search for "Training: greeting" to see
 * the value AEM picked for this run mode.
 */
@Component(service = GreetingService.class)
@Designate(ocd = GreetingServiceImpl.Config.class)
public class GreetingServiceImpl implements GreetingService {

    @ObjectClassDefinition(name = "Training: greeting service",
            description = "Demo configuration that differs per run mode (author or publish).")
    public @interface Config {

        @AttributeDefinition(name = "Greeting")
        String greeting() default "Hello from AEM (no run-mode config found)";

        @AttributeDefinition(name = "Environment label")
        String environment_label() default "unknown";
    }

    private String greeting;
    private String environmentLabel;

    @Activate
    @Modified
    protected void activate(Config config) {
        this.greeting = config.greeting();
        this.environmentLabel = config.environment_label();
    }

    @Override
    public String getGreeting() {
        return greeting;
    }

    @Override
    public String getEnvironmentLabel() {
        return environmentLabel;
    }
}
