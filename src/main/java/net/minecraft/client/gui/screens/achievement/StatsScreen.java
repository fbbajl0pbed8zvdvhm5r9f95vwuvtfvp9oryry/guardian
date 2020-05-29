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
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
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
    protected final Screen lastScreen;
    private GeneralStatisticsList statsList;
    private ItemStatisticsList itemStatsList;
    private MobsStatisticsList mobsStatsList;
    private final StatsCounter stats;
    @Nullable
    private ObjectSelectionList<?> activeList;
    private boolean isLoading = true;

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
        this.addButton(new Button(this.width / 2 - 120, this.height - 52, 80, 20, new TranslatableComponent("stat.generalButton"), (buttonx) -> {
            this.setActiveList(this.statsList);
        }));
        Button button = (Button)this.addButton(new Button(this.width / 2 - 40, this.height - 52, 80, 20, new TranslatableComponent("stat.itemsButton"), (buttonx) -> {
            this.setActiveList(this.itemStatsList);
        }));
        Button button2 = (Button)this.addButton(new Button(this.width / 2 + 40, this.height - 52, 80, 20, new TranslatableComponent("stat.mobsButton"), (buttonx) -> {
            this.setActiveList(this.mobsStatsList);
        }));
        this.addButton(new Button(this.width / 2 - 100, this.height - 28, 200, 20, CommonComponents.GUI_DONE, (buttonx) -> {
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
            this.drawCenteredString(poseStack, this.font, I18n.get("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
            Font var10002 = this.font;
            String var10003 = LOADING_SYMBOLS[(int)(Util.getMillis() / 150L % (long)LOADING_SYMBOLS.length)];
            int var10004 = this.width / 2;
            int var10005 = this.height / 2;
            this.font.getClass();
            this.drawCenteredString(poseStack, var10002, var10003, var10004, var10005 + 9 * 2, 16777215);
        } else {
            this.getActiveList().render(poseStack, i, j, f);
            this.drawCenteredString(poseStack, this.font, this.title, this.width / 2, 20, 16777215);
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
        this.children.remove(this.statsList);
        this.children.remove(this.itemStatsList);
        this.children.remove(this.mobsStatsList);
        if (objectSelectionList != null) {
            this.children.add(0, objectSelectionList);
            this.activeList = objectSelectionList;
        }

    }

    private static String getTranslationKey(Stat<ResourceLocation> stat) {
        return "stat." + ((ResourceLocation)stat.getValue()).toString().replace(':', '.');
    }

    private int getColumnX(int i) {
        return 115 + 40 * i;
    }

    private void blitSlot(PoseStack poseStack, int i, int j, Item item) {
        this.blitSlotIcon(poseStack, i + 1, j + 1, 0, 0);
        RenderSystem.enableRescaleNormal();
        this.itemRenderer.renderGuiItem(item.getDefaultInstance(), i + 2, j + 2);
        RenderSystem.disableRescaleNormal();
    }

    private void blitSlotIcon(PoseStack poseStack, int i, int j, int k, int l) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(STATS_ICON_LOCATION);
        blit(poseStack, i, j, this.getBlitOffset(), (float)k, (float)l, 18, 18, 128, 128);
    }

    @Environment(EnvType.CLIENT)
    class MobsStatisticsList extends ObjectSelectionList<MobRow> {
        public MobsStatisticsList(Minecraft minecraft) {
            int var10002 = StatsScreen.this.width;
            int var10003 = StatsScreen.this.height;
            int var10005 = StatsScreen.this.height - 64;
            StatsScreen.this.font.getClass();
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
        class MobRow extends ObjectSelectionList.Entry<MobRow> {
            private final EntityType<?> type;

            public MobRow(EntityType<?> entityType) {
                this.type = entityType;
            }

            public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                String string = I18n.get(Util.makeDescriptionId("entity", EntityType.getKey(this.type)));
                int p = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED.get(this.type));
                int q = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED_BY.get(this.type));
                MobsStatisticsList.this.drawString(poseStack, StatsScreen.this.font, string, k + 2, j + 1, 16777215);
                MobsStatisticsList var10000 = MobsStatisticsList.this;
                Font var10002 = StatsScreen.this.font;
                String var10003 = this.killsMessage(string, p);
                int var10004 = k + 2 + 10;
                int var10005 = j + 1;
                StatsScreen.this.font.getClass();
                var10000.drawString(poseStack, var10002, var10003, var10004, var10005 + 9, p == 0 ? 6316128 : 9474192);
                var10000 = MobsStatisticsList.this;
                var10002 = StatsScreen.this.font;
                var10003 = this.killedByMessage(string, q);
                var10004 = k + 2 + 10;
                var10005 = j + 1;
                StatsScreen.this.font.getClass();
                var10000.drawString(poseStack, var10002, var10003, var10004, var10005 + 9 * 2, q == 0 ? 6316128 : 9474192);
            }

            private String killsMessage(String string, int i) {
                String string2 = Stats.ENTITY_KILLED.getTranslationKey();
                return i == 0 ? I18n.get(string2 + ".none", string) : I18n.get(string2, i, string);
            }

            private String killedByMessage(String string, int i) {
                String string2 = Stats.ENTITY_KILLED_BY.getTranslationKey();
                return i == 0 ? I18n.get(string2 + ".none", string) : I18n.get(string2, string, i);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class ItemStatisticsList extends ObjectSelectionList<ItemRow> {
        protected final List<StatType<Block>> blockColumns = Lists.newArrayList();
        protected final List<StatType<Item>> itemColumns;
        private final int[] iconOffsets = new int[]{3, 4, 1, 2, 5, 6};
        protected int headerPressed = -1;
        protected final List<Item> statItemList;
        protected final Comparator<Item> itemStatSorter = new ItemComparator();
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

            boolean bl2;
            Iterator var7;
            StatType statType2;
            while(var4.hasNext()) {
                Item item = (Item)var4.next();
                bl2 = false;
                var7 = this.itemColumns.iterator();

                while(var7.hasNext()) {
                    statType2 = (StatType)var7.next();
                    if (statType2.contains(item) && StatsScreen.this.stats.getValue(statType2.get(item)) > 0) {
                        bl2 = true;
                    }
                }

                if (bl2) {
                    set.add(item);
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
            this.statItemList = Lists.newArrayList((Iterable)set);

            for(int i = 0; i < this.statItemList.size(); ++i) {
                this.addEntry(new ItemRow());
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
                ItemRow itemRow = (ItemRow)this.getEntryAtPosition((double)i, (double)j);
                int k = (this.width - this.getRowWidth()) / 2;
                if (itemRow != null) {
                    if (i < k + 40 || i > k + 40 + 20) {
                        return;
                    }

                    Item item = (Item)this.statItemList.get(this.children().indexOf(itemRow));
                    this.renderMousehoverTooltip(poseStack, this.getString(item), i, j);
                } else {
                    Component component = null;
                    int l = i - k;

                    for(int m = 0; m < this.iconOffsets.length; ++m) {
                        int n = StatsScreen.this.getColumnX(m);
                        if (l >= n - 18 && l <= n) {
                            component = new TranslatableComponent(this.getColumn(m).getTranslationKey());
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
                RenderSystem.pushMatrix();
                RenderSystem.translatef(0.0F, 0.0F, 400.0F);
                StatsScreen.this.font.drawShadow(poseStack, (FormattedText)component, (float)k, (float)l, -1);
                RenderSystem.popMatrix();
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

            this.statItemList.sort(this.itemStatSorter);
        }

        @Environment(EnvType.CLIENT)
        class ItemRow extends ObjectSelectionList.Entry<ItemRow> {
            private ItemRow() {
            }

            public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                Item item = (Item)StatsScreen.this.itemStatsList.statItemList.get(i);
                StatsScreen.this.blitSlot(poseStack, k + 40, j, item);

                int p;
                for(p = 0; p < StatsScreen.this.itemStatsList.blockColumns.size(); ++p) {
                    Stat stat2;
                    if (item instanceof BlockItem) {
                        stat2 = ((StatType)StatsScreen.this.itemStatsList.blockColumns.get(p)).get(((BlockItem)item).getBlock());
                    } else {
                        stat2 = null;
                    }

                    this.renderStat(poseStack, stat2, k + StatsScreen.this.getColumnX(p), j, i % 2 == 0);
                }

                for(p = 0; p < StatsScreen.this.itemStatsList.itemColumns.size(); ++p) {
                    this.renderStat(poseStack, ((StatType)StatsScreen.this.itemStatsList.itemColumns.get(p)).get(item), k + StatsScreen.this.getColumnX(p + StatsScreen.this.itemStatsList.blockColumns.size()), j, i % 2 == 0);
                }

            }

            protected void renderStat(PoseStack poseStack, @Nullable Stat<?> stat, int i, int j, boolean bl) {
                String string = stat == null ? "-" : stat.format(StatsScreen.this.stats.getValue(stat));
                ItemStatisticsList.this.drawString(poseStack, StatsScreen.this.font, string, i - StatsScreen.this.font.width(string), j + 5, bl ? 16777215 : 9474192);
            }
        }

        @Environment(EnvType.CLIENT)
        class ItemComparator implements Comparator<Item> {
            private ItemComparator() {
            }

            public int compare(Item item, Item item2) {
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
        class Entry extends ObjectSelectionList.Entry<Entry> {
            private final Stat<ResourceLocation> stat;

            private Entry(Stat<ResourceLocation> stat) {
                this.stat = stat;
            }

            public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                Component component = (new TranslatableComponent(StatsScreen.getTranslationKey(this.stat))).withStyle(ChatFormatting.GRAY);
                GeneralStatisticsList.this.drawString(poseStack, StatsScreen.this.font, component.getString(), k + 2, j + 1, i % 2 == 0 ? 16777215 : 9474192);
                String string = this.stat.format(StatsScreen.this.stats.getValue(this.stat));
                GeneralStatisticsList.this.drawString(poseStack, StatsScreen.this.font, string, k + 2 + 213 - StatsScreen.this.font.width(string), j + 1, i % 2 == 0 ? 16777215 : 9474192);
            }
        }
    }
}

