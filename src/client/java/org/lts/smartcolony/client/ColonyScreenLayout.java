package org.lts.smartcolony.client;

import java.util.ArrayList;
import java.util.List;

record ColonyScreenLayout(List<Tab> tabs, int contentTop) {
    private static final int GAP = 4;
    private static final int INSET = 8;
    private static final int TAB_HEIGHT = 18;
    private static final int TAB_TOP = 24;
    private static final int ROW = TAB_HEIGHT + GAP;

    static ColonyScreenLayout arrange(int panelWidth, int longestLabel, int tabCount) {
        if (tabCount <= 0) throw new IllegalArgumentException("No tabs");
        int fullWidth = panelWidth - INSET * 2;
        int minimum = Math.max(24, longestLabel + 10);
        int columns = Math.min(tabCount, Math.max(1, (fullWidth + GAP) / (minimum + GAP)));
        int rows = (tabCount + columns - 1) / columns;
        int tabWidth = Math.max(1, (fullWidth - GAP * (columns - 1)) / columns);
        List<Tab> slots = new ArrayList<>(tabCount);
        for (int i = 0; i < tabCount; i++) {
            slots.add(new Tab(INSET + (i % columns) * (tabWidth + GAP), TAB_TOP + (i / columns) * ROW, tabWidth, TAB_HEIGHT));
        }
        return new ColonyScreenLayout(List.copyOf(slots), TAB_TOP + (rows - 1) * ROW + TAB_HEIGHT + 6);
    }

    record Tab(int x, int y, int width, int height) { }
}
