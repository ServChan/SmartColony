package org.lts.smartcolony.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

public final class JournalText {
    private static final JsonObject ENGLISH = loadEnglish();

    private JournalText() {
    }

    public record Argument(String english, Component text) {
    }

    public static Argument localized(Object original, String key, Object... args) {
        return new Argument(String.valueOf(original), Component.translatableWithFallback(key, String.valueOf(original), args));
    }

    public static Argument localized(Object original, Component text) {
        return new Argument(String.valueOf(original), text);
    }

    public static Argument argument(String key, Object... args) {
        return new Argument(english(key, args), component(key, args));
    }

    public static String english(String key, Object[] args) {
        Object[] values = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            values[i] = args[i] instanceof Argument argument ? argument.english() : String.valueOf(args[i]);
        }
        return String.format(Locale.ROOT, ENGLISH.get(key).getAsString(), values);
    }

    public static JsonElement encode(String key, Object[] args) {
        return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, component(key, args)).getOrThrow();
    }

    private static Component component(String key, Object[] args) {
        Object[] values = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            values[i] = args[i] instanceof Argument argument ? argument.text() : String.valueOf(args[i]);
        }
        return Component.translatableWithFallback(key, ENGLISH.get(key).getAsString(), values);
    }

    public static Component decode(JsonElement encoded, String line) {
        if (encoded != null) {
            var result = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, encoded).result();
            if (result.isPresent()) {
                return result.get();
            }
        }
        int separator = line.indexOf(' ');
        return Component.literal(separator > 0 ? line.substring(separator + 1) : line);
    }

    private static JsonObject loadEnglish() {
        // Keep the advisor's journal in its original format regardless of the client's language.
        try (var reader = new InputStreamReader(Objects.requireNonNull(
                JournalText.class.getResourceAsStream("/assets/smartcolony/lang/en_us.json")), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read Smart Colony's English translations", exception);
        }
    }
}
