package com.adobe.aem.guides.wknd.core.training.workflow;

import java.util.Calendar;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;

/**
 * DEMO (Module 3, workflows): a custom workflow process step.
 *
 * Add a "Process Step" to any workflow model and pick "Training: stamp metadata"
 * as its process. The step writes a note and a timestamp on the payload:
 * - an asset: into jcr:content/metadata (shows in the asset's Properties, Advanced tab)
 * - a page: into the page's jcr:content
 *
 * The text in the step's "Arguments" field becomes the note.
 */
@Component(service = WorkflowProcess.class,
        property = { "process.label=Training: stamp metadata" })
public class StampMetadataProcess implements WorkflowProcess {

    private static final Logger LOG = LoggerFactory.getLogger(StampMetadataProcess.class);
    private static final String RENDITIONS = "/jcr:content/renditions/";

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap args)
            throws WorkflowException {
        String payload = workItem.getWorkflowData().getPayload().toString();
        String note = StringUtils.defaultIfBlank(args.get("PROCESS_ARGS", String.class),
                "Processed by the AEM training workflow step");

        // Asset workflows often start on the original rendition: walk back up to the asset.
        String path = payload.contains(RENDITIONS) ? StringUtils.substringBefore(payload, RENDITIONS) : payload;

        ResourceResolver resolver = workflowSession.adaptTo(ResourceResolver.class);
        if (resolver == null) {
            throw new WorkflowException("No resource resolver for workflow session");
        }
        Resource target = resolver.getResource(path + "/jcr:content/metadata");
        if (target == null) {
            target = resolver.getResource(path + "/jcr:content");
        }
        if (target == null) {
            LOG.warn("Training workflow: nothing to stamp at {}", path);
            return;
        }

        ModifiableValueMap properties = target.adaptTo(ModifiableValueMap.class);
        if (properties == null) {
            throw new WorkflowException("Cannot write to " + target.getPath());
        }
        properties.put("trainingNote", note);
        properties.put("trainingProcessedAt", Calendar.getInstance());
        try {
            resolver.commit();
            LOG.info("Training workflow: stamped {} with '{}'", target.getPath(), note);
        } catch (PersistenceException e) {
            throw new WorkflowException("Could not save " + target.getPath(), e);
        }
    }
}
