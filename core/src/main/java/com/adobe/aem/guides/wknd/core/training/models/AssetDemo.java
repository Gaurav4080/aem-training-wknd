package com.adobe.aem.guides.wknd.core.training.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.jcr.Session;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import com.day.cq.dam.api.Asset;
import com.day.cq.dam.api.Rendition;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;

/**
 * DEMO (Module 2, Assets).
 * Part 1: read one asset through the Asset API: its metadata and its renditions.
 * Part 2: search the DAM with QueryBuilder, the same engine as the Assets search bar.
 */
@Model(adaptables = SlingHttpServletRequest.class,
        resourceType = "wknd/components/training/asset-demo",
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class AssetDemo {

    private static final String DEFAULT_SEARCH_ROOT = "/content/dam/wknd-shared";

    @ValueMapValue
    private String assetPath;

    @ValueMapValue
    private String searchText;

    @SlingObject
    private ResourceResolver resolver;

    @OSGiService
    private QueryBuilder queryBuilder;

    private Asset asset;
    private final List<Map<String, String>> renditions = new ArrayList<>();
    private final List<Map<String, String>> searchHits = new ArrayList<>();

    @PostConstruct
    protected void init() {
        if (StringUtils.isNotBlank(assetPath)) {
            Resource assetResource = resolver.getResource(assetPath);
            asset = assetResource != null ? assetResource.adaptTo(Asset.class) : null;
            if (asset != null) {
                for (Rendition rendition : asset.getRenditions()) {
                    Map<String, String> row = new HashMap<>();
                    row.put("name", rendition.getName());
                    row.put("mimeType", rendition.getMimeType());
                    row.put("sizeKb", String.valueOf(rendition.getSize() / 1024));
                    row.put("path", rendition.getPath());
                    renditions.add(row);
                }
            }
        }
        if (StringUtils.isNotBlank(searchText) && queryBuilder != null) {
            runSearch();
        }
    }

    private void runSearch() {
        Map<String, String> predicates = new HashMap<>();
        predicates.put("path", DEFAULT_SEARCH_ROOT);
        predicates.put("type", "dam:Asset");
        predicates.put("fulltext", searchText);
        predicates.put("orderby", "@jcr:content/jcr:lastModified");
        predicates.put("orderby.sort", "desc");
        predicates.put("p.limit", "5");

        Query query = queryBuilder.createQuery(PredicateGroup.create(predicates),
                resolver.adaptTo(Session.class));
        SearchResult result = query.getResult();
        for (Hit hit : result.getHits()) {
            try {
                Map<String, String> row = new HashMap<>();
                row.put("path", hit.getPath());
                row.put("title", StringUtils.defaultIfBlank(hit.getTitle(), hit.getPath()));
                searchHits.add(row);
            } catch (javax.jcr.RepositoryException e) {
                // skip a hit we cannot read
            }
        }
    }

    public boolean isAssetFound() {
        return asset != null;
    }

    public String getAssetPath() {
        return assetPath;
    }

    public String getName() {
        return asset != null ? asset.getName() : "";
    }

    public String getMimeType() {
        return asset != null ? asset.getMimeType() : "";
    }

    public String getTitle() {
        return asset != null ? StringUtils.defaultString(asset.getMetadataValue("dc:title")) : "";
    }

    public String getDescription() {
        return asset != null ? StringUtils.defaultString(asset.getMetadataValue("dc:description")) : "";
    }

    public String getWidth() {
        return asset != null ? StringUtils.defaultString(asset.getMetadataValue("tiff:ImageWidth")) : "";
    }

    public String getHeight() {
        return asset != null ? StringUtils.defaultString(asset.getMetadataValue("tiff:ImageLength")) : "";
    }

    /** The note written by the "Training: stamp metadata" workflow step, if it has run. */
    public String getTrainingNote() {
        return asset != null ? StringUtils.defaultString(asset.getMetadataValue("trainingNote")) : "";
    }

    public List<Map<String, String>> getRenditions() {
        return Collections.unmodifiableList(renditions);
    }

    public String getSearchText() {
        return searchText;
    }

    public String getSearchRoot() {
        return DEFAULT_SEARCH_ROOT;
    }

    public List<Map<String, String>> getSearchHits() {
        return Collections.unmodifiableList(searchHits);
    }
}
