package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.menu.StatsListener;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.entity.EntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatType;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen implements StatsListener {
    protected final Screen parent;
    protected String title = "Select world";
    private StatsScreen.C_9162207 generalStats;
    private StatsScreen.C_2569618 itemStats;
    private StatsScreen.C_0931888 mobStats;
    private final PlayerStats stats;
    @Nullable
    private ListWidget selectedStatsList;
    private boolean downloadingStats = true;

    public StatsScreen(Screen screen, PlayerStats playerStats) {
        this.parent = screen;
        this.stats = playerStats;
    }

    @Override
    protected void init() {
        this.title = I18n.translate("gui.stats");
        this.downloadingStats = true;
        this.minecraft.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Status.REQUEST_STATS));
    }

    public void initTabs() {
        this.generalStats = new StatsScreen.C_9162207(this.minecraft);
        this.itemStats = new StatsScreen.C_2569618(this.minecraft);
        this.mobStats = new StatsScreen.C_0931888(this.minecraft);
    }

    public void addButtons() {
        this.addButton(new C_0818095(this.width / 2 - 100, this.height - 28, I18n.translate("gui.done")) {
            @Override
            public void m_9319498() {
                StatsScreen.this.minecraft.openScreen(StatsScreen.this.parent);
            }
        });
        this.addButton(new C_0818095(this.width / 2 - 120, this.height - 52, 80, 20, I18n.translate("stat.generalButton")) {
            @Override
            public void m_9319498() {
                StatsScreen.this.m_4156142(StatsScreen.this.generalStats);
            }
        });
        C_0818095 c_0818095 = this.addButton(new C_0818095(this.width / 2 - 40, this.height - 52, 80, 20, I18n.translate("stat.itemsButton")) {
            @Override
            public void m_9319498() {
                StatsScreen.this.m_4156142(StatsScreen.this.itemStats);
            }
        });
        C_0818095 c_08180952 = this.addButton(new C_0818095(this.width / 2 + 40, this.height - 52, 80, 20, I18n.translate("stat.mobsButton")) {
            @Override
            public void m_9319498() {
                StatsScreen.this.m_4156142(StatsScreen.this.mobStats);
            }
        });
        if (this.itemStats.getChildren().isEmpty()) {
            c_0818095.active = false;
        }

        if (this.mobStats.getChildren().isEmpty()) {
            c_08180952.active = false;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.downloadingStats) {
            this.renderBackground();
            this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
            this.drawCenteredString(
                this.textRenderer,
                PROGRESS_BAR_STAGES[(int)(Utils.getTimeMillis() / 150L % PROGRESS_BAR_STAGES.length)],
                this.width / 2,
                this.height / 2 + 9 * 2,
                16777215
            );
        } else {
            this.m_8386293().render(i, j, f);
            this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
            super.render(i, j, f);
        }
    }

    @Override
    public void createGui() {
        if (this.downloadingStats) {
            this.initTabs();
            this.addButtons();
            this.m_4156142(this.generalStats);
            this.downloadingStats = false;
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return !this.downloadingStats;
    }

    @Nullable
    public ListWidget m_8386293() {
        return this.selectedStatsList;
    }

    public void m_4156142(@Nullable ListWidget listWidget) {
        this.children.remove(this.generalStats);
        this.children.remove(this.itemStats);
        this.children.remove(this.mobStats);
        if (listWidget != null) {
            this.children.add(listWidget);
            this.selectedStatsList = listWidget;
        }
    }

    private int m_8258124(int i) {
        return 115 + 40 * i;
    }

    private void renderStatIcon(int i, int j, Item item) {
        this.renderSlot(i + 1, j + 1);
        GlStateManager.enableRescaleNormal();
        Lighting.turnOnGui();
        this.itemRenderer.renderGuiItemModel(item.defaultItem(), i + 2, j + 2);
        Lighting.turnOff();
        GlStateManager.disableRescaleNormal();
    }

    private void renderSlot(int i, int j) {
        this.renderSlot(i, j, 0, 0);
    }

    private void renderSlot(int i, int j, int k, int l) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(STATS_ICONS_LOCATION);
        float f = 0.0078125F;
        float g = 0.0078125F;
        int m = 18;
        int n = 18;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(i + 0, j + 18, this.drawOffset).texture((k + 0) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
        bufferBuilder.vertex(i + 18, j + 18, this.drawOffset).texture((k + 18) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
        bufferBuilder.vertex(i + 18, j + 0, this.drawOffset).texture((k + 18) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
        bufferBuilder.vertex(i + 0, j + 0, this.drawOffset).texture((k + 0) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
        tessellator.end();
    }

    @Environment(EnvType.CLIENT)
    class C_0541947 extends EntryListWidget.Entry<StatsScreen.C_0541947> {
        private final EntityType<?> f_7786387;

        public C_0541947(EntityType<?> entityType) {
            this.f_7786387 = entityType;
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            String string = I18n.translate(Utils.makeTranslationKey("entity", EntityType.getKey(this.f_7786387)));
            int m = StatsScreen.this.stats.get(Stats.KILLED.get(this.f_7786387));
            int n = StatsScreen.this.stats.get(Stats.KILLED_BY.get(this.f_7786387));
            int o = this.getX();
            int p = this.getY();
            StatsScreen.this.drawString(StatsScreen.this.textRenderer, string, o + 2 - 10, p + 1, 16777215);
            StatsScreen.this.drawString(StatsScreen.this.textRenderer, this.m_9406269(string, m), o + 2, p + 1 + 9, m == 0 ? 6316128 : 9474192);
            StatsScreen.this.drawString(StatsScreen.this.textRenderer, this.m_0524413(string, n), o + 2, p + 1 + 9 * 2, n == 0 ? 6316128 : 9474192);
        }

        private String m_9406269(String string, int i) {
            String string2 = Stats.KILLED.getTranslationKey();
            return i == 0 ? I18n.translate(string2 + ".none", string) : I18n.translate(string2, i, string);
        }

        private String m_0524413(String string, int i) {
            String string2 = Stats.KILLED_BY.getTranslationKey();
            return i == 0 ? I18n.translate(string2 + ".none", string) : I18n.translate(string2, string, i);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_0931888 extends EntryListWidget<StatsScreen.C_0541947> {
        public C_0931888(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 9 * 4);
            this.setRenderSelectionHighlight(false);

            for (EntityType<?> entityType : Registry.ENTITY_TYPE) {
                if (StatsScreen.this.stats.get(Stats.KILLED.get(entityType)) > 0 || StatsScreen.this.stats.get(Stats.KILLED_BY.get(entityType)) > 0) {
                    this.add(StatsScreen.this.new C_0541947(entityType));
                }
            }
        }

        @Override
        protected void renderBackground() {
            StatsScreen.this.renderBackground();
        }
    }

    @Environment(EnvType.CLIENT)
    class C_2569618 extends EntryListWidget<StatsScreen.C_6391261> {
        protected final List<StatType<Block>> f_5251971;
        protected final List<StatType<Item>> f_8680331;
        private final int[] f_7125532 = new int[]{3, 4, 1, 2, 5, 6};
        protected int f_1132116 = -1;
        protected final List<Item> f_4396055;
        protected final Comparator<Item> f_1116712 = new StatsScreen.C_2569618.C_0598296();
        @Nullable
        protected StatType<?> f_5889585;
        protected int f_4504760;

        public C_2569618(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 20);
            this.f_5251971 = Lists.newArrayList();
            this.f_5251971.add(Stats.MINED);
            this.f_8680331 = Lists.newArrayList(Stats.BROKEN, Stats.CRAFTED, Stats.USED, Stats.PICKED_UP, Stats.DROPPED);
            this.setRenderSelectionHighlight(false);
            this.setHeader(true, 20);
            Set<Item> set = Sets.newIdentityHashSet();

            for (Item item : Registry.ITEM) {
                boolean bl = false;

                for (StatType<Item> statType : this.f_8680331) {
                    if (statType.contains(item) && StatsScreen.this.stats.get(statType.get(item)) > 0) {
                        bl = true;
                    }
                }

                if (bl) {
                    set.add(item);
                }
            }

            for (Block block : Registry.BLOCK) {
                boolean bl2 = false;

                for (StatType<Block> statType2 : this.f_5251971) {
                    if (statType2.contains(block) && StatsScreen.this.stats.get(statType2.get(block)) > 0) {
                        bl2 = true;
                    }
                }

                if (bl2) {
                    set.add(block.asItem());
                }
            }

            set.remove(Items.AIR);
            this.f_4396055 = Lists.newArrayList(set);

            for (int i = 0; i < this.f_4396055.size(); i++) {
                this.add(StatsScreen.this.new C_6391261());
            }
        }

        @Override
        protected void renderHeader(int i, int j, Tessellator tessellator) {
            if (!this.minecraft.mouseHandler.isLeftPressed()) {
                this.f_1132116 = -1;
            }

            for (int k = 0; k < this.f_7125532.length; k++) {
                StatsScreen.this.renderSlot(i + StatsScreen.this.m_8258124(k) - 18, j + 1, 0, this.f_1132116 == k ? 0 : 18);
            }

            if (this.f_5889585 != null) {
                int l = StatsScreen.this.m_8258124(this.m_8195336(this.f_5889585)) - 36;
                int m = this.f_4504760 == 1 ? 2 : 1;
                StatsScreen.this.renderSlot(i + l, j + 1, 18 * m, 0);
            }

            for (int n = 0; n < this.f_7125532.length; n++) {
                int o = this.f_1132116 == n ? 1 : 0;
                StatsScreen.this.renderSlot(i + StatsScreen.this.m_8258124(n) - 18 + o, j + 1 + o, 18 * this.f_7125532[n], 18);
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
        protected void renderBackground() {
            StatsScreen.this.renderBackground();
        }

        @Override
        protected void headerClicked(int i, int j) {
            this.f_1132116 = -1;

            for (int k = 0; k < this.f_7125532.length; k++) {
                int l = i - StatsScreen.this.m_8258124(k);
                if (l >= -36 && l <= 0) {
                    this.f_1132116 = k;
                    break;
                }
            }

            if (this.f_1132116 >= 0) {
                this.m_4302841(this.m_2409188(this.f_1132116));
                this.minecraft.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
        }

        private StatType<?> m_2409188(int i) {
            return i < this.f_5251971.size() ? this.f_5251971.get(i) : this.f_8680331.get(i - this.f_5251971.size());
        }

        private int m_8195336(StatType<?> statType) {
            int i = this.f_5251971.indexOf(statType);
            if (i >= 0) {
                return i;
            }

            int j = this.f_8680331.indexOf(statType);
            return j >= 0 ? j + this.f_5251971.size() : -1;
        }

        @Override
        protected void renderDecorations(int i, int j) {
            if (j >= this.minY && j <= this.maxY) {
                int k = this.getEntryAt(i, j);
                int l = (this.width - this.getRowWidth()) / 2;
                if (k >= 0) {
                    if (i < l + 40 || i > l + 40 + 20) {
                        return;
                    }

                    Item item = this.f_4396055.get(k);
                    this.m_7608958(this.m_8693897(item), i, j);
                } else {
                    Text text = null;
                    int m = i - l;

                    for (int n = 0; n < this.f_7125532.length; n++) {
                        int o = StatsScreen.this.m_8258124(n);
                        if (m >= o - 18 && m <= o) {
                            text = new TranslatableText(this.m_2409188(n).getTranslationKey());
                            break;
                        }
                    }

                    this.m_7608958(text, i, j);
                }
            }
        }

        protected void m_7608958(@Nullable Text text, int i, int j) {
            if (text != null) {
                String string = text.getFormattedString();
                int k = i + 12;
                int l = j - 12;
                int m = StatsScreen.this.textRenderer.getWidth(string);
                this.fillGradient(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
                StatsScreen.this.textRenderer.drawWithShadow(string, k, l, -1);
            }
        }

        protected Text m_8693897(Item item) {
            return item.getName();
        }

        protected void m_4302841(StatType<?> statType) {
            if (statType != this.f_5889585) {
                this.f_5889585 = statType;
                this.f_4504760 = -1;
            } else if (this.f_4504760 == -1) {
                this.f_4504760 = 1;
            } else {
                this.f_5889585 = null;
                this.f_4504760 = 0;
            }

            this.f_4396055.sort(this.f_1116712);
        }

        @Environment(EnvType.CLIENT)
        class C_0598296 implements Comparator<Item> {
            private C_0598296() {
            }

            public int compare(Item item, Item item2) {
                int i;
                int j;
                if (C_2569618.this.f_5889585 == null) {
                    i = 0;
                    j = 0;
                } else if (C_2569618.this.f_5251971.contains(C_2569618.this.f_5889585)) {
                    StatType<Block> statType = (StatType<Block>)C_2569618.this.f_5889585;
                    i = item instanceof BlockItem ? StatsScreen.this.stats.get(statType, ((BlockItem)item).getBlock()) : -1;
                    j = item2 instanceof BlockItem ? StatsScreen.this.stats.get(statType, ((BlockItem)item2).getBlock()) : -1;
                } else {
                    StatType<Item> statType2 = (StatType<Item>)C_2569618.this.f_5889585;
                    i = StatsScreen.this.stats.get(statType2, item);
                    j = StatsScreen.this.stats.get(statType2, item2);
                }

                return i == j
                    ? C_2569618.this.f_4504760 * Integer.compare(Item.getId(item), Item.getId(item2))
                    : C_2569618.this.f_4504760 * Integer.compare(i, j);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_3540580 extends EntryListWidget.Entry<StatsScreen.C_3540580> {
        private final Stat<Identifier> f_3143929;

        private C_3540580(Stat<Identifier> stat) {
            this.f_3143929 = stat;
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            Text text = new TranslatableText("stat." + this.f_3143929.getValue().toString().replace(':', '.')).setFormatting(Formatting.GRAY);
            int m = this.getX();
            int n = this.getY();
            StatsScreen.this.drawString(StatsScreen.this.textRenderer, text.getString(), m + 2, n + 1, this.index % 2 == 0 ? 16777215 : 9474192);
            String string = this.f_3143929.format(StatsScreen.this.stats.get(this.f_3143929));
            StatsScreen.this.drawString(
                StatsScreen.this.textRenderer,
                string,
                m + 2 + 213 - StatsScreen.this.textRenderer.getWidth(string),
                n + 1,
                this.index % 2 == 0 ? 16777215 : 9474192
            );
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6391261 extends EntryListWidget.Entry<StatsScreen.C_6391261> {
        private C_6391261() {
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            int m = this.getX();
            int n = this.getY();
            Item item = StatsScreen.this.itemStats.f_4396055.get(this.index);
            StatsScreen.this.renderStatIcon(m + 40, n, item);

            for (int o = 0; o < StatsScreen.this.itemStats.f_5251971.size(); o++) {
                Stat<Block> stat;
                if (item instanceof BlockItem) {
                    stat = StatsScreen.this.itemStats.f_5251971.get(o).get(((BlockItem)item).getBlock());
                } else {
                    stat = null;
                }

                this.m_7460735(stat, m + StatsScreen.this.m_8258124(o), n, this.index % 2 == 0);
            }

            for (int p = 0; p < StatsScreen.this.itemStats.f_8680331.size(); p++) {
                this.m_7460735(
                    StatsScreen.this.itemStats.f_8680331.get(p).get(item),
                    m + StatsScreen.this.m_8258124(p + StatsScreen.this.itemStats.f_5251971.size()),
                    n,
                    this.index % 2 == 0
                );
            }
        }

        protected void m_7460735(@Nullable Stat<?> stat, int i, int j, boolean bl) {
            String string = stat == null ? "-" : stat.format(StatsScreen.this.stats.get(stat));
            StatsScreen.this.drawString(
                StatsScreen.this.textRenderer, string, i - StatsScreen.this.textRenderer.getWidth(string), j + 5, bl ? 16777215 : 9474192
            );
        }
    }

    @Environment(EnvType.CLIENT)
    class C_9162207 extends EntryListWidget<StatsScreen.C_3540580> {
        public C_9162207(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 10);
            this.setRenderSelectionHighlight(false);

            for (Stat<Identifier> stat : Stats.CUSTOM) {
                this.add(StatsScreen.this.new C_3540580(stat));
            }
        }

        @Override
        protected void renderBackground() {
            StatsScreen.this.renderBackground();
        }
    }
}

