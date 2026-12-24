package com.adobe.aem.guides.wknd.core.training;

/**
 * DEMO (Module 1, environments): an OSGi service whose value comes from a run-mode
 * specific configuration. ui.config holds one value for all environments
 * (config/), one for author (config.author/) and one for publish (config.publish/).
 */
public interface GreetingService {

    /** The greeting configured for the environment this instance runs in. */
    String getGreeting();

    /** A label such as "author" or "publish", also from configuration. */
    String getEnvironmentLabel();
}
