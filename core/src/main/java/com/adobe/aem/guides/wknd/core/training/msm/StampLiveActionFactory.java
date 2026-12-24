package com.adobe.aem.guides.wknd.core.training.msm;

import java.util.Calendar;

import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.commons.json.JSONException;
import org.apache.sling.commons.json.io.JSONWriter;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.wcm.api.WCMException;
import com.day.cq.wcm.msm.api.ActionConfig;
import com.day.cq.wcm.msm.api.LiveAction;
import com.day.cq.wcm.msm.api.LiveActionFactory;
import com.day.cq.wcm.msm.api.LiveRelationship;

/**
 * DEMO (Module 7, Multi Site Manager): a custom synchronization action.
 *
 * The rollout configuration "Training: rollout and stamp" (ui.apps,
 * /apps/msm/wknd_training/rolloutconfigs/trainingRollout) runs the standard
 * content update and then this action, named "trainingStamp". It writes the
 * blueprint path and the rollout time onto each live copy page it touches.
 */
@Component(service = LiveActionFactory.class,
        property = { LiveActionFactory.LIVE_ACTION_NAME + "=" + StampLiveActionFactory.ACTION_NAME })
public class StampLiveActionFactory implements LiveActionFactory<LiveAction> {

    static final String ACTION_NAME = "trainingStamp";

    @Override
    public LiveAction createAction(Resource config) {
        return new StampLiveAction();
    }

    @Override
    public String createsAction() {
        return ACTION_NAME;
    }

    /** The action itself. Only the first execute method is used by current AEM versions. */
    private static final class StampLiveAction implements LiveAction {

        private static final Logger LOG = LoggerFactory.getLogger(StampLiveAction.class);

        @Override
        public void execute(Resource source, Resource target, LiveRelationship relation,
                boolean autoSave, boolean isResetRollout) throws WCMException {
            if (source == null || target == null || !"jcr:content".equals(target.getName())) {
                return; // stamp each page once, on its jcr:content
            }
            ModifiableValueMap properties = target.adaptTo(ModifiableValueMap.class);
            if (properties == null) {
                return;
            }
            properties.put("trainingRolledOutFrom", source.getParent() != null ? source.getParent().getPath() : source.getPath());
            properties.put("trainingRolledOutAt", Calendar.getInstance());
            LOG.info("Training MSM: stamped live copy {}", target.getPath());
            if (autoSave) {
                try {
                    target.getResourceResolver().commit();
                } catch (org.apache.sling.api.resource.PersistenceException e) {
                    throw new WCMException(e);
                }
            }
        }

        @Override
        public String getName() {
            return ACTION_NAME;
        }

        @Override
        @Deprecated
        public void execute(ResourceResolver resolver, LiveRelationship relation, ActionConfig config,
                boolean autoSave) throws WCMException {
            // legacy signature, not used
        }

        @Override
        @Deprecated
        public void execute(ResourceResolver resolver, LiveRelationship relation, ActionConfig config,
                boolean autoSave, boolean isResetRollout) throws WCMException {
            // legacy signature, not used
        }

        @Override
        @Deprecated
        public String getParameterName() {
            return null;
        }

        @Override
        @Deprecated
        public String[] getPropertiesNames() {
            return new String[0];
        }

        @Override
        @Deprecated
        public int getRank() {
            return 0;
        }

        @Override
        @Deprecated
        public String getTitle() {
            return "Training: stamp live copy";
        }

        @Override
        @Deprecated
        public void write(JSONWriter out) throws JSONException {
            // not used
        }
    }
}
