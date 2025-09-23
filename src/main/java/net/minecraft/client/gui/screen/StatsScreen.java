package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_447$class_4200$class_11772;
import net.minecraft.class_447$class_4200$class_11773;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.tab.GridScreenTab;
import net.minecraft.client.gui.tab.LoadingTab;
import net.minecraft.client.gui.tab.TabManager;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.ItemStackWidget;
import net.minecraft.client.gui.widget.TabNavigationWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.EntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatHandler;
import net.minecraft.stat.StatType;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen {
    private static final Text TITLE_TEXT = Text.translatable("gui.stats");
    static final Identifier SLOT_TEXTURE = Identifier.ofVanilla("container/slot");
    static final Identifier HEADER_TEXTURE = Identifier.ofVanilla("statistics/header");
    static final Identifier SORT_UP_TEXTURE = Identifier.ofVanilla("statistics/sort_up");
    static final Identifier SORT_DOWN_TEXTURE = Identifier.ofVanilla("statistics/sort_down");
    private static final Text DOWNLOADING_STATS_TEXT = Text.translatable("multiplayer.downloadingStats");
    static final Text NONE_TEXT = Text.translatable("stats.none");
    private static final Text GENERAL_BUTTON_TEXT = Text.translatable("stat.generalButton");
    private static final Text ITEM_BUTTON_TEXT = Text.translatable("stat.itemsButton");
    private static final Text MOBS_BUTTON_TEXT = Text.translatable("stat.mobsButton");
    protected final Screen parent;
    private static final int field_49520 = 280;
    final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this);
    private final TabManager tabManager = new TabManager(element -> {
        ClickableWidget var10000 = this.addDrawableChild(element);
    }, element -> this.remove(element));
    @Nullable
    private TabNavigationWidget tabNavigationWidget;
    final StatHandler statHandler;
    private boolean downloadingStats = true;

    public StatsScreen(Screen parent, StatHandler statHandler) {
        super(TITLE_TEXT);
        this.parent = parent;
        this.statHandler = statHandler;
    }

    @Override
    protected void init() {
        Text text = DOWNLOADING_STATS_TEXT;
        this.tabNavigationWidget = TabNavigationWidget.builder(this.tabManager, this.width)
            .tabs(
                new LoadingTab(this.getTextRenderer(), GENERAL_BUTTON_TEXT, text),
                new LoadingTab(this.getTextRenderer(), ITEM_BUTTON_TEXT, text),
                new LoadingTab(this.getTextRenderer(), MOBS_BUTTON_TEXT, text)
            )
            .build();
        this.addDrawableChild(this.tabNavigationWidget);
        this.layout.addFooter(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close()).width(200).build());
        this.tabNavigationWidget.setTabActive(0, true);
        this.tabNavigationWidget.setTabActive(1, false);
        this.tabNavigationWidget.setTabActive(2, false);
        this.layout.forEachChild(child -> {
            child.setNavigationOrder(1);
            this.addDrawableChild(child);
        });
        this.tabNavigationWidget.selectTab(0, false);
        this.refreshWidgetPositions();
        this.client.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Mode.REQUEST_STATS));
    }

    public void onStatsReady() {
        if (this.downloadingStats) {
            if (this.tabNavigationWidget != null) {
                this.remove(this.tabNavigationWidget);
            }

            this.tabNavigationWidget = TabNavigationWidget.builder(this.tabManager, this.width)
                .tabs(
                    new StatsScreen.StatisticsScreenTab(GENERAL_BUTTON_TEXT, new StatsScreen.GeneralStatsListWidget(this.client)),
                    new StatsScreen.StatisticsScreenTab(ITEM_BUTTON_TEXT, new StatsScreen.ItemStatsListWidget(this.client)),
                    new StatsScreen.StatisticsScreenTab(MOBS_BUTTON_TEXT, new StatsScreen.EntityStatsListWidget(this.client))
                )
                .build();
            this.setFocused(this.tabNavigationWidget);
            this.addDrawableChild(this.tabNavigationWidget);
            this.method_73414(1);
            this.method_73414(2);
            this.tabNavigationWidget.selectTab(0, false);
            this.refreshWidgetPositions();
            this.downloadingStats = false;
        }
    }

    private void method_73414(int i) {
        if (this.tabNavigationWidget != null) {
            boolean bl = this.tabNavigationWidget.getTabs().get(i) instanceof StatsScreen.StatisticsScreenTab statisticsScreenTab
                && !statisticsScreenTab.entryList.children().isEmpty();
            this.tabNavigationWidget.setTabActive(i, bl);
            if (bl) {
                this.tabNavigationWidget.setTabTooltip(i, null);
            } else {
                this.tabNavigationWidget.setTabTooltip(i, Tooltip.of(Text.translatable("gui.stats.none_found")));
            }
        }
    }

    @Override
    protected void refreshWidgetPositions() {
        if (this.tabNavigationWidget != null) {
            this.tabNavigationWidget.setWidth(this.width);
            this.tabNavigationWidget.init();
            int i = this.tabNavigationWidget.getNavigationFocus().getBottom();
            ScreenRect screenRect = new ScreenRect(0, i, this.width, this.height - this.layout.getFooterHeight() - i);
            this.tabNavigationWidget.getTabs().forEach(tab -> tab.forEachChild(clickableWidget -> clickableWidget.setHeight(screenRect.height())));
            this.tabManager.setTabArea(screenRect);
            this.layout.setHeaderHeight(i);
            this.layout.refreshPositions();
        }
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        return this.tabNavigationWidget != null && this.tabNavigationWidget.keyPressed(input) ? true : super.keyPressed(input);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED, Screen.FOOTER_SEPARATOR_TEXTURE, 0, this.height - this.layout.getFooterHeight(), 0.0F, 0.0F, this.width, 2, 32, 2
        );
    }

    @Override
    protected void renderDarkening(DrawContext context) {
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED, CreateWorldScreen.TAB_HEADER_BACKGROUND_TEXTURE, 0, 0, 0.0F, 0.0F, this.width, this.layout.getHeaderHeight(), 16, 16
        );
        this.renderDarkening(context, 0, this.layout.getHeaderHeight(), this.width, this.height);
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }

    static String getStatTranslationKey(Stat<Identifier> stat) {
        return "stat." + stat.getValue().toString().replace(':', '.');
    }

    @Environment(EnvType.CLIENT)
    class EntityStatsListWidget extends AlwaysSelectedEntryListWidget<StatsScreen.EntityStatsListWidget.Entry> {
        public EntityStatsListWidget(final MinecraftClient client) {
            super(client, StatsScreen.this.width, StatsScreen.this.layout.getContentHeight(), 33, 9 * 4);

            for (EntityType<?> entityType : Registries.ENTITY_TYPE) {
                if (StatsScreen.this.statHandler.getStat(Stats.KILLED.getOrCreateStat(entityType)) > 0
                    || StatsScreen.this.statHandler.getStat(Stats.KILLED_BY.getOrCreateStat(entityType)) > 0) {
                    this.addEntry(new StatsScreen.EntityStatsListWidget.Entry(entityType));
                }
            }
        }

        @Override
        public int getRowWidth() {
            return 280;
        }

        @Override
        protected void drawMenuListBackground(DrawContext context) {
        }

        @Override
        protected void drawHeaderAndFooterSeparators(DrawContext context) {
        }

        @Environment(EnvType.CLIENT)
        class Entry extends AlwaysSelectedEntryListWidget.Entry<StatsScreen.EntityStatsListWidget.Entry> {
            private final Text entityTypeName;
            private final Text killedText;
            private final Text killedByText;
            private final boolean killedAny;
            private final boolean killedByAny;

            public Entry(final EntityType<?> entityType) {
                this.entityTypeName = entityType.getName();
                int i = StatsScreen.this.statHandler.getStat(Stats.KILLED.getOrCreateStat(entityType));
                if (i == 0) {
                    this.killedText = Text.translatable("stat_type.minecraft.killed.none", this.entityTypeName);
                    this.killedAny = false;
                } else {
                    this.killedText = Text.translatable("stat_type.minecraft.killed", i, this.entityTypeName);
                    this.killedAny = true;
                }

                int j = StatsScreen.this.statHandler.getStat(Stats.KILLED_BY.getOrCreateStat(entityType));
                if (j == 0) {
                    this.killedByText = Text.translatable("stat_type.minecraft.killed_by.none", this.entityTypeName);
                    this.killedByAny = false;
                } else {
                    this.killedByText = Text.translatable("stat_type.minecraft.killed_by", this.entityTypeName, j);
                    this.killedByAny = true;
                }
            }

            @Override
            public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
                context.drawTextWithShadow(StatsScreen.this.textRenderer, this.entityTypeName, this.getContentX() + 2, this.getContentY() + 1, Colors.WHITE);
                context.drawTextWithShadow(
                    StatsScreen.this.textRenderer,
                    this.killedText,
                    this.getContentX() + 2 + 10,
                    this.getContentY() + 1 + 9,
                    this.killedAny ? Colors.ALTERNATE_WHITE : Colors.GRAY
                );
                context.drawTextWithShadow(
                    StatsScreen.this.textRenderer,
                    this.killedByText,
                    this.getContentX() + 2 + 10,
                    this.getContentY() + 1 + 9 * 2,
                    this.killedByAny ? Colors.ALTERNATE_WHITE : Colors.GRAY
                );
            }

            @Override
            public Text getNarration() {
                return Text.translatable("narrator.select", ScreenTexts.joinSentences(this.killedText, this.killedByText));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class GeneralStatsListWidget extends AlwaysSelectedEntryListWidget<StatsScreen.GeneralStatsListWidget.Entry> {
        public GeneralStatsListWidget(final MinecraftClient client) {
            super(client, StatsScreen.this.width, StatsScreen.this.layout.getContentHeight(), 33, 14);
            ObjectArrayList<Stat<Identifier>> objectArrayList = new ObjectArrayList<>(Stats.CUSTOM.iterator());
            objectArrayList.sort(Comparator.comparing(statx -> I18n.translate(StatsScreen.getStatTranslationKey(statx))));

            for (Stat<Identifier> stat : objectArrayList) {
                this.addEntry(new StatsScreen.GeneralStatsListWidget.Entry(stat));
            }
        }

        @Override
        public int getRowWidth() {
            return 280;
        }

        @Override
        protected void drawMenuListBackground(DrawContext context) {
        }

        @Override
        protected void drawHeaderAndFooterSeparators(DrawContext context) {
        }

        @Environment(EnvType.CLIENT)
        class Entry extends AlwaysSelectedEntryListWidget.Entry<StatsScreen.GeneralStatsListWidget.Entry> {
            private final Stat<Identifier> stat;
            private final Text displayName;

            Entry(final Stat<Identifier> stat) {
                this.stat = stat;
                this.displayName = Text.translatable(StatsScreen.getStatTranslationKey(stat));
            }

            private String getFormatted() {
                return this.stat.format(StatsScreen.this.statHandler.getStat(this.stat));
            }

            @Override
            public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
                int i = this.getContentMiddleY() - 9 / 2;
                int j = GeneralStatsListWidget.this.children().indexOf(this);
                int k = j % 2 == 0 ? Colors.WHITE : Colors.ALTERNATE_WHITE;
                context.drawTextWithShadow(StatsScreen.this.textRenderer, this.displayName, this.getContentX() + 2, i, k);
                String string = this.getFormatted();
                context.drawTextWithShadow(
                    StatsScreen.this.textRenderer, string, this.getContentRightEnd() - StatsScreen.this.textRenderer.getWidth(string) - 4, i, k
                );
            }

            @Override
            public Text getNarration() {
                return Text.translatable("narrator.select", Text.empty().append(this.displayName).append(ScreenTexts.SPACE).append(this.getFormatted()));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class ItemStatsListWidget extends ElementListWidget<class_447$class_4200$class_11772> {
        private static final int field_49524 = 18;
        private static final int field_49525 = 22;
        private static final int field_49526 = 1;
        private static final int field_49527 = 0;
        private static final int field_49528 = -1;
        private static final int field_49529 = 1;
        protected final List<StatType<Block>> blockStatTypes;
        protected final List<StatType<Item>> itemStatTypes;
        protected final Comparator<StatsScreen.ItemStatsListWidget.Entry> comparator = new StatsScreen.ItemStatsListWidget.ItemComparator();
        @Nullable
        protected StatType<?> selectedStatType;
        protected int listOrder;

        public ItemStatsListWidget(final MinecraftClient client) {
            super(client, StatsScreen.this.width, StatsScreen.this.layout.getContentHeight(), 33, 22);
            this.blockStatTypes = Lists.newArrayList();
            this.blockStatTypes.add(Stats.MINED);
            this.itemStatTypes = Lists.newArrayList(Stats.BROKEN, Stats.CRAFTED, Stats.USED, Stats.PICKED_UP, Stats.DROPPED);
            Set<Item> set = Sets.newIdentityHashSet();

            for (Item item : Registries.ITEM) {
                boolean bl = false;

                for (StatType<Item> statType : this.itemStatTypes) {
                    if (statType.hasStat(item) && StatsScreen.this.statHandler.getStat(statType.getOrCreateStat(item)) > 0) {
                        bl = true;
                    }
                }

                if (bl) {
                    set.add(item);
                }
            }

            for (Block block : Registries.BLOCK) {
                boolean bl2 = false;

                for (StatType<Block> statType2 : this.blockStatTypes) {
                    if (statType2.hasStat(block) && StatsScreen.this.statHandler.getStat(statType2.getOrCreateStat(block)) > 0) {
                        bl2 = true;
                    }
                }

                if (bl2) {
                    set.add(block.asItem());
                }
            }

            set.remove(Items.AIR);
            if (!set.isEmpty()) {
                this.addEntry(new class_447$class_4200$class_11773(this));

                for (Item item2 : set) {
                    this.addEntry(new StatsScreen.ItemStatsListWidget.Entry(item2));
                }
            }
        }

        @Override
        protected void drawMenuListBackground(DrawContext context) {
        }

        int getIconX(int index) {
            return 75 + 40 * index;
        }

        @Override
        public int getRowWidth() {
            return 280;
        }

        StatType<?> getStatType(int headerColumn) {
            return headerColumn < this.blockStatTypes.size()
                ? this.blockStatTypes.get(headerColumn)
                : this.itemStatTypes.get(headerColumn - this.blockStatTypes.size());
        }

        int getHeaderIndex(StatType<?> statType) {
            int i = this.blockStatTypes.indexOf(statType);
            if (i >= 0) {
                return i;
            }

            int j = this.itemStatTypes.indexOf(statType);
            return j >= 0 ? j + this.blockStatTypes.size() : -1;
        }

        protected void selectStatType(StatType<?> statType) {
            if (statType != this.selectedStatType) {
                this.selectedStatType = statType;
                this.listOrder = -1;
            } else if (this.listOrder == -1) {
                this.listOrder = 1;
            } else {
                this.selectedStatType = null;
                this.listOrder = 0;
            }

            this.method_73423(this.comparator);
        }

        protected void method_73423(Comparator<StatsScreen.ItemStatsListWidget.Entry> comparator) {
            List<StatsScreen.ItemStatsListWidget.Entry> list = this.method_73424();
            list.sort(comparator);
            this.clearEntriesExcept(this.children().getFirst());

            for (StatsScreen.ItemStatsListWidget.Entry entry : list) {
                this.addEntry(entry);
            }
        }

        private List<StatsScreen.ItemStatsListWidget.Entry> method_73424() {
            List<StatsScreen.ItemStatsListWidget.Entry> list = new ArrayList<>();
            this.children().forEach(entry -> {
                if (entry instanceof StatsScreen.ItemStatsListWidget.Entry entry2) {
                    list.add(entry2);
                }
            });
            return list;
        }

        @Override
        protected void drawHeaderAndFooterSeparators(DrawContext context) {
        }

        @Environment(EnvType.CLIENT)
        class Entry extends class_447$class_4200$class_11772 {
            private final Item item;
            private final StatsScreen.ItemStatsListWidget.Entry.ItemStackInSlotWidget field_62169;

            Entry(final Item item) {
                this.item = item;
                this.field_62169 = new StatsScreen.ItemStatsListWidget.Entry.ItemStackInSlotWidget(item.getDefaultStack());
            }

            protected Item getItem() {
                return this.item;
            }

            @Override
            public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
                this.field_62169.setPosition(this.getContentX(), this.getContentY());
                this.field_62169.render(context, mouseX, mouseY, deltaTicks);
                StatsScreen.ItemStatsListWidget itemStatsListWidget = ItemStatsListWidget.this;
                int i = itemStatsListWidget.children().indexOf(this);

                for (int j = 0; j < itemStatsListWidget.blockStatTypes.size(); j++) {
                    Stat<Block> stat;
                    if (this.item instanceof BlockItem blockItem) {
                        stat = itemStatsListWidget.blockStatTypes.get(j).getOrCreateStat(blockItem.getBlock());
                    } else {
                        stat = null;
                    }

                    this.render(context, stat, this.getContentX() + ItemStatsListWidget.this.getIconX(j), this.getContentMiddleY() - 9 / 2, i % 2 == 0);
                }

                for (int k = 0; k < itemStatsListWidget.itemStatTypes.size(); k++) {
                    this.render(
                        context,
                        itemStatsListWidget.itemStatTypes.get(k).getOrCreateStat(this.item),
                        this.getContentX() + ItemStatsListWidget.this.getIconX(k + itemStatsListWidget.blockStatTypes.size()),
                        this.getContentMiddleY() - 9 / 2,
                        i % 2 == 0
                    );
                }
            }

            protected void render(DrawContext context, @Nullable Stat<?> stat, int x, int y, boolean white) {
                Text text = stat == null ? StatsScreen.NONE_TEXT : Text.literal(stat.format(StatsScreen.this.statHandler.getStat(stat)));
                context.drawTextWithShadow(
                    StatsScreen.this.textRenderer, text, x - StatsScreen.this.textRenderer.getWidth(text), y, white ? Colors.WHITE : Colors.ALTERNATE_WHITE
                );
            }

            @Override
            public List<? extends Selectable> selectableChildren() {
                return List.of(this.field_62169);
            }

            @Override
            public List<? extends Element> children() {
                return List.of(this.field_62169);
            }

            @Environment(EnvType.CLIENT)
            class ItemStackInSlotWidget extends ItemStackWidget {
                ItemStackInSlotWidget(final ItemStack itemStack) {
                    super(ItemStatsListWidget.this.client, 1, 1, 18, 18, itemStack.getName(), itemStack, false, true);
                }

                @Override
                protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
                    context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, StatsScreen.SLOT_TEXTURE, Entry.this.getContentX(), Entry.this.getContentY(), 18, 18);
                    super.renderWidget(context, mouseX, mouseY, deltaTicks);
                }

                @Override
                protected void method_73392(DrawContext drawContext, int i, int j) {
                    super.method_73392(drawContext, Entry.this.getContentX() + 18, Entry.this.getContentY() + 18);
                }
            }
        }

        @Environment(EnvType.CLIENT)
        class ItemComparator implements Comparator<StatsScreen.ItemStatsListWidget.Entry> {
            public int compare(StatsScreen.ItemStatsListWidget.Entry entry, StatsScreen.ItemStatsListWidget.Entry entry2) {
                Item item = entry.getItem();
                Item item2 = entry2.getItem();
                int i;
                int j;
                if (ItemStatsListWidget.this.selectedStatType == null) {
                    i = 0;
                    j = 0;
                } else if (ItemStatsListWidget.this.blockStatTypes.contains(ItemStatsListWidget.this.selectedStatType)) {
                    StatType<Block> statType = (StatType<Block>)ItemStatsListWidget.this.selectedStatType;
                    i = item instanceof BlockItem ? StatsScreen.this.statHandler.getStat(statType, ((BlockItem)item).getBlock()) : -1;
                    j = item2 instanceof BlockItem ? StatsScreen.this.statHandler.getStat(statType, ((BlockItem)item2).getBlock()) : -1;
                } else {
                    StatType<Item> statType2 = (StatType<Item>)ItemStatsListWidget.this.selectedStatType;
                    i = StatsScreen.this.statHandler.getStat(statType2, item);
                    j = StatsScreen.this.statHandler.getStat(statType2, item2);
                }

                return i == j
                    ? ItemStatsListWidget.this.listOrder * Integer.compare(Item.getRawId(item), Item.getRawId(item2))
                    : ItemStatsListWidget.this.listOrder * Integer.compare(i, j);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class StatisticsScreenTab extends GridScreenTab {
        protected final EntryListWidget<?> entryList;

        public StatisticsScreenTab(final Text text, final EntryListWidget<?> entryList) {
            super(text);
            this.grid.add(entryList, 1, 1);
            this.entryList = entryList;
        }

        @Override
        public void refreshGrid(ScreenRect tabArea) {
            this.entryList.position(StatsScreen.this.width, StatsScreen.this.layout.getContentHeight(), StatsScreen.this.layout.getHeaderHeight());
            super.refreshGrid(tabArea);
        }
    }
}

