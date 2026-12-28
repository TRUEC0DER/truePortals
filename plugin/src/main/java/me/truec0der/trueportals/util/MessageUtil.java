package me.truec0der.trueportals.util;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class MessageUtil {
    private final Pattern placeholderPattern = Pattern.compile("%([a-z0-9_-]+)%");
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public Component create(String message) {
        if (message == null) return Component.empty();

        return miniMessage.deserialize(message);
    }

    public Component create(String message, Map<String, ?> placeholders) {
        if (message == null) return Component.empty();

        TagResolver.Builder resolver = TagResolver.builder();
        message = placeholderPattern.matcher(message).replaceAll(match -> {
            String name = match.group(1);
            Object value = placeholders.get(name);
            if (value instanceof Component component) {
                resolver.resolver(Placeholder.component(name, component));
                return "<" + name + ">";
            }
            return value == null ? match.group() : Matcher.quoteReplacement(value.toString());
        });
        return miniMessage.deserialize(message, resolver.build());
    }

    public String serialize(String message) {
        LegacyComponentSerializer serializer = LegacyComponentSerializer.builder().hexColors().build();
        return serializer.serialize(create(message));
    }

    public String serialize(String message, Map<String, String> placeholders) {
        LegacyComponentSerializer serializer = LegacyComponentSerializer.builder().hexColors().build();
        return serializer.serialize(create(message, placeholders));
    }
}
