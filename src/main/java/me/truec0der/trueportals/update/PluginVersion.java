package me.truec0der.trueportals.update;

import org.json.simple.JSONObject;

import java.net.URI;
import java.util.List;

record PluginVersion(String version, URI url, List<String> info) {
    static PluginVersion fromJson(JSONObject json) {
        String version = (String) json.get("version");
        URI url = URI.create((String) json.get("url"));
        if (!"https".equalsIgnoreCase(url.getScheme())) {
            throw new IllegalArgumentException("Expected an HTTPS download URL");
        }
        List<String> info = json.get("info") instanceof List<?> lines
                ? lines.stream().map(Object::toString).toList()
                : List.of();
        return new PluginVersion(version, url, info);
    }
}
