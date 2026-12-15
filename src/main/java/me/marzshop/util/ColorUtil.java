package me.marzshop.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.List;

public final class ColorUtil {

    private static final LegacyComponentSerializer LEGACY_AMPERSAND =
            LegacyComponentSerializer.builder().character('&').build();

    private ColorUtil() {}

    public static Component colorize(String text) {
        if (text == null || text.isEmpty()) {
            return Component.empty();
        }
        return LEGACY_AMPERSAND.deserialize(text);
    }

    public static List<Component> colorizeList(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return List.of();
        }
        List<Component> out = new ArrayList<>(lines.size());
        for (String line : lines) {
            out.add(colorize(line));
        }
        return out;
    }

    public static String replacePlaceholders(String text, String... pairs) {
        if (text == null) {
            return "";
        }
        String result = text;
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            String key = pairs[i];
            String val = pairs[i + 1] != null ? pairs[i + 1] : "";
            result = result.replace(key, val);
        }
        return result;
    }
}
