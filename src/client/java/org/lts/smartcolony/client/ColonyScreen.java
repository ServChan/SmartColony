package org.lts.smartcolony.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lts.smartcolony.colony.ColonyUi;
import org.lts.smartcolony.colony.ColonyView;
import org.lts.smartcolony.colony.Market;

public final class ColonyScreen extends Screen {
    private static final int BG_CONTAINER = 0xF00D141F;
    private static final int BG_HEADER = 0xFF182638;
    private static final int BORDER_PRIMARY = 0xFF2E435E;
    private static final int BG_SLOT = 0x80000000;
    private static final int ACCENT_CYAN = 0xFF00E5FF;
    private static final int ACCENT_GOLD = 0xFFFFC14D;
    private static final int TEXT_DIM = 0xFF8FA7BF;
    private static final int TEXT_NORMAL = 0xFFE0E0E0;
    private static final int STATUS_ON = 0xFF55FF55;
    private static final int STATUS_WARN = 0xFFFFC14D;
    private static final int STATUS_OFF = 0xFFFF5555;
    private static final String[] TABS = {"overview", "storage", "villagers", "journal", "market", "decrees", "neighbors"};
    private static final String[] POLICIES = {"auto", "peaceful", "warlike"};
    private static final String[] FOCUSES = {"balanced", "food", "defense", "build", "resources"};
    private static final Map<String, String> ROLE_ICONS = Map.ofEntries(
            Map.entry("idle", "minecraft:bread"), Map.entry("lumberjack", "minecraft:stone_axe"), Map.entry("miner", "minecraft:stone_pickaxe"),
            Map.entry("farmer", "minecraft:stone_hoe"), Map.entry("fisherman", "minecraft:fishing_rod"), Map.entry("herder", "minecraft:wheat"),
            Map.entry("builder", "minecraft:bricks"), Map.entry("guard", "minecraft:iron_sword"), Map.entry("teacher", "minecraft:book"),
            Map.entry("mason", "minecraft:stone_bricks"), Map.entry("beekeeper", "minecraft:honey_bottle"),
            Map.entry("alchemist", "minecraft:brewing_stand"), Map.entry("scribe", "minecraft:writable_book"),
            Map.entry("scout", "minecraft:compass"), Map.entry("medic", "minecraft:golden_apple"), Map.entry("porter", "minecraft:chest"));
    private static final Map<String, String> STORAGE_ICONS = Map.of(
            "wood", "minecraft:oak_log", "mining", "minecraft:cobblestone", "food", "minecraft:wheat",
            "animal", "minecraft:white_wool", "arsenal", "minecraft:iron_sword");

    private ColonyView view;
    private String tab;
    private final List<Button> tabButtons = new ArrayList<>();
    private CompletableFuture<Optional<ColonyView>> pending;
    private int ticks;
    private double scroll;
    private int contentHeight;
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private int contentTop;
    private int contentBottom;
    private int mouseX;
    private int mouseY;
    private ItemStack hoverStack = ItemStack.EMPTY;
    private final List<Chip> chips = new ArrayList<>();

    private record Chip(int x, int y, int w, int h, String command) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    public ColonyScreen(ColonyView view, String tab) {
        super(Component.translatable("smartcolony.ui.title"));
        this.view = view;
        this.tab = tab;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(460, width - 16);
        panelHeight = Math.min(300, height - 16);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        tabButtons.clear();
        int gap = 4;
        int tabWidth = (panelWidth - 16 - gap * (TABS.length - 1)) / TABS.length;
        int tabY = top + 24;
        for (int i = 0; i < TABS.length; i++) {
            String key = TABS[i];
            Component label = Component.translatable("smartcolony.ui.tab." + key);
            Button.Builder builder = Button.builder(label, b -> select(key))
                    .bounds(left + 8 + i * (tabWidth + gap), tabY, tabWidth, 18);
            if (font.width(label) > tabWidth - 8) {
                builder.tooltip(Tooltip.create(label));
            }
            Button button = builder.build();
            button.active = !key.equals(tab);
            tabButtons.add(addRenderableWidget(button));
        }
        contentTop = tabY + 24;
        contentBottom = top + panelHeight - 8;
    }

    private void select(String key) {
        tab = key;
        scroll = 0;
        for (int i = 0; i < TABS.length; i++) {
            tabButtons.get(i).active = !TABS[i].equals(key);
        }
    }

    @Override
    public void tick() {
        ticks++;
        if (pending != null && pending.isDone()) {
            pending.getNow(Optional.empty()).ifPresent(fresh -> view = fresh);
            pending = null;
        }
        if (ticks % 20 == 0 && pending == null && minecraft != null && minecraft.player != null) {
            IntegratedServer server = minecraft.getSingleplayerServer();
            if (server != null) {
                pending = ColonyUi.request(server, minecraft.player.getUUID());
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int visible = contentBottom - contentTop;
        scroll = Math.max(0, Math.min(Math.max(0, contentHeight - visible), scroll - scrollY * 24));
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        hoverStack = ItemStack.EMPTY;
        chips.clear();
        graphics.fill(left, top, left + panelWidth, top + panelHeight, BG_CONTAINER);
        graphics.outline(left, top, panelWidth, panelHeight, BORDER_PRIMARY);
        graphics.fill(left + 1, top + 1, left + panelWidth - 1, top + 20, BG_HEADER);
        Component title = Component.translatable("smartcolony.command.header", view.name());
        Component reputation = Component.translatable("smartcolony.ui.reputation", view.reputation(),
                Component.translatable("smartcolony.status." + view.status()));
        String reputationLabel = font.plainSubstrByWidth(reputation.getString(), panelWidth / 2);
        int reputationX = left + panelWidth - 8 - font.width(reputationLabel);
        graphics.text(font, font.plainSubstrByWidth(title.getString(), Math.max(0, reputationX - left - 16)),
                left + 8, top + 6, ACCENT_GOLD, true);
        graphics.text(font, reputationLabel, reputationX, top + 6, reputationColor(), false);
        int visible = contentBottom - contentTop;
        scroll = Math.max(0, Math.min(Math.max(0, contentHeight - visible), scroll));
        graphics.enableScissor(left + 4, contentTop, left + panelWidth - 4, contentBottom);
        int x = left + 10;
        int y = contentTop - (int) scroll;
        int w = panelWidth - 26;
        int end = switch (tab) {
            case "storage" -> storage(graphics, x, y, w);
            case "villagers" -> villagers(graphics, x, y, w);
            case "journal" -> journal(graphics, x, y, w);
            case "market" -> market(graphics, x, y, w);
            case "decrees" -> decrees(graphics, x, y, w);
            case "neighbors" -> neighbors(graphics, x, y, w);
            default -> overview(graphics, x, y, w);
        };
        graphics.disableScissor();
        contentHeight = end - y;
        if (contentHeight > visible) {
            int barX = left + panelWidth - 7;
            graphics.fill(barX, contentTop, barX + 3, contentBottom, BG_SLOT);
            int thumb = Math.max(16, visible * visible / contentHeight);
            int thumbY = contentTop + (int) ((visible - thumb) * (scroll / (contentHeight - visible)));
            graphics.fill(barX, thumbY, barX + 3, thumbY + thumb, BORDER_PRIMARY);
        }
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (!hoverStack.isEmpty()) {
            graphics.setTooltipForNextFrame(font, hoverStack, mouseX, mouseY);
        }
    }

    private int reputationColor() {
        return switch (view.status()) {
            case "enemy" -> STATUS_OFF;
            case "suspect" -> STATUS_WARN;
            case "ally" -> STATUS_ON;
            default -> TEXT_DIM;
        };
    }

    private int overview(GuiGraphicsExtractor graphics, int x, int y, int w) {
        graphics.text(font, Component.translatable("smartcolony.ui.population", view.members(), view.children(), view.beds(),
                view.buildings()), x, y, TEXT_NORMAL, false);
        y += 14;
        graphics.text(font, Component.translatable("smartcolony.ui.age", Component.translatable("smartcolony.age." + view.age())), x, y,
                "iron".equals(view.age()) ? STATUS_ON : TEXT_DIM, false);
        y += 14;
        Component hall = view.townHall() == 0
                ? Component.translatable("smartcolony.ui.townhall_none", view.townHallNeeds())
                : view.townHallNeeds() == 0 ? Component.translatable("smartcolony.ui.townhall_max", view.townHall(), 5)
                : Component.translatable("smartcolony.ui.townhall", view.townHall(), 5, view.townHallNeeds());
        graphics.text(font, hall, x, y, view.townHall() == 0 ? TEXT_DIM : TEXT_NORMAL, false);
        y += 14;
        org.lts.smartcolony.colony.Hall.Summary council = view.hall();
        if (council.head().isEmpty()) {
            graphics.text(font, Component.translatable("smartcolony.ui.head_none"), x, y, TEXT_DIM, false);
        } else {
            graphics.text(font, Component.translatable(council.headHoused() ? "smartcolony.ui.head_housed" : "smartcolony.ui.head",
                    council.head()), x, y, TEXT_NORMAL, false);
        }
        y += 14;
        if (council.containers() == 0) {
            graphics.text(font, Component.translatable("smartcolony.ui.treasury_none"), x, y, TEXT_DIM, false);
        } else {
            graphics.text(font, Component.translatable("smartcolony.ui.treasury", council.emeralds(), council.stacks(),
                    council.containers()), x, y, TEXT_NORMAL, false);
        }
        y += 14;
        String[] ward = view.hospital() == null ? new String[0] : view.hospital().split("\\|");
        int wardStage = ward.length >= 6 ? Integer.parseInt(ward[0]) : 0;
        if (wardStage == 0) {
            graphics.text(font, Component.translatable("smartcolony.ui.hospital_none", view.hospitalNeeds()), x, y, TEXT_DIM, false);
        } else {
            graphics.text(font, Component.translatable("smartcolony.ui.hospital", wardStage, 3, ward[1], ward[2], ward[3]), x, y,
                    TEXT_NORMAL, false);
            if (!"0".equals(ward[4])) {
                y += 14;
                graphics.text(font, Component.translatable("smartcolony.ui.hospital_cured", ward[4]), x, y, STATUS_ON, false);
            }
        }
        y += 16;
        if (view.tavern().built()) {
            graphics.text(font, Component.translatable("smartcolony.ui.tavern", view.tavern().meals(), view.tavern().travellers(),
                    view.tavern().settlers()), x, y - 2, view.tavern().open() ? TEXT_NORMAL : TEXT_DIM, false);
            y += 14;
        }
        if (view.children() > 0) {
            graphics.text(font, Component.translatable(view.kindergarten() ? "smartcolony.ui.kindergarten.yes" : "smartcolony.ui.kindergarten.no"),
                    x, y - 2, view.kindergarten() ? STATUS_ON : TEXT_DIM, false);
            y += 14;
        }
        if (view.graveyard().deaths() > 0) {
            graphics.text(font, Component.translatable("smartcolony.ui.graveyard", view.graveyard().deaths(), view.graveyard().buried(),
                    view.graveyard().recovered()), x, y - 2, TEXT_DIM, false);
            y += 14;
        }
        if (view.education().school()) {
            graphics.text(font, Component.translatable("smartcolony.ui.school", view.education().pupils(), view.education().lessons(),
                    view.education().graduates()), x, y - 2, STATUS_ON, false);
            y += 14;
            if (!view.education().byRole().isEmpty()) {
                StringBuilder list = new StringBuilder();
                for (ColonyView.RoleCount role : view.education().byRole()) {
                    list.append(list.isEmpty() ? "" : ", ").append(Component.translatable("smartcolony.role." + role.role()).getString())
                            .append(" ").append(role.count());
                }
                graphics.text(font, font.plainSubstrByWidth(Component.translatable("smartcolony.ui.graduates", list.toString()).getString(), w),
                        x, y - 2, TEXT_DIM, false);
                y += 14;
            }
        }
        if (view.education().barracks()) {
            graphics.text(font, Component.translatable("smartcolony.ui.barracks", view.education().drillSessions(),
                    view.education().drillArrows(), view.education().drillXp()), x, y - 2, STATUS_ON, false);
            y += 14;
        }
        y = heading(graphics, Component.translatable("smartcolony.ui.roles"), x, y);
        if (view.roles().isEmpty()) {
            graphics.text(font, Component.translatable("smartcolony.ui.empty"), x, y, TEXT_DIM, false);
            y += 14;
        }
        int columns = Math.max(1, w / 140);
        int columnWidth = w / columns;
        for (int i = 0; i < view.roles().size(); i++) {
            ColonyView.RoleCount role = view.roles().get(i);
            int cx = x + (i % columns) * columnWidth;
            int cy = y + (i / columns) * 20;
            item(graphics, ROLE_ICONS.getOrDefault(role.role(), "minecraft:bread"), 1, cx, cy);
            graphics.text(font, Component.translatable("smartcolony.role." + role.role()).append(": " + role.count()),
                    cx + 20, cy + 4, TEXT_NORMAL, false);
        }
        y += (view.roles().size() + columns - 1) / columns * 20 + 4;
        y = heading(graphics, Component.translatable("smartcolony.ui.storage"), x, y);
        for (ColonyView.Storage storage : view.storages()) {
            item(graphics, STORAGE_ICONS.get(storage.category()), 1, x, y);
            graphics.text(font, Component.translatable("smartcolony.storage." + storage.category()), x + 20, y + 4, TEXT_NORMAL, false);
            int barLeft = x + 130;
            int barRight = x + w - 40;
            bar(graphics, barLeft, y + 5, barRight, storage.percent() / 100.0, fillColor(storage.percent()));
            graphics.text(font, storage.percent() + "%", barRight + 6, y + 4, TEXT_DIM, false);
            y += 20;
        }
        y += 4;
        graphics.text(font, Component.translatable("smartcolony.command.food", view.food()), x, y, TEXT_NORMAL, false);
        y += 16;
        y = heading(graphics, Component.translatable("smartcolony.ui.construction"), x, y);
        if (view.project() == null) {
            graphics.text(font, Component.translatable("smartcolony.ui.project_none"), x, y, TEXT_DIM, false);
            y += 14;
        } else {
            graphics.text(font, Component.translatable("smartcolony.ui.project",
                    Component.translatable("smartcolony.building." + view.project()),
                    Component.translatable("smartcolony.phase." + view.phase())), x, y, TEXT_NORMAL, false);
            y += 14;
            for (String site : view.sites()) {
                String[] parts = site.split("\\|", 2);
                graphics.text(font, Component.translatable("smartcolony.ui.project",
                        Component.translatable("smartcolony.building." + parts[0]),
                        Component.translatable("smartcolony.phase." + parts[1])), x, y, TEXT_NORMAL, false);
                y += 14;
            }
            if (!view.missing().isEmpty()) {
                graphics.text(font, Component.translatable("smartcolony.ui.missing"), x, y + 4, STATUS_WARN, false);
                y = items(graphics, view.missing(), x + 80, y, w - 80);
            }
        }
        y += 4;
        y = heading(graphics, Component.translatable("smartcolony.ui.advisor_title"), x, y);
        switch (view.advisorState()) {
            case "off" -> {
                graphics.text(font, font.plainSubstrByWidth(Component.translatable("smartcolony.ui.advisor_off").getString(), w), x, y, TEXT_DIM, false);
                y += 14;
            }
            case "asking" -> {
                graphics.text(font, Component.translatable("smartcolony.ui.advisor_asking"), x, y, TEXT_DIM, false);
                y += 14;
            }
            case "error" -> {
                graphics.text(font, font.plainSubstrByWidth(Component.translatable("smartcolony.ui.advisor_error", view.advisorText()).getString(), w),
                        x, y, STATUS_WARN, false);
                y += 14;
            }
            default -> {
                String text = view.advisorText() == null || view.advisorText().isEmpty()
                        ? Component.translatable("smartcolony.ui.advisor_idle").getString() : view.advisorText();
                for (int line = 0; line < 3 && !text.isEmpty(); line++) {
                    String part = font.plainSubstrByWidth(text, w);
                    if (part.isEmpty()) {
                        break;
                    }
                    graphics.text(font, part, x, y, TEXT_NORMAL, false);
                    y += 12;
                    text = text.substring(part.length()).stripLeading();
                }
                y += 2;
            }
        }
        y += 4;
        y = heading(graphics, Component.translatable("smartcolony.ui.mine_title"), x, y);
        if (view.mine() == null) {
            graphics.text(font, Component.translatable("smartcolony.ui.mine_none"), x, y, TEXT_DIM, false);
            y += 14;
        } else {
            graphics.text(font, Component.translatable("smartcolony.ui.mine", view.mine(), view.mineProgress(), view.mineTotal()),
                    x, y, TEXT_NORMAL, false);
            y += 12;
            bar(graphics, x, y, x + w, view.mineTotal() == 0 ? 0 : view.mineProgress() / (double) view.mineTotal(), ACCENT_CYAN);
            y += 12;
        }
        y += 4;
        y = heading(graphics, Component.translatable("smartcolony.ui.wall_title"), x, y);
        if (view.wallMaterial() == null) {
            graphics.text(font, Component.translatable("smartcolony.ui.wall_none"), x, y, TEXT_DIM, false);
            y += 14;
        } else {
            Component material = Component.translatable(view.wallMaterial().equals("stone") ? "smartcolony.ui.wall_stone" : "smartcolony.ui.wall_wood");
            graphics.text(font, Component.translatable("smartcolony.ui.wall", material, view.wallBuilt(), view.wallTotal()), x, y, TEXT_NORMAL, false);
            y += 12;
            bar(graphics, x, y, x + w, view.wallTotal() == 0 ? 0 : view.wallBuilt() / (double) view.wallTotal(), ACCENT_GOLD);
            y += 12;
        }
        if (!view.requests().isEmpty()) {
            y += 4;
            y = heading(graphics, Component.translatable("smartcolony.ui.requests"), x, y);
            List<ColonyView.ItemCount> wanted = new ArrayList<>();
            for (String request : view.requests()) {
                wanted.add(new ColonyView.ItemCount(request, 1));
            }
            y = items(graphics, wanted, x, y, w);
        }
        return y;
    }

    private int storage(GuiGraphicsExtractor graphics, int x, int y, int w) {
        for (ColonyView.Storage storage : view.storages()) {
            item(graphics, STORAGE_ICONS.get(storage.category()), 1, x, y);
            graphics.text(font, Component.translatable("smartcolony.storage." + storage.category()), x + 20, y + 4, ACCENT_CYAN, false);
            Component percent = Component.literal(storage.percent() + "%");
            graphics.text(font, percent, x + w - font.width(percent), y + 4, fillColor(storage.percent()), false);
            y += 20;
            if (storage.items().isEmpty()) {
                graphics.text(font, Component.translatable("smartcolony.ui.empty"), x + 20, y, TEXT_DIM, false);
                y += 14;
            } else {
                y = items(graphics, storage.items(), x, y, w);
            }
            graphics.fill(x, y + 2, x + w, y + 3, BORDER_PRIMARY);
            y += 8;
        }
        return y;
    }

    private int villagers(GuiGraphicsExtractor graphics, int x, int y, int w) {
        if (view.villagers().isEmpty()) {
            graphics.text(font, Component.translatable("smartcolony.ui.empty"), x, y, TEXT_DIM, false);
            return y + 14;
        }
        for (ColonyView.Member member : view.villagers()) {
            String icon = member.hand().isEmpty() ? ROLE_ICONS.getOrDefault(member.role(), "minecraft:bread") : member.hand();
            item(graphics, icon, 1, x, y);
            Component name = member.baby() ? Component.translatable("smartcolony.ui.child")
                    : member.skill() > 0 ? Component.translatable("smartcolony.role." + member.role()).append(" ")
                    .append(Component.translatable("smartcolony.ui.skill", member.skill()))
                    : Component.translatable("smartcolony.role." + member.role());
            Component state;
            int color;
            if (member.baby()) {
                state = Component.translatable("smartcolony.ui.playing");
                color = TEXT_DIM;
            } else if (member.working()) {
                state = Component.translatable("smartcolony.ui.working");
                color = STATUS_ON;
            } else {
                state = Component.translatable("smartcolony.ui.resting");
                color = TEXT_DIM;
            }
            Component distance = Component.translatable("smartcolony.ui.distance", member.distance());
            int stateX = x + Math.max(110, 28 + font.width(name));
            int healthX = Math.max(x + 200, stateX + font.width(state) + 8);
            int distanceX = x + w - font.width(distance);
            if (healthX + 68 > distanceX) {
                y = wrappedText(graphics, name, x + 20, y + 4, w - 20, TEXT_NORMAL) + 4;
                stateX = x + 20;
                healthX = stateX + font.width(state) + 8;
            } else {
                graphics.text(font, name, x + 20, y + 4, TEXT_NORMAL, false);
            }
            graphics.text(font, state, stateX, y + 4, color, false);
            double health = member.maxHealth() <= 0 ? 0 : member.health() / member.maxHealth();
            int healthRight = Math.min(healthX + 60, distanceX - 8);
            if (healthRight > healthX) {
                bar(graphics, healthX, y + 5, healthRight, health, health > 0.6 ? STATUS_ON : health > 0.3 ? STATUS_WARN : STATUS_OFF);
            }
            if (distanceX < stateX + font.width(state) + 8) {
                y += 12;
            }
            graphics.text(font, distance, distanceX, y + 4, TEXT_DIM, false);
            y += 20;
        }
        return y;
    }

    private int journal(GuiGraphicsExtractor graphics, int x, int y, int w) {
        if (view.journal().isEmpty()) {
            graphics.text(font, Component.translatable("smartcolony.ui.empty"), x, y, TEXT_DIM, false);
            return y + 14;
        }
        for (Component entry : view.journal()) {
            y = wrappedText(graphics, entry, x, y, w, TEXT_NORMAL);
        }
        return y;
    }

    private int market(GuiGraphicsExtractor graphics, int x, int y, int w) {
        y = trader(graphics, x, y, w);
        if (!view.requests().isEmpty()) {
            y = heading(graphics, Component.translatable("smartcolony.ui.requests"), x, y);
            List<ColonyView.ItemCount> wanted = new ArrayList<>();
            for (String request : view.requests()) {
                wanted.add(new ColonyView.ItemCount(request, 1));
            }
            y = items(graphics, wanted, x, y, w) + 4;
        }
        y = heading(graphics, Component.translatable("smartcolony.ui.deals"), x, y);
        if (view.deals().isEmpty()) {
            graphics.text(font, Component.translatable("smartcolony.command.market_empty"), x, y, TEXT_DIM, false);
            return y + 14;
        }
        for (Market.Deal deal : view.deals()) {
            item(graphics, deal.sold(), deal.soldCount(), x, y);
            graphics.text(font, "->", x + 24, y + 4, TEXT_DIM, false);
            item(graphics, deal.bought(), deal.boughtCount(), x + 40, y);
            Component profession = Component.translatableWithFallback("entity.minecraft.villager." + deal.trader(), deal.trader());
            graphics.text(font, font.plainSubstrByWidth(profession.getString(), w - 70), x + 64, y + 4, TEXT_DIM, false);
            y += 20;
        }
        return y;
    }

    private int trader(GuiGraphicsExtractor graphics, int x, int y, int w) {
        ColonyView.TraderInfo info = view.trader();
        y = heading(graphics, Component.translatable("smartcolony.ui.trader"), x, y);
        if (!info.hired()) {
            Component state = Component.translatable(info.marketBuilt() ? "smartcolony.ui.trader_arriving" : "smartcolony.ui.trader_none");
            graphics.text(font, state, x, y, TEXT_DIM, false);
            return y + 18;
        }
        graphics.text(font, Component.translatable("smartcolony.ui.trader_hired"), x, y, STATUS_ON, false);
        y += 14;
        if (info.buys().isEmpty() && info.sells().isEmpty()) {
            graphics.text(font, Component.translatable("smartcolony.ui.trader_empty"), x, y, TEXT_DIM, false);
            return y + 18;
        }
        y = traderOffers(graphics, Component.translatable("smartcolony.ui.trader_buys"), info.buys(), x, y, w);
        y = traderOffers(graphics, Component.translatable("smartcolony.ui.trader_sells"), info.sells(), x, y, w);
        return y + 4;
    }

    private int traderOffers(GuiGraphicsExtractor graphics, Component title, List<ColonyView.TraderOffer> offers, int x, int y, int w) {
        if (offers.isEmpty()) {
            return y;
        }
        graphics.text(font, title, x, y, TEXT_NORMAL, false);
        y += 12;
        for (ColonyView.TraderOffer offer : offers) {
            item(graphics, offer.give(), offer.giveCount(), x, y);
            graphics.text(font, "->", x + 24, y + 4, TEXT_DIM, false);
            item(graphics, offer.result(), offer.resultCount(), x + 40, y);
            Component uses = Component.translatable("smartcolony.ui.trader_uses", offer.uses());
            graphics.text(font, uses, x + 64, y + 4, TEXT_DIM, false);
            y += 20;
        }
        return y + 2;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (getChildAt(event.x(), event.y()).isPresent()) {
            return super.mouseClicked(event, doubleClick);
        }
        if (event.y() >= contentTop && event.y() < contentBottom) {
            for (Chip chip : chips) {
                if (chip.contains(event.x(), event.y()) && minecraft != null && minecraft.player != null) {
                    minecraft.player.connection.sendCommand(chip.command());
                    ticks = 19;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private int chip(GuiGraphicsExtractor graphics, Component label, int x, int y, boolean active, String command) {
        int w = font.width(label) + 10;
        boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 14 && mouseY >= contentTop && mouseY < contentBottom;
        graphics.fill(x, y, x + w, y + 14, active ? 0xFF1E4A3A : hover ? 0xFF22364F : BG_SLOT);
        graphics.outline(x, y, w, 14, active ? STATUS_ON : hover ? ACCENT_CYAN : BORDER_PRIMARY);
        graphics.text(font, label, x + 5, y + 3, active ? STATUS_ON : TEXT_NORMAL, false);
        chips.add(new Chip(x, y, w, 14, command));
        return x + w + 4;
    }

    private int decrees(GuiGraphicsExtractor graphics, int x, int y, int w) {
        ColonyView.Society society = view.society();
        y = heading(graphics, Component.translatable("smartcolony.ui.decree.focus"), x, y);
        int cx = x;
        for (String focus : FOCUSES) {
            Component label = Component.translatable("smartcolony.decree.focus." + focus);
            if (cx + font.width(label) + 10 > x + w) {
                cx = x;
                y += 18;
            }
            cx = chip(graphics, label, cx, y, focus.equals(society.focus()), "colony decree focus " + focus);
        }
        y += 18;
        y = wrappedText(graphics, Component.translatable("smartcolony.decree.hint." + society.focus()), x, y, w, TEXT_DIM) + 4;
        y = heading(graphics, Component.translatable("smartcolony.ui.decree.zones", society.zones().size()), x, y);
        for (String zone : society.zones()) {
            graphics.text(font, Component.translatable("smartcolony.ui.decree.zone", zone), x, y, TEXT_NORMAL, false);
            y += 12;
        }
        cx = chip(graphics, Component.translatable("smartcolony.ui.decree.zone_add"), x, y, false, "colony decree zone add 8");
        Component removeZone = Component.translatable("smartcolony.ui.decree.zone_remove");
        if (cx + font.width(removeZone) + 10 > x + w) {
            cx = x;
            y += 18;
        }
        chip(graphics, removeZone, cx, y, false, "colony decree zone remove");
        y += 20;
        y = heading(graphics, Component.translatable("smartcolony.ui.decree.orders", society.orders().size()), x, y);
        if (society.orders().isEmpty()) {
            y = wrappedText(graphics, Component.translatable("smartcolony.ui.decree.orders_hint"), x, y, w, TEXT_DIM) + 2;
        } else {
            for (String order : society.orders()) {
                String[] parts = order.split("\\|");
                Item item = BuiltInRegistries.ITEM.getValue(Identifier.tryParse(parts[0]));
                y = wrappedText(graphics, Component.translatable("smartcolony.ui.decree.order", new ItemStack(item).getHoverName(),
                        parts[1], parts[2], parts[3]), x, y, w, TEXT_NORMAL);
            }
            chip(graphics, Component.translatable("smartcolony.ui.decree.order_cancel"), x, y, false, "colony order cancel");
            y += 20;
        }
        y = heading(graphics, Component.translatable("smartcolony.ui.decree.day"), x, y);
        graphics.text(font, Component.translatable("smartcolony.ui.slot." + society.slot()), x, y, TEXT_NORMAL, false);
        y += 12;
        graphics.text(font, Component.translatable(society.fed() ? "smartcolony.ui.decree.fed" : "smartcolony.ui.decree.not_fed"), x, y,
                society.fed() ? STATUS_ON : TEXT_DIM, false);
        y += 12;
        if (society.restDay()) {
            graphics.text(font, Component.translatable("smartcolony.ui.decree.rest_day"), x, y, STATUS_WARN, false);
            y += 12;
        }
        y += 4;
        y = heading(graphics, Component.translatable("smartcolony.ui.decree.world"), x, y);
        y = wrappedText(graphics, Component.translatable("smartcolony.ui.decree.discoveries", society.ores(), society.villages(),
                society.nests(), society.recruits()), x, y, w, TEXT_NORMAL);
        y = wrappedText(graphics, Component.translatable("smartcolony.ui.decree.logistics", society.caravans(), society.packAnimals()),
                x, y, w, TEXT_NORMAL);
        y = wrappedText(graphics, Component.translatable("smartcolony.ui.decree.safety", society.fires(), society.raids(), society.raidsWon(),
                society.snowCleared(), society.chores()), x, y, w, TEXT_NORMAL);
        y = wrappedText(graphics, Component.translatable("smartcolony.ui.decree.crafts", society.knowledge(), society.potions()),
                x, y, w, TEXT_NORMAL);
        StringBuilder built = new StringBuilder();
        for (String kind : society.specialists()) {
            built.append(built.isEmpty() ? "" : ", ").append(Component.translatable("smartcolony.building." + kind).getString());
        }
        return wrappedText(graphics, Component.translatable("smartcolony.ui.decree.workshops",
                built.isEmpty() ? "-" : built.toString()), x, y, w, TEXT_DIM) + 2;
    }

    private int neighbors(GuiGraphicsExtractor graphics, int x, int y, int w) {
        ColonyView.Relations relations = view.relations();
        y = heading(graphics, Component.translatable("smartcolony.ui.diplomacy.policy"), x, y);
        graphics.text(font, Component.translatable("smartcolony.ui.diplomacy.temper",
                Component.translatable("smartcolony.diplomacy.temper." + relations.temper())), x, y, TEXT_NORMAL, false);
        y += 13;
        int cx = x;
        for (String policy : POLICIES) {
            Component label = Component.translatable("smartcolony.diplomacy.policy." + policy);
            if (cx + font.width(label) + 10 > x + w) {
                cx = x;
                y += 18;
            }
            cx = chip(graphics, label, cx, y, policy.equals(relations.policy()), "colony diplomacy policy " + policy);
        }
        y += 18;
        y = wrappedText(graphics, Component.translatable("smartcolony.diplomacy.policy_hint." + relations.policy()),
                x, y, w, TEXT_DIM) + 4;
        if (!relations.missions().isEmpty()) {
            y = heading(graphics, Component.translatable("smartcolony.ui.diplomacy.missions", relations.missions().size()), x, y);
            for (String line : relations.missions()) {
                String[] parts = line.split("\\|");
                y = wrappedText(graphics, Component.translatable("smartcolony.ui.diplomacy.mission",
                        Component.translatable("smartcolony.mission.kind." + parts[0]), parts[1],
                        Component.translatable("smartcolony.mission.phase." + parts[2])), x, y, w, TEXT_NORMAL);
            }
            y += 4;
        }
        y = heading(graphics, Component.translatable("smartcolony.ui.diplomacy.neighbors", relations.neighbors().size()), x, y);
        if (relations.neighbors().isEmpty()) {
            return wrappedText(graphics, Component.translatable("smartcolony.ui.diplomacy.none"), x, y, w, TEXT_DIM) + 2;
        }
        for (ColonyView.Neighbor neighbor : relations.neighbors()) {
            graphics.fill(x - 2, y - 2, x + w, y - 1, BORDER_PRIMARY);
            Component stance = Component.translatable("smartcolony.diplomacy.stance." + neighbor.stance());
            Component treaty = Component.translatable("smartcolony.diplomacy.treaty_name." + neighbor.treaty());
            Component right = Component.translatable("smartcolony.ui.diplomacy.state", stance, treaty);
            int nameWidth = w - font.width(right) - 8;
            if (font.width(neighbor.name()) <= nameWidth) {
                graphics.text(font, neighbor.name(), x, y + 2, ACCENT_GOLD, false);
                graphics.text(font, right, x + w - font.width(right), y + 2, stanceColor(neighbor.stance()), false);
                y += 14;
            } else {
                y = wrappedText(graphics, Component.literal(neighbor.name()), x, y + 2, w, ACCENT_GOLD);
                y = wrappedText(graphics, right, x, y, w, stanceColor(neighbor.stance()));
            }
            graphics.text(font, Component.translatable("smartcolony.ui.diplomacy.about", neighbor.distance(),
                    Component.translatable("smartcolony.diplomacy.temper." + neighbor.temper())), x, y, TEXT_DIM, false);
            y += 12;
            y = opinion(graphics, "smartcolony.ui.diplomacy.opinion", neighbor.standing(), x, y, w);
            y = opinion(graphics, "smartcolony.ui.diplomacy.their_opinion", neighbor.theirStanding(), x, y, w);
            y = wrappedText(graphics, Component.translatable("smartcolony.ui.diplomacy.ledger", neighbor.trades(),
                    neighbor.gifts(), neighbor.visits(), neighbor.aid(), neighbor.raidsMade(), neighbor.raidsSuffered(), neighbor.killed(),
                    neighbor.lost()), x, y, w, TEXT_DIM);
            if (!neighbor.road().isEmpty()) {
                String[] road = neighbor.road().split("\\|");
                Component line = switch (road[0]) {
                    case "build" -> Component.translatable("smartcolony.ui.diplomacy.road.build", road[1], road[2], road[3], road[4]);
                    case "blocked" -> Component.translatable("smartcolony.ui.diplomacy.road.blocked");
                    default -> Component.translatable("smartcolony.ui.diplomacy.road.route");
                };
                y = wrappedText(graphics, line, x, y, w, ACCENT_CYAN);
            }
            if (!neighbor.reasons().isEmpty()) {
                StringBuilder line = new StringBuilder();
                for (String reason : neighbor.reasons()) {
                    String[] parts = reason.split("\\|");
                    line.append(line.isEmpty() ? "" : ", ").append(Component.translatable("smartcolony.diplomacy.reason." + parts[0]).getString())
                            .append(' ').append(signed(Integer.parseInt(parts[1])));
                }
                y = wrappedText(graphics, Component.translatable("smartcolony.ui.diplomacy.reasons", line.toString()), x, y, w, TEXT_DIM);
            }
            int shown = 0;
            for (String entry : neighbor.history()) {
                if (shown++ >= 4) {
                    break;
                }
                int space = entry.indexOf(' ');
                String day = space > 0 ? entry.substring(0, space) : "?";
                String event = space > 0 ? entry.substring(space + 1) : entry;
                String key = "smartcolony.diplomacy.event." + event;
                y = wrappedText(graphics, Component.translatable("smartcolony.ui.diplomacy.event", day,
                        Component.translatableWithFallback(key, event)), x + 6, y, w - 6, TEXT_NORMAL);
            }
            y += 2;
            cx = chip(graphics, Component.translatable("smartcolony.ui.diplomacy.send_envoy"), x, y, false,
                    "colony diplomacy envoy " + neighbor.id());
            if ("war".equals(neighbor.treaty())) {
                chip(graphics, Component.translatable("smartcolony.ui.diplomacy.sue_peace"), cx, y, false, "colony diplomacy peace " + neighbor.id());
            } else if (neighbor.road().isEmpty() || neighbor.road().startsWith("blocked")) {
                chip(graphics, Component.translatable("smartcolony.ui.diplomacy.build_road"), cx, y, false, "colony diplomacy road " + neighbor.id());
            }
            if (neighbor.away() > 0) {
                graphics.text(font, Component.translatable("smartcolony.ui.diplomacy.away", neighbor.away()), x + w - 90, y + 3, STATUS_WARN, false);
            }
            y += 22;
        }
        return y;
    }

    private void standingBar(GuiGraphicsExtractor graphics, int x0, int y, int x1, int standing) {
        graphics.fill(x0, y, x1, y + 6, BG_SLOT);
        int middle = (x0 + x1) / 2;
        int reach = (int) Math.round((x1 - x0) / 2.0 * Math.max(-100, Math.min(100, standing)) / 100.0);
        if (reach > 0) {
            graphics.fill(middle, y, middle + reach, y + 6, STATUS_ON);
        } else if (reach < 0) {
            graphics.fill(middle + reach, y, middle, y + 6, STATUS_OFF);
        }
        graphics.fill(middle, y - 1, middle + 1, y + 7, TEXT_NORMAL);
        graphics.outline(x0, y, x1 - x0, 6, BORDER_PRIMARY);
    }

    private int opinion(GuiGraphicsExtractor graphics, String key, int standing, int x, int y, int w) {
        Component label = Component.translatable(key, signed(standing));
        int barLeft = x + Math.max(150, font.width(label) + 8);
        int barRight = Math.min(x + w - 4, barLeft + 160);
        if (barRight - barLeft < 32) {
            y = wrappedText(graphics, label, x, y, w, TEXT_NORMAL);
            standingBar(graphics, x, y, x + Math.min(w, 160), standing);
            return y + 12;
        }
        graphics.text(font, label, x, y, TEXT_NORMAL, false);
        standingBar(graphics, barLeft, y + 1, barRight, standing);
        return y + 12;
    }

    private static String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }

    private static int stanceColor(String stance) {
        return switch (stance) {
            case "war" -> STATUS_OFF;
            case "hostile" -> STATUS_WARN;
            case "friendly", "allied" -> STATUS_ON;
            default -> TEXT_DIM;
        };
    }

    private int heading(GuiGraphicsExtractor graphics, Component text, int x, int y) {
        graphics.text(font, text, x, y, ACCENT_CYAN, false);
        return y + 13;
    }

    private int wrappedText(GuiGraphicsExtractor graphics, Component text, int x, int y, int w, int color) {
        for (FormattedCharSequence line : font.split(text, Math.max(1, w))) {
            graphics.text(font, line, x, y, color, false);
            y += 12;
        }
        return y;
    }

    private int items(GuiGraphicsExtractor graphics, List<ColonyView.ItemCount> list, int x, int y, int w) {
        int columns = Math.max(1, w / 22);
        for (int i = 0; i < list.size(); i++) {
            ColonyView.ItemCount entry = list.get(i);
            item(graphics, entry.item(), entry.count(), x + (i % columns) * 22, y + (i / columns) * 20);
        }
        return y + (list.size() + columns - 1) / columns * 20;
    }

    private void item(GuiGraphicsExtractor graphics, String id, int count, int x, int y) {
        ItemStack stack = stack(id);
        graphics.fill(x - 1, y - 1, x + 17, y + 17, BG_SLOT);
        graphics.fakeItem(stack, x, y);
        if (count > 1) {
            graphics.itemDecorations(font, stack, x, y, compact(count));
        }
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16 && mouseY >= contentTop && mouseY < contentBottom) {
            hoverStack = stack;
        }
    }

    private void bar(GuiGraphicsExtractor graphics, int x0, int y, int x1, double fraction, int color) {
        graphics.fill(x0, y, x1, y + 6, BG_SLOT);
        int filled = (int) Math.round((x1 - x0) * Math.max(0, Math.min(1, fraction)));
        if (filled > 0) {
            graphics.fill(x0, y, x0 + filled, y + 6, color);
        }
        graphics.outline(x0, y, x1 - x0, 6, BORDER_PRIMARY);
    }

    private static int fillColor(int percent) {
        return percent >= 90 ? STATUS_OFF : percent >= 70 ? STATUS_WARN : STATUS_ON;
    }

    private static String compact(int count) {
        return count >= 10000 ? count / 1000 + "k" : Integer.toString(count);
    }

    private static ItemStack stack(String id) {
        Identifier key = id == null ? null : Identifier.tryParse(id);
        Item item = key == null ? Items.BARRIER : BuiltInRegistries.ITEM.getValue(key);
        return new ItemStack(item == Items.AIR ? Items.BARRIER : item);
    }
}
