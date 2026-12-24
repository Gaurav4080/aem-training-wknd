package com.adobe.aem.guides.wknd.core.training.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

/**
 * DEMO (Modules 5 and 6, Dynamic Media).
 * Builds a Dynamic Media (Scene7) image URL from parts, so students can see that
 * size, format, quality and crop are instructions in the URL, not stored files.
 * The local SDK has no Dynamic Media, so the image shows only if the URL points
 * at a real Dynamic Media account.
 */
@Model(adaptables = Resource.class,
        resourceType = "wknd/components/training/dm-url",
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class DynamicMediaUrl {

    @ValueMapValue
    private String server;

    @ValueMapValue
    private String company;

    @ValueMapValue
    private String assetName;

    @ValueMapValue
    private String preset;

    @ValueMapValue
    private String width;

    @ValueMapValue
    private String format;

    @ValueMapValue
    private String quality;

    private String url;
    private final List<Map<String, String>> parts = new ArrayList<>();

    @PostConstruct
    protected void init() {
        String base = StringUtils.removeEnd(StringUtils.defaultIfBlank(server, "https://s7d1.scene7.com"), "/")
                + "/is/image/"
                + StringUtils.defaultIfBlank(company, "yourCompany") + "/"
                + StringUtils.defaultIfBlank(assetName, "yourAsset");
        addPart("Server", StringUtils.defaultIfBlank(server, "https://s7d1.scene7.com"),
                "The Dynamic Media delivery host (a CDN in front of the image server)");
        addPart("Company / asset", StringUtils.defaultIfBlank(company, "yourCompany") + "/"
                + StringUtils.defaultIfBlank(assetName, "yourAsset"), "One master file, published once");

        StringBuilder query = new StringBuilder();
        if (StringUtils.isNotBlank(preset)) {
            query.append('$').append(preset).append('$');
            addPart("$" + preset + "$", "image preset", "A named recipe set up by an admin");
        }
        appendParam(query, "wid", width, "Width in pixels");
        appendParam(query, "fmt", format, "Output format, such as webp, jpeg or avif");
        appendParam(query, "qlt", quality, "Compression quality, 1 to 100");
        url = query.length() > 0 ? base + "?" + query : base;
    }

    private void appendParam(StringBuilder query, String name, String value, String meaning) {
        if (StringUtils.isBlank(value)) {
            return;
        }
        if (query.length() > 0) {
            query.append('&');
        }
        query.append(name).append('=').append(value);
        addPart(name + "=" + value, name, meaning);
    }

    private void addPart(String part, String name, String meaning) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("part", part);
        row.put("name", name);
        row.put("meaning", meaning);
        parts.add(row);
    }

    public String getUrl() {
        return url;
    }

    public List<Map<String, String>> getParts() {
        return parts;
    }

    public boolean isConfigured() {
        return StringUtils.isNoneBlank(company, assetName);
    }
}
