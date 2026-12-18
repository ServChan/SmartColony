package org.lts.smartcolony.client;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ColonyScreenLayoutTest {
    @Test void retainsWideLayoutWhenAllTabNamesFit() {
        var layout = ColonyScreenLayout.arrange(460, 46, 7);
        assertEquals(7, layout.tabs().stream().filter(t -> t.y() == 24).count());
        assertEquals(48, layout.contentTop());
    }

    @Test void wrapsLongTranslationsAndMovesContentAfterSecondRow() {
        var layout = ColonyScreenLayout.arrange(304, 52, 7);
        assertEquals(4, layout.tabs().stream().filter(t -> t.y() == 24).count());
        assertEquals(3, layout.tabs().stream().filter(t -> t.y() == 46).count());
        assertEquals(70, layout.contentTop());
        assertTrue(layout.tabs().stream().allMatch(t -> t.width() >= 62));
    }

    @Test void neverOverlapsContentOrOtherTabsAcrossSupportedWidths() {
        for (int w = 200; w <= 460; w++) {
            var layout = ColonyScreenLayout.arrange(w, 68, 7);
            List<ColonyScreenLayout.Tab> items = layout.tabs();
            for (int i = 0; i < items.size(); i++) {
                var a = items.get(i);
                assertTrue(a.x() >= 8 && a.x() + a.width() <= w - 8);
                assertTrue(a.y() + a.height() < layout.contentTop());
                for (int j = i + 1; j < items.size(); j++) {
                    var b = items.get(j);
                    assertTrue(a.y() != b.y() || a.x() + a.width() < b.x());
                }
            }
        }
    }
}
