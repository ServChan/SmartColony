package org.lts.smartcolony;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonPrimitive;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.lts.smartcolony.core.ColonyCodec;
import org.lts.smartcolony.core.ColonyData;
import org.lts.smartcolony.util.JournalText;

class JournalTextTest {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void legacySaveKeepsLiteralJournalEntries() {
        String save = """
                {"schemaVersion":1,"colonies":[{"id":"old","journal":["123 the village wall is finished"]}]}
                """;
        ColonyData colony = ColonyCodec.read(save).getFirst();

        assertTrue(colony.journalTranslations.isEmpty());
        assertEquals("123 the village wall is finished", colony.journal.getFirst());
        assertEquals("the village wall is finished", JournalText.decode(null, colony.journal.getFirst()).getString());
    }

    @Test
    void localizedEntryPersistsAlongsideEnglishAdvisorText() {
        String key = "smartcolony.journal.school_graduate";
        Object[] args = {JournalText.localized("farmer", "smartcolony.role.farmer"), 2};
        ColonyData colony = new ColonyData();
        colony.id = "colony";
        colony.log(24000, JournalText.english(key, args), JournalText.encode(key, args));

        ColonyData restored = ColonyCodec.read(ColonyCodec.write(List.of(colony))).getFirst();
        String line = restored.journal.getFirst();
        assertEquals("24000 school graduate: farmer, starts at skill level 2", line);
        Component localized = JournalText.decode(restored.journalTranslations.get(line), line);
        TranslatableContents entry = assertInstanceOf(TranslatableContents.class, localized.getContents());
        assertEquals(key, entry.getKey());
        Component role = assertInstanceOf(Component.class, entry.getArgs()[0]);
        assertEquals("smartcolony.role.farmer", assertInstanceOf(TranslatableContents.class, role.getContents()).getKey());
        assertEquals("2", entry.getArgs()[1]);
    }

    @Test
    void localizationIsRemovedWhenTheOldEntryExpires() {
        ColonyData colony = new ColonyData();
        colony.log(1, "first event", new JsonPrimitive("localized event"));
        for (int i = 0; i < 60; i++) {
            colony.log(i + 2, "another event");
        }

        assertEquals(60, colony.journal.size());
        assertTrue(colony.journalTranslations.isEmpty());
    }
}
