package net.minecraft.client.gui.screens.achievement;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen implements StatsUpdateListener {
    private static final Component PENDING_TEXT = new TranslatableComponent("multiplayer.downloadingStats");
    protected final Screen lastScreen;
    private GeneralStatisticsList statsList;
    ItemStatisticsList itemStatsList;
    private MobsStatisticsList mobsStatsList;
    final StatsCounter stats;
    @Nullable
    private ObjectSelectionList<?> activeList;
    private boolean isLoading = true;
    private static final int SLOT_TEX_SIZE = 128;
    private static final int SLOT_BG_SIZE = 18;
    private static final int SLOT_STAT_HEIGHT = 20;
    private static final int SLOT_BG_X = 1;
    private static final int SLOT_BG_Y = 1;
    private static final int SLOT_FG_X = 2;
    private static final int SLOT_FG_Y = 2;
    private static final int SLOT_LEFT_INSERT = 40;
    private static final int SLOT_TEXT_OFFSET = 5;
    private static final int SORT_NONE = 0;
    private static final int SORT_DOWN = -1;
    private static final int SORT_UP = 1;

    public StatsScreen(Screen screen, StatsCounter statsCounter) {
        super(new TranslatableComponent("gui.stats"));
        this.lastScreen = screen;
        this.stats = statsCounter;
    }

    protected void init() {
        this.isLoading = true;
        this.minecraft.getConnection().send((Packet)(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS)));
    }

    public void initLists() {
        this.statsList = new GeneralStatisticsList(this.minecraft);
        this.itemStatsList = new ItemStatisticsList(this.minecraft);
        this.mobsStatsList = new MobsStatisticsList(this.minecraft);
    }

    public void initButtons() {
        this.addRenderableWidget(new Button(this.width / 2 - 120, this.height - 52, 80, 20, new TranslatableComponent("stat.generalButton"), (buttonx) -> {
            this.setActiveList(this.statsList);
        }));
        Button button = (Button)this.addRenderableWidget(new Button(this.width / 2 - 40, this.height - 52, 80, 20, new TranslatableComponent("stat.itemsButton"), (buttonx) -> {
            this.setActiveList(this.itemStatsList);
        }));
        Button button2 = (Button)this.addRenderableWidget(new Button(this.width / 2 + 40, this.height - 52, 80, 20, new TranslatableComponent("stat.mobsButton"), (buttonx) -> {
            this.setActiveList(this.mobsStatsList);
        }));
        this.addRenderableWidget(new Button(this.width / 2 - 100, this.height - 28, 200, 20, CommonComponents.GUI_DONE, (buttonx) -> {
            this.minecraft.setScreen(this.lastScreen);
        }));
        if (this.itemStatsList.children().isEmpty()) {
            button.active = false;
        }

        if (this.mobsStatsList.children().isEmpty()) {
            button2.active = false;
        }

    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        if (this.isLoading) {
            this.renderBackground(poseStack);
            drawCenteredString(poseStack, this.font, PENDING_TEXT, this.width / 2, this.height / 2, 16777215);
            Font var10001 = this.font;
            String var10002 = LOADING_SYMBOLS[(int)(Util.getMillis() / 150L % (long)LOADING_SYMBOLS.length)];
            int var10003 = this.width / 2;
            int var10004 = this.height / 2;
            Objects.requireNonNull(this.font);
            drawCenteredString(poseStack, var10001, var10002, var10003, var10004 + 9 * 2, 16777215);
        } else {
            this.getActiveList().render(poseStack, i, j, f);
            drawCenteredString(poseStack, this.font, this.title, this.width / 2, 20, 16777215);
            super.render(poseStack, i, j, f);
        }

    }

    public void onStatsUpdated() {
        if (this.isLoading) {
            this.initLists();
            this.initButtons();
            this.setActiveList(this.statsList);
            this.isLoading = false;
        }

    }

    public boolean isPauseScreen() {
        return !this.isLoading;
    }

    @Nullable
    public ObjectSelectionList<?> getActiveList() {
        return this.activeList;
    }

    public void setActiveList(@Nullable ObjectSelectionList<?> objectSelectionList) {
        if (this.activeList != null) {
            this.removeWidget(this.activeList);
        }

        if (objectSelectionList != null) {
            this.addWidget(objectSelectionList);
            this.activeList = objectSelectionList;
        }

    }

    static String getTranslationKey(Stat<ResourceLocation> stat) {
        String var10000 = ((ResourceLocation)stat.getValue()).toString();
        return "stat." + var10000.replace(':', '.');
    }

    int getColumnX(int i) {
        return 115 + 40 * i;
    }

    void blitSlot(PoseStack poseStack, int i, int j, Item item) {
        this.blitSlotIcon(poseStack, i + 1, j + 1, 0, 0);
        this.itemRenderer.renderGuiItem(item.getDefaultInstance(), i + 2, j + 2);
    }

    void blitSlotIcon(PoseStack poseStack, int i, int j, int k, int l) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, STATS_ICON_LOCATION);
        blit(poseStack, i, j, this.getBlitOffset(), (float)k, (float)l, 18, 18, 128, 128);
    }

    @Environment(EnvType.CLIENT)
    class GeneralStatisticsList extends ObjectSelectionList<Entry> {
        public GeneralStatisticsList(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 10);
            ObjectArrayList<Stat<ResourceLocation>> objectArrayList = new ObjectArrayList(Stats.CUSTOM.iterator());
            objectArrayList.sort(Comparator.comparing((statx) -> {
                return I18n.get(StatsScreen.getTranslationKey(statx));
            }));
            ObjectListIterator var4 = objectArrayList.iterator();

            while(var4.hasNext()) {
                Stat<ResourceLocation> stat = (Stat)var4.next();
                this.addEntry(new Entry(stat));
            }

        }

        protected void renderBackground(PoseStack poseStack) {
            StatsScreen.this.renderBackground(poseStack);
        }

        @Environment(EnvType.CLIENT)
        private class Entry extends ObjectSelectionList.Entry<Entry> {
            private final Stat<ResourceLocation> stat;
            private final Component statDisplay;

            Entry(Stat<ResourceLocation> stat) {
                this.stat = stat;
                this.statDisplay = new TranslatableComponent(StatsScreen.getTranslationKey(stat));
            }

            private String getValueText() {
                return this.stat.format(StatsScreen.this.stats.getValue(this.stat));
            }

            public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                GuiComponent.drawString(poseStack, StatsScreen.this.font, this.statDisplay, k + 2, j + 1, i % 2 == 0 ? 16777215 : 9474192);
                String string = this.getValueText();
                GuiComponent.drawString(poseStack, StatsScreen.this.font, string, k + 2 + 213 - StatsScreen.this.font.width(string), j + 1, i % 2 == 0 ? 16777215 : 9474192);
            }

            public Component getNarration() {
                return new TranslatableComponent("narrator.select", new Object[]{(new TextComponent("")).append(this.statDisplay).append(" ").append(this.getValueText())});
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class ItemStatisticsList extends ObjectSelectionList<ItemRow> {
        protected final List<StatType<Block>> blockColumns = Lists.newArrayList();
        protected final List<StatType<Item>> itemColumns;
        private final int[] iconOffsets = new int[]{3, 4, 1, 2, 5, 6};
        protected int headerPressed = -1;
        protected final Comparator<ItemRow> itemStatSorter = new ItemRowComparator();
        @Nullable
        protected StatType<?> sortColumn;
        protected int sortOrder;

        public ItemStatisticsList(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 20);
            this.blockColumns.add(Stats.BLOCK_MINED);
            this.itemColumns = Lists.newArrayList((Object[])(Stats.ITEM_BROKEN, Stats.ITEM_CRAFTED, Stats.ITEM_USED, Stats.ITEM_PICKED_UP, Stats.ITEM_DROPPED));
            this.setRenderHeader(true, 20);
            Set<Item> set = Sets.newIdentityHashSet();
            Iterator var4 = Registry.ITEM.iterator();

            Item item2;
            boolean bl2;
            Iterator var7;
            StatType statType2;
            while(var4.hasNext()) {
                item2 = (Item)var4.next();
                bl2 = false;
                var7 = this.itemColumns.iterator();

                while(var7.hasNext()) {
                    statType2 = (StatType)var7.next();
                    if (statType2.contains(item2) && StatsScreen.this.stats.getValue(statType2.get(item2)) > 0) {
                        bl2 = true;
                    }
                }

                if (bl2) {
                    set.add(item2);
                }
            }

            var4 = Registry.BLOCK.iterator();

            while(var4.hasNext()) {
                Block block = (Block)var4.next();
                bl2 = false;
                var7 = this.blockColumns.iterator();

                while(var7.hasNext()) {
                    statType2 = (StatType)var7.next();
                    if (statType2.contains(block) && StatsScreen.this.stats.getValue(statType2.get(block)) > 0) {
                        bl2 = true;
                    }
                }

                if (bl2) {
                    set.add(block.asItem());
                }
            }

            set.remove(Items.AIR);
            var4 = set.iterator();

            while(var4.hasNext()) {
                item2 = (Item)var4.next();
                this.addEntry(new ItemRow(item2));
            }

        }

        protected void renderHeader(PoseStack poseStack, int i, int j, Tesselator tesselator) {
            if (!this.minecraft.mouseHandler.isLeftPressed()) {
                this.headerPressed = -1;
            }

            int n;
            for(n = 0; n < this.iconOffsets.length; ++n) {
                StatsScreen.this.blitSlotIcon(poseStack, i + StatsScreen.this.getColumnX(n) - 18, j + 1, 0, this.headerPressed == n ? 0 : 18);
            }

            int o;
            if (this.sortColumn != null) {
                n = StatsScreen.this.getColumnX(this.getColumnIndex(this.sortColumn)) - 36;
                o = this.sortOrder == 1 ? 2 : 1;
                StatsScreen.this.blitSlotIcon(poseStack, i + n, j + 1, 18 * o, 0);
            }

            for(n = 0; n < this.iconOffsets.length; ++n) {
                o = this.headerPressed == n ? 1 : 0;
                StatsScreen.this.blitSlotIcon(poseStack, i + StatsScreen.this.getColumnX(n) - 18 + o, j + 1 + o, 18 * this.iconOffsets[n], 18);
            }

        }

        public int getRowWidth() {
            return 375;
        }

        protected int getScrollbarPosition() {
            return this.width / 2 + 140;
        }

        protected void renderBackground(PoseStack poseStack) {
            StatsScreen.this.renderBackground(poseStack);
        }

        protected void clickedHeader(int i, int j) {
            this.headerPressed = -1;

            for(int k = 0; k < this.iconOffsets.length; ++k) {
                int l = i - StatsScreen.this.getColumnX(k);
                if (l >= -36 && l <= 0) {
                    this.headerPressed = k;
                    break;
                }
            }

            if (this.headerPressed >= 0) {
                this.sortByColumn(this.getColumn(this.headerPressed));
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }

        }

        private StatType<?> getColumn(int i) {
            return i < this.blockColumns.size() ? (StatType)this.blockColumns.get(i) : (StatType)this.itemColumns.get(i - this.blockColumns.size());
        }

        private int getColumnIndex(StatType<?> statType) {
            int i = this.blockColumns.indexOf(statType);
            if (i >= 0) {
                return i;
            } else {
                int j = this.itemColumns.indexOf(statType);
                return j >= 0 ? j + this.blockColumns.size() : -1;
            }
        }

        protected void renderDecorations(PoseStack poseStack, int i, int j) {
            if (j >= this.y0 && j <= this.y1) {
                ItemRow itemRow = (ItemRow)this.getHovered();
                int k = (this.width - this.getRowWidth()) / 2;
                if (itemRow != null) {
                    if (i < k + 40 || i > k + 40 + 20) {
                        return;
                    }

                    Item item = itemRow.getItem();
                    this.renderMousehoverTooltip(poseStack, this.getString(item), i, j);
                } else {
                    Component component = null;
                    int l = i - k;

                    for(int m = 0; m < this.iconOffsets.length; ++m) {
                        int n = StatsScreen.this.getColumnX(m);
                        if (l >= n - 18 && l <= n) {
                            component = this.getColumn(m).getDisplayName();
                            break;
                        }
                    }

                    this.renderMousehoverTooltip(poseStack, component, i, j);
                }

            }
        }

        protected void renderMousehoverTooltip(PoseStack poseStack, @Nullable Component component, int i, int j) {
            if (component != null) {
                int k = i + 12;
                int l = j - 12;
                int m = StatsScreen.this.font.width((FormattedText)component);
                this.fillGradient(poseStack, k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
                poseStack.pushPose();
                poseStack.translate(0.0, 0.0, 400.0);
                StatsScreen.this.font.drawShadow(poseStack, (Component)component, (float)k, (float)l, -1);
                poseStack.popPose();
            }
        }

        protected Component getString(Item item) {
            return item.getDescription();
        }

        protected void sortByColumn(StatType<?> statType) {
            if (statType != this.sortColumn) {
                this.sortColumn = statType;
                this.sortOrder = -1;
            } else if (this.sortOrder == -1) {
                this.sortOrder = 1;
            } else {
                this.sortColumn = null;
                this.sortOrder = 0;
            }

            this.children().sort(this.itemStatSorter);
        }

        @Environment(EnvType.CLIENT)
        private class ItemRowComparator implements Comparator<ItemRow> {
            ItemRowComparator() {
            }

            public int compare(ItemRow itemRow, ItemRow itemRow2) {
                Item item = itemRow.getItem();
                Item item2 = itemRow2.getItem();
                int k;
                int n;
                if (ItemStatisticsList.this.sortColumn == null) {
                    k = 0;
                    n = 0;
                } else {
                    StatType statType;
                    if (ItemStatisticsList.this.blockColumns.contains(ItemStatisticsList.this.sortColumn)) {
                        statType = ItemStatisticsList.this.sortColumn;
                        k = item instanceof BlockItem ? StatsScreen.this.stats.getValue(statType, ((BlockItem)item).getBlock()) : -1;
                        n = item2 instanceof BlockItem ? StatsScreen.this.stats.getValue(statType, ((BlockItem)item2).getBlock()) : -1;
                    } else {
                        statType = ItemStatisticsList.this.sortColumn;
                        k = StatsScreen.this.stats.getValue(statType, item);
                        n = StatsScreen.this.stats.getValue(statType, item2);
                    }
                }

                return k == n ? ItemStatisticsList.this.sortOrder * Integer.compare(Item.getId(item), Item.getId(item2)) : ItemStatisticsList.this.sortOrder * Integer.compare(k, n);
            }
        }

        @Environment(EnvType.CLIENT)
        private class ItemRow extends ObjectSelectionList.Entry<ItemRow> {
            private final Item item;

            ItemRow(Item item) {
                this.item = item;
            }

            public Item getItem() {
                return this.item;
            }

            public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                StatsScreen.this.blitSlot(poseStack, k + 40, j, this.item);

                int p;
                for(p = 0; p < StatsScreen.this.itemStatsList.blockColumns.size(); ++p) {
                    Stat stat2;
                    if (this.item instanceof BlockItem) {
                        stat2 = ((StatType)StatsScreen.this.itemStatsList.blockColumns.get(p)).get(((BlockItem)this.item).getBlock());
                    } else {
                        stat2 = null;
                    }

                    this.renderStat(poseStack, stat2, k + StatsScreen.this.getColumnX(p), j, i % 2 == 0);
                }

                for(p = 0; p < StatsScreen.this.itemStatsList.itemColumns.size(); ++p) {
                    this.renderStat(poseStack, ((StatType)StatsScreen.this.itemStatsList.itemColumns.get(p)).get(this.item), k + StatsScreen.this.getColumnX(p + StatsScreen.this.itemStatsList.blockColumns.size()), j, i % 2 == 0);
                }

            }

            protected void renderStat(PoseStack poseStack, @Nullable Stat<?> stat, int i, int j, boolean bl) {
                String string = stat == null ? "-" : stat.format(StatsScreen.this.stats.getValue(stat));
                GuiComponent.drawString(poseStack, StatsScreen.this.font, string, i - StatsScreen.this.font.width(string), j + 5, bl ? 16777215 : 9474192);
            }

            public Component getNarration() {
                return new TranslatableComponent("narrator.select", new Object[]{this.item.getDescription()});
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class MobsStatisticsList extends ObjectSelectionList<MobRow> {
        public MobsStatisticsList(Minecraft minecraft) {
            int var10002 = StatsScreen.this.width;
            int var10003 = StatsScreen.this.height;
            int var10005 = StatsScreen.this.height - 64;
            Objects.requireNonNull(StatsScreen.this.font);
            super(minecraft, var10002, var10003, 32, var10005, 9 * 4);
            Iterator var3 = Registry.ENTITY_TYPE.iterator();

            while(true) {
                EntityType entityType;
                do {
                    if (!var3.hasNext()) {
                        return;
                    }

                    entityType = (EntityType)var3.next();
                } while(StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED.get(entityType)) <= 0 && StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED_BY.get(entityType)) <= 0);

                this.addEntry(new MobRow(entityType));
            }
        }

        protected void renderBackground(PoseStack poseStack) {
            StatsScreen.this.renderBackground(poseStack);
        }

        @Environment(EnvType.CLIENT)
        private class MobRow extends ObjectSelectionList.Entry<MobRow> {
            private final Component mobName;
            private final Component kills;
            private final boolean hasKills;
            private final Component killedBy;
            private final boolean wasKilledBy;

            public MobRow(EntityType<?> entityType) {
                this.mobName = entityType.getDescription();
                int i = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED.get(entityType));
                if (i == 0) {
                    this.kills = new TranslatableComponent("stat_type.minecraft.killed.none", new Object[]{this.mobName});
                    this.hasKills = false;
                } else {
                    this.kills = new TranslatableComponent("stat_type.minecraft.killed", new Object[]{i, this.mobName});
                    this.hasKills = true;
                }

                int j = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED_BY.get(entityType));
                if (j == 0) {
                    this.killedBy = new TranslatableComponent("stat_type.minecraft.killed_by.none", new Object[]{this.mobName});
                    this.wasKilledBy = false;
                } else {
                    this.killedBy = new TranslatableComponent("stat_type.minecraft.killed_by", new Object[]{this.mobName, j});
                    this.wasKilledBy = true;
                }

            }

            public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                GuiComponent.drawString(poseStack, StatsScreen.this.font, this.mobName, k + 2, j + 1, 16777215);
                Font var10001 = StatsScreen.this.font;
                Component var10002 = this.kills;
                int var10003 = k + 2 + 10;
                int var10004 = j + 1;
                Objects.requireNonNull(StatsScreen.this.font);
                GuiComponent.drawString(poseStack, var10001, var10002, var10003, var10004 + 9, this.hasKills ? 9474192 : 6316128);
                var10001 = StatsScreen.this.font;
                var10002 = this.killedBy;
                var10003 = k + 2 + 10;
                var10004 = j + 1;
                Objects.requireNonNull(StatsScreen.this.font);
                GuiComponent.drawString(poseStack, var10001, var10002, var10003, var10004 + 9 * 2, this.wasKilledBy ? 9474192 : 6316128);
            }

            public Component getNarration() {
                return new TranslatableComponent("narrator.select", new Object[]{CommonComponents.joinForNarration(this.kills, this.killedBy)});
            }
        }
    }
}

