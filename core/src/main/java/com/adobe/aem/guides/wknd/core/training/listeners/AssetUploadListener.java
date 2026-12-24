package com.adobe.aem.guides.wknd.core.training.listeners;

import java.util.List;

import org.apache.sling.api.resource.observation.ResourceChange;
import org.apache.sling.api.resource.observation.ResourceChangeListener;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * DEMO (Modules 2 and 3): reacting to events instead of running a workflow.
 * Logs a line to logs/training.log each time a new asset is created in the DAM.
 * Upload an image in Assets, then watch:  tail -f crx-quickstart/logs/training.log
 */
@Component(service = ResourceChangeListener.class, property = {
        ResourceChangeListener.PATHS + "=glob:/content/dam/**/jcr:content",
        ResourceChangeListener.CHANGES + "=ADDED"
})
public class AssetUploadListener implements ResourceChangeListener {

    private static final Logger LOG = LoggerFactory.getLogger(AssetUploadListener.class);

    @Override
    public void onChange(List<ResourceChange> changes) {
        for (ResourceChange change : changes) {
            String assetPath = change.getPath().replace("/jcr:content", "");
            LOG.info("Training listener: new asset added at {} (by {})", assetPath, change.getUserId());
        }
    }
}
