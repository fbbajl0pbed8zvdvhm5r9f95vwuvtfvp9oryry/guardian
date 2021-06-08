package net.minecraft.client.gui.screens.achievement;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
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
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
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
    private StatsScreen.GeneralStatisticsList statsList;
    StatsScreen.ItemStatisticsList itemStatsList;
    private StatsScreen.MobsStatisticsList mobsStatsList;
    final StatsCounter stats;
    @Nullable
    private ObjectSelectionList<?> activeList;
    /**
     * When true, the game will be paused when the gui is shown
     */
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

    @Override
    protected void init() {
        this.isLoading = true;
        this.minecraft.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
    }

    public void initLists() {
        this.statsList = new StatsScreen.GeneralStatisticsList(this.minecraft);
        this.itemStatsList = new StatsScreen.ItemStatisticsList(this.minecraft);
        this.mobsStatsList = new StatsScreen.MobsStatisticsList(this.minecraft);
    }

    public void initButtons() {
        this.addRenderableWidget(
            new Button(
                this.width / 2 - 120, this.height - 52, 80, 20, new TranslatableComponent("stat.generalButton"), buttonx -> this.setActiveList(this.statsList)
            )
        );
        Button button = this.addRenderableWidget(
            new Button(
                this.width / 2 - 40, this.height - 52, 80, 20, new TranslatableComponent("stat.itemsButton"), buttonx -> this.setActiveList(this.itemStatsList)
            )
        );
        Button button2 = this.addRenderableWidget(
            new Button(
                this.width / 2 + 40, this.height - 52, 80, 20, new TranslatableComponent("stat.mobsButton"), buttonx -> this.setActiveList(this.mobsStatsList)
            )
        );
        this.addRenderableWidget(
            new Button(this.width / 2 - 100, this.height - 28, 200, 20, CommonComponents.GUI_DONE, buttonx -> this.minecraft.setScreen(this.lastScreen))
        );
        if (this.itemStatsList.children().isEmpty()) {
            button.active = false;
        }

        if (this.mobsStatsList.children().isEmpty()) {
            button2.active = false;
        }
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        if (this.isLoading) {
            this.renderBackground(matrixStack);
            drawCenteredString(matrixStack, this.font, PENDING_TEXT, this.width / 2, this.height / 2, 16777215);
            drawCenteredString(
                matrixStack,
                this.font,
                LOADING_SYMBOLS[(int)(Util.getMillis() / 150L % LOADING_SYMBOLS.length)],
                this.width / 2,
                this.height / 2 + 9 * 2,
                16777215
            );
        } else {
            this.getActiveList().render(matrixStack, mouseX, mouseY, partialTicks);
            drawCenteredString(matrixStack, this.font, this.title, this.width / 2, 20, 16777215);
            super.render(matrixStack, mouseX, mouseY, partialTicks);
        }
    }

    @Override
    public void onStatsUpdated() {
        if (this.isLoading) {
            this.initLists();
            this.initButtons();
            this.setActiveList(this.statsList);
            this.isLoading = false;
        }
    }

    @Override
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
        return "stat." + stat.getValue().toString().replace(':', '.');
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
        blit(poseStack, i, j, this.getBlitOffset(), k, l, 18, 18, 128, 128);
    }

    @Environment(EnvType.CLIENT)
    class GeneralStatisticsList extends ObjectSelectionList<StatsScreen.GeneralStatisticsList.Entry> {
        public GeneralStatisticsList(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 10);
            ObjectArrayList<Stat<ResourceLocation>> objectArrayList = new ObjectArrayList<>(Stats.CUSTOM.iterator());
            objectArrayList.sort(Comparator.comparing(statx -> I18n.get(StatsScreen.getTranslationKey(statx))));

            for (Stat<ResourceLocation> stat : objectArrayList) {
                this.addEntry(new StatsScreen.GeneralStatisticsList.Entry(stat));
            }
        }

        @Override
        protected void renderBackground(PoseStack matrixStack) {
            StatsScreen.this.renderBackground(matrixStack);
        }

        @Environment(EnvType.CLIENT)
        class Entry extends ObjectSelectionList.Entry<StatsScreen.GeneralStatisticsList.Entry> {
            private final Stat<ResourceLocation> stat;
            private final Component statDisplay;

            Entry(Stat<ResourceLocation> stat) {
                this.stat = stat;
                this.statDisplay = new TranslatableComponent(StatsScreen.getTranslationKey(stat));
            }

            private String getValueText() {
                return this.stat.format(StatsScreen.this.stats.getValue(this.stat));
            }

            @Override
            public void render(
                PoseStack matrixStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTicks
            ) {
                GuiComponent.drawString(matrixStack, StatsScreen.this.font, this.statDisplay, left + 2, top + 1, index % 2 == 0 ? 16777215 : 9474192);
                String string = this.getValueText();
                GuiComponent.drawString(
                    matrixStack,
                    StatsScreen.this.font,
                    string,
                    left + 2 + 213 - StatsScreen.this.font.width(string),
                    top + 1,
                    index % 2 == 0 ? 16777215 : 9474192
                );
            }

            @Override
            public Component getNarration() {
                return new TranslatableComponent("narrator.select", new TextComponent("").append(this.statDisplay).append(" ").append(this.getValueText()));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class ItemStatisticsList extends ObjectSelectionList<StatsScreen.ItemStatisticsList.ItemRow> {
        protected final List<StatType<Block>> blockColumns;
        protected final List<StatType<Item>> itemColumns;
        private final int[] iconOffsets = new int[]{3, 4, 1, 2, 5, 6};
        protected int headerPressed = -1;
        protected final Comparator<StatsScreen.ItemStatisticsList.ItemRow> itemStatSorter = new StatsScreen.ItemStatisticsList.ItemRowComparator();
        @Nullable
        protected StatType<?> sortColumn;
        protected int sortOrder;

        public ItemStatisticsList(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 20);
            this.blockColumns = Lists.newArrayList();
            this.blockColumns.add(Stats.BLOCK_MINED);
            this.itemColumns = Lists.newArrayList(Stats.ITEM_BROKEN, Stats.ITEM_CRAFTED, Stats.ITEM_USED, Stats.ITEM_PICKED_UP, Stats.ITEM_DROPPED);
            this.setRenderHeader(true, 20);
            Set<Item> set = Sets.newIdentityHashSet();

            for (Item item : Registry.ITEM) {
                boolean bl = false;

                for (StatType<Item> statType : this.itemColumns) {
                    if (statType.contains(item) && StatsScreen.this.stats.getValue(statType.get(item)) > 0) {
                        bl = true;
                    }
                }

                if (bl) {
                    set.add(item);
                }
            }

            for (Block block : Registry.BLOCK) {
                boolean bl2 = false;

                for (StatType<Block> statType2 : this.blockColumns) {
                    if (statType2.contains(block) && StatsScreen.this.stats.getValue(statType2.get(block)) > 0) {
                        bl2 = true;
                    }
                }

                if (bl2) {
                    set.add(block.asItem());
                }
            }

            set.remove(Items.AIR);

            for (Item item2 : set) {
                this.addEntry(new StatsScreen.ItemStatisticsList.ItemRow(item2));
            }
        }

        @Override
        protected void renderHeader(PoseStack matrixStack, int x, int y, Tesselator tessellator) {
            if (!this.minecraft.mouseHandler.isLeftPressed()) {
                this.headerPressed = -1;
            }

            for (int i = 0; i < this.iconOffsets.length; i++) {
                StatsScreen.this.blitSlotIcon(matrixStack, x + StatsScreen.this.getColumnX(i) - 18, y + 1, 0, this.headerPressed == i ? 0 : 18);
            }

            if (this.sortColumn != null) {
                int j = StatsScreen.this.getColumnX(this.getColumnIndex(this.sortColumn)) - 36;
                int k = this.sortOrder == 1 ? 2 : 1;
                StatsScreen.this.blitSlotIcon(matrixStack, x + j, y + 1, 18 * k, 0);
            }

            for (int l = 0; l < this.iconOffsets.length; l++) {
                int m = this.headerPressed == l ? 1 : 0;
                StatsScreen.this.blitSlotIcon(matrixStack, x + StatsScreen.this.getColumnX(l) - 18 + m, y + 1 + m, 18 * this.iconOffsets[l], 18);
            }
        }

        @Override
        public int getRowWidth() {
            return 375;
        }

        @Override
        protected int getScrollbarPosition() {
            return this.width / 2 + 140;
        }

        @Override
        protected void renderBackground(PoseStack matrixStack) {
            StatsScreen.this.renderBackground(matrixStack);
        }

        @Override
        protected void clickedHeader(int i, int j) {
            this.headerPressed = -1;

            for (int k = 0; k < this.iconOffsets.length; k++) {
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
            return i < this.blockColumns.size() ? this.blockColumns.get(i) : this.itemColumns.get(i - this.blockColumns.size());
        }

        private int getColumnIndex(StatType<?> statType) {
            int i = this.blockColumns.indexOf(statType);
            if (i >= 0) {
                return i;
            }

            int j = this.itemColumns.indexOf(statType);
            return j >= 0 ? j + this.blockColumns.size() : -1;
        }

        @Override
        protected void renderDecorations(PoseStack matrixStack, int mouseX, int mouseY) {
            if (mouseY >= this.y0 && mouseY <= this.y1) {
                StatsScreen.ItemStatisticsList.ItemRow itemRow = this.getHovered();
                int i = (this.width - this.getRowWidth()) / 2;
                if (itemRow != null) {
                    if (mouseX < i + 40 || mouseX > i + 40 + 20) {
                        return;
                    }

                    Item item = itemRow.getItem();
                    this.renderMousehoverTooltip(matrixStack, this.getString(item), mouseX, mouseY);
                } else {
                    Component component = null;
                    int j = mouseX - i;

                    for (int k = 0; k < this.iconOffsets.length; k++) {
                        int l = StatsScreen.this.getColumnX(k);
                        if (j >= l - 18 && j <= l) {
                            component = this.getColumn(k).getDisplayName();
                            break;
                        }
                    }

                    this.renderMousehoverTooltip(matrixStack, component, mouseX, mouseY);
                }
            }
        }

        protected void renderMousehoverTooltip(PoseStack poseStack, @Nullable Component component, int i, int j) {
            if (component != null) {
                int k = i + 12;
                int l = j - 12;
                int m = StatsScreen.this.font.width(component);
                this.fillGradient(poseStack, k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
                poseStack.pushPose();
                poseStack.translate(0.0, 0.0, 400.0);
                StatsScreen.this.font.drawShadow(poseStack, component, k, l, -1);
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
        class ItemRow extends ObjectSelectionList.Entry<StatsScreen.ItemStatisticsList.ItemRow> {
            private final Item item;

            ItemRow(Item item) {
                this.item = item;
            }

            public Item getItem() {
                return this.item;
            }

            @Override
            public void render(
                PoseStack matrixStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTicks
            ) {
                StatsScreen.this.blitSlot(matrixStack, left + 40, top, this.item);

                for (int i = 0; i < StatsScreen.this.itemStatsList.blockColumns.size(); i++) {
                    Stat<Block> stat;
                    if (this.item instanceof BlockItem) {
                        stat = StatsScreen.this.itemStatsList.blockColumns.get(i).get(((BlockItem)this.item).getBlock());
                    } else {
                        stat = null;
                    }

                    this.renderStat(matrixStack, stat, left + StatsScreen.this.getColumnX(i), top, index % 2 == 0);
                }

                for (int j = 0; j < StatsScreen.this.itemStatsList.itemColumns.size(); j++) {
                    this.renderStat(
                        matrixStack,
                        StatsScreen.this.itemStatsList.itemColumns.get(j).get(this.item),
                        left + StatsScreen.this.getColumnX(j + StatsScreen.this.itemStatsList.blockColumns.size()),
                        top,
                        index % 2 == 0
                    );
                }
            }

            protected void renderStat(PoseStack poseStack, @Nullable Stat<?> stat, int i, int j, boolean bl) {
                String string = stat == null ? "-" : stat.format(StatsScreen.this.stats.getValue(stat));
                GuiComponent.drawString(poseStack, StatsScreen.this.font, string, i - StatsScreen.this.font.width(string), j + 5, bl ? 16777215 : 9474192);
            }

            @Override
            public Component getNarration() {
                return new TranslatableComponent("narrator.select", this.item.getDescription());
            }
        }

        @Environment(EnvType.CLIENT)
        class ItemRowComparator implements Comparator<StatsScreen.ItemStatisticsList.ItemRow> {
            public int compare(StatsScreen.ItemStatisticsList.ItemRow itemRow, StatsScreen.ItemStatisticsList.ItemRow itemRow2) {
                Item item = itemRow.getItem();
                Item item2 = itemRow2.getItem();
                int i;
                int j;
                if (ItemStatisticsList.this.sortColumn == null) {
                    i = 0;
                    j = 0;
                } else if (ItemStatisticsList.this.blockColumns.contains(ItemStatisticsList.this.sortColumn)) {
                    StatType<Block> statType = (StatType<Block>)ItemStatisticsList.this.sortColumn;
                    i = item instanceof BlockItem ? StatsScreen.this.stats.getValue(statType, ((BlockItem)item).getBlock()) : -1;
                    j = item2 instanceof BlockItem ? StatsScreen.this.stats.getValue(statType, ((BlockItem)item2).getBlock()) : -1;
                } else {
                    StatType<Item> statType2 = (StatType<Item>)ItemStatisticsList.this.sortColumn;
                    i = StatsScreen.this.stats.getValue(statType2, item);
                    j = StatsScreen.this.stats.getValue(statType2, item2);
                }

                return i == j
                    ? ItemStatisticsList.this.sortOrder * Integer.compare(Item.getId(item), Item.getId(item2))
                    : ItemStatisticsList.this.sortOrder * Integer.compare(i, j);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class MobsStatisticsList extends ObjectSelectionList<StatsScreen.MobsStatisticsList.MobRow> {
        public MobsStatisticsList(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 9 * 4);

            for (EntityType<?> entityType : Registry.ENTITY_TYPE) {
                if (StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED.get(entityType)) > 0
                    || StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED_BY.get(entityType)) > 0) {
                    this.addEntry(new StatsScreen.MobsStatisticsList.MobRow(entityType));
                }
            }
        }

        @Override
        protected void renderBackground(PoseStack matrixStack) {
            StatsScreen.this.renderBackground(matrixStack);
        }

        @Environment(EnvType.CLIENT)
        class MobRow extends ObjectSelectionList.Entry<StatsScreen.MobsStatisticsList.MobRow> {
            private final Component mobName;
            private final Component kills;
            private final boolean hasKills;
            private final Component killedBy;
            private final boolean wasKilledBy;

            public MobRow(EntityType<?> entityType) {
                this.mobName = entityType.getDescription();
                int i = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED.get(entityType));
                if (i == 0) {
                    this.kills = new TranslatableComponent("stat_type.minecraft.killed.none", this.mobName);
                    this.hasKills = false;
                } else {
                    this.kills = new TranslatableComponent("stat_type.minecraft.killed", i, this.mobName);
                    this.hasKills = true;
                }

                int j = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED_BY.get(entityType));
                if (j == 0) {
                    this.killedBy = new TranslatableComponent("stat_type.minecraft.killed_by.none", this.mobName);
                    this.wasKilledBy = false;
                } else {
                    this.killedBy = new TranslatableComponent("stat_type.minecraft.killed_by", this.mobName, j);
                    this.wasKilledBy = true;
                }
            }

            @Override
            public void render(
                PoseStack matrixStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTicks
            ) {
                GuiComponent.drawString(matrixStack, StatsScreen.this.font, this.mobName, left + 2, top + 1, 16777215);
                GuiComponent.drawString(matrixStack, StatsScreen.this.font, this.kills, left + 2 + 10, top + 1 + 9, this.hasKills ? 9474192 : 6316128);
                GuiComponent.drawString(matrixStack, StatsScreen.this.font, this.killedBy, left + 2 + 10, top + 1 + 9 * 2, this.wasKilledBy ? 9474192 : 6316128);
            }

            @Override
            public Component getNarration() {
                return new TranslatableComponent("narrator.select", CommonComponents.joinForNarration(this.kills, this.killedBy));
            }
        }
    }
}

