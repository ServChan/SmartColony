package org.lts.smartcolony;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.lts.smartcolony.core.Blueprints;
import org.lts.smartcolony.core.Category;
import org.lts.smartcolony.core.Decree;
import org.lts.smartcolony.core.Diplomacy;
import org.lts.smartcolony.core.Reputation;
import org.lts.smartcolony.core.Role;
import org.lts.smartcolony.core.Schedule;

class TranslationsTest {
    private static final Pattern TOKEN = Pattern.compile("%%|%(?:(\\d+)\\$)?s");
    private static final Pattern KEY_LITERAL = Pattern.compile(
            "\"((?:smartcolony\\.[a-z0-9_]+|key\\.smartcolony)(?:\\.[a-z0-9_]+)+)\"");

    @Test
    void brazilianPortugueseCoversEveryEnglishKeyWithMatchingArguments() throws IOException {
        Map<String, String> english = catalog("en_us");
        Map<String, String> portuguese = catalog("pt_br");
        Set<String> missing = new HashSet<>(english.keySet());
        missing.removeAll(portuguese.keySet());
        assertTrue(missing.isEmpty(), () -> "Missing pt_br keys: " + missing);
        assertCompatible(english, portuguese, "pt_br");
    }

    @Test
    void existingLocalesKeepTheirKeysAndUseEnglishFallbackForNewMessages() throws IOException {
        Map<String, String> english = catalog("en_us");
        for (String locale : List.of("es_es", "es_mx", "ru_ru")) {
            Map<String, String> translated = catalog(locale);
            List<String> missing = english.keySet().stream()
                    .filter(key -> !translated.containsKey(key) && !allowsEnglishFallback(key))
                    .toList();
            assertTrue(missing.isEmpty(), () -> "Missing " + locale + " keys: " + missing);
            assertCompatible(english, translated, locale);
        }
    }

    private static boolean allowsEnglishFallback(String key) {
        // These messages had no translation key before the pt_br contribution.
        return key.startsWith("smartcolony.journal.")
                || key.startsWith("smartcolony.advisor.")
                || Set.of("smartcolony.command.role_auto", "smartcolony.command.item_count",
                        "smartcolony.command.market_entry").contains(key);
    }

    @Test
    void catalogIncludesLiteralTranslationKeysUsedByJava() throws IOException {
        Set<String> keys = catalog("en_us").keySet();
        try (Stream<Path> main = Files.walk(Path.of("src/main/java"));
                Stream<Path> client = Files.walk(Path.of("src/client/java"))) {
            for (Path path : Stream.concat(main, client).filter(file -> file.toString().endsWith(".java")).toList()) {
                var matcher = KEY_LITERAL.matcher(Files.readString(path));
                while (matcher.find()) {
                    String key = matcher.group(1);
                    if (!key.startsWith("smartcolony.bridge.")) {
                        assertTrue(keys.contains(key), key + " used in " + path.getFileName());
                    }
                }
            }
        }
    }

    @Test
    void catalogIncludesLabelsLookedUpByDomainIdentifier() throws IOException {
        Map<String, String> english = catalog("en_us");
        for (String blueprint : Blueprints.IDS) {
            assertNotNull(english.get("smartcolony.building." + blueprint), blueprint);
        }
        assertEnumLabels(english, "smartcolony.storage.", Category.values());
        assertEnumLabels(english, "smartcolony.role.", Role.values());
        assertEnumLabels(english, "smartcolony.status.", Reputation.Status.values());
        assertEnumLabels(english, "smartcolony.decree.focus.", Decree.Focus.values());
        assertEnumLabels(english, "smartcolony.ui.slot.", Schedule.Slot.values());
        assertEnumLabels(english, "smartcolony.diplomacy.action.", Diplomacy.Action.values());
        assertEnumLabels(english, "smartcolony.diplomacy.policy.", Diplomacy.Policy.values());
        assertEnumLabels(english, "smartcolony.diplomacy.stance.", Diplomacy.Stance.values());
        assertEnumLabels(english, "smartcolony.diplomacy.temper.", Diplomacy.Temper.values());
        assertEnumLabels(english, "smartcolony.diplomacy.treaty_name.", Diplomacy.Treaty.values());
    }

    private static void assertEnumLabels(Map<String, String> catalog, String prefix, Enum<?>[] values) {
        for (Enum<?> value : values) {
            String key = prefix + value.name().toLowerCase(Locale.ROOT);
            assertNotNull(catalog.get(key), key);
        }
    }

    private static void assertCompatible(Map<String, String> english, Map<String, String> translated, String locale) {
        for (Map.Entry<String, String> entry : translated.entrySet()) {
            String key = entry.getKey();
            String label = locale + ":" + key;
            assertNotNull(english.get(key), label + " has no English fallback");
            assertEquals(signature(english.get(key), "en_us:" + key), signature(entry.getValue(), label), label);
        }
    }

    private static Map<String, String> catalog(String locale) throws IOException {
        String asset = "/assets/smartcolony/lang/" + locale + ".json";
        var stream = TranslationsTest.class.getResourceAsStream(asset);
        assertNotNull(stream, asset);
        Map<String, String> messages = new LinkedHashMap<>();
        try (var reader = new JsonReader(new InputStreamReader(stream, StandardCharsets.UTF_8.newDecoder()))) {
            reader.beginObject();
            while (reader.hasNext()) {
                String key = reader.nextName();
                String label = locale + ":" + key;
                assertEquals(JsonToken.STRING, reader.peek(), label);
                String message = reader.nextString();
                assertTrue(!message.isBlank(), label + " is blank");
                assertNull(messages.putIfAbsent(key, message), label + " is duplicated");
            }
            reader.endObject();
            assertEquals(JsonToken.END_DOCUMENT, reader.peek(), asset);
        }
        return messages;
    }

    private record Signature(Set<Integer> arguments, int escapedPercents) {
    }

    private static Signature signature(String message, String label) {
        Set<Integer> arguments = new HashSet<>();
        int nextImplicitIndex = 1;
        int escapedPercents = 0;
        var matcher = TOKEN.matcher(message);
        for (int start = message.indexOf('%'); start >= 0; start = message.indexOf('%', matcher.end())) {
            assertTrue(matcher.region(start, message.length()).lookingAt(), label + " has invalid format: " + message);
            if (matcher.group().equals("%%")) {
                escapedPercents++;
            } else {
                String explicitIndex = matcher.group(1);
                int index = explicitIndex == null ? nextImplicitIndex++ : Integer.parseInt(explicitIndex);
                assertTrue(index > 0, label + " has a non-positive argument index");
                arguments.add(index);
            }
        }
        return new Signature(arguments, escapedPercents);
    }
}
