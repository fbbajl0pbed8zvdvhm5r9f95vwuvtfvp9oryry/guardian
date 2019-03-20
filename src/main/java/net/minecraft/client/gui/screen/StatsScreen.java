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
import net.minecraft.unmapped.C_01559903;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen implements StatsListener {
    protected final Screen parent;
    protected String title = "Select world";
    private StatsScreen.C_71627285 generalStats;
    private StatsScreen.C_33123376 itemStats;
    private StatsScreen.C_74844979 mobStats;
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
        this.generalStats = new StatsScreen.C_71627285(this.minecraft);
        this.itemStats = new StatsScreen.C_33123376(this.minecraft);
        this.mobStats = new StatsScreen.C_74844979(this.minecraft);
    }

    public void addButtons() {
        this.addButton(new C_01559903(this.width / 2 - 100, this.height - 28, I18n.translate("gui.done")) {
            @Override
            public void m_83430595() {
                StatsScreen.this.minecraft.openScreen(StatsScreen.this.parent);
            }
        });
        this.addButton(new C_01559903(this.width / 2 - 120, this.height - 52, 80, 20, I18n.translate("stat.generalButton")) {
            @Override
            public void m_83430595() {
                StatsScreen.this.m_02274523(StatsScreen.this.generalStats);
            }
        });
        C_01559903 c_01559903 = this.addButton(new C_01559903(this.width / 2 - 40, this.height - 52, 80, 20, I18n.translate("stat.itemsButton")) {
            @Override
            public void m_83430595() {
                StatsScreen.this.m_02274523(StatsScreen.this.itemStats);
            }
        });
        C_01559903 c_015599032 = this.addButton(new C_01559903(this.width / 2 + 40, this.height - 52, 80, 20, I18n.translate("stat.mobsButton")) {
            @Override
            public void m_83430595() {
                StatsScreen.this.m_02274523(StatsScreen.this.mobStats);
            }
        });
        if (this.itemStats.getChildren().isEmpty()) {
            c_01559903.active = false;
        }

        if (this.mobStats.getChildren().isEmpty()) {
            c_015599032.active = false;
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
            this.m_89640196().render(i, j, f);
            this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
            super.render(i, j, f);
        }
    }

    @Override
    public void createGui() {
        if (this.downloadingStats) {
            this.initTabs();
            this.addButtons();
            this.m_02274523(this.generalStats);
            this.downloadingStats = false;
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return !this.downloadingStats;
    }

    @Nullable
    public ListWidget m_89640196() {
        return this.selectedStatsList;
    }

    public void m_02274523(@Nullable ListWidget listWidget) {
        this.children.remove(this.generalStats);
        this.children.remove(this.itemStats);
        this.children.remove(this.mobStats);
        if (listWidget != null) {
            this.children.add(listWidget);
            this.selectedStatsList = listWidget;
        }
    }

    private int m_90756019(int i) {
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
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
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
    class C_25754263 extends EntryListWidget.Entry<StatsScreen.C_25754263> {
        private C_25754263() {
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            int m = this.getX();
            int n = this.getY();
            Item item = StatsScreen.this.itemStats.f_72391093.get(this.index);
            StatsScreen.this.renderStatIcon(m + 40, n, item);

            for (int o = 0; o < StatsScreen.this.itemStats.f_11773931.size(); o++) {
                Stat<Block> stat;
                if (item instanceof BlockItem) {
                    stat = StatsScreen.this.itemStats.f_11773931.get(o).get(((BlockItem)item).getBlock());
                } else {
                    stat = null;
                }

                this.m_18871308(stat, m + StatsScreen.this.m_90756019(o), n, this.index % 2 == 0);
            }

            for (int p = 0; p < StatsScreen.this.itemStats.f_57523728.size(); p++) {
                this.m_18871308(
                    StatsScreen.this.itemStats.f_57523728.get(p).get(item),
                    m + StatsScreen.this.m_90756019(p + StatsScreen.this.itemStats.f_11773931.size()),
                    n,
                    this.index % 2 == 0
                );
            }
        }

        protected void m_18871308(@Nullable Stat<?> stat, int i, int j, boolean bl) {
            String string = stat == null ? "-" : stat.format(StatsScreen.this.stats.get(stat));
            StatsScreen.this.drawString(
                StatsScreen.this.textRenderer, string, i - StatsScreen.this.textRenderer.getWidth(string), j + 5, bl ? 16777215 : 9474192
            );
        }
    }

    @Environment(EnvType.CLIENT)
    class C_33123376 extends EntryListWidget<StatsScreen.C_25754263> {
        protected final List<StatType<Block>> f_11773931;
        protected final List<StatType<Item>> f_57523728;
        private final int[] f_22594035 = new int[]{3, 4, 1, 2, 5, 6};
        protected int f_28835973 = -1;
        protected final List<Item> f_72391093;
        protected final Comparator<Item> f_10013245 = new StatsScreen.C_33123376.C_53458528();
        @Nullable
        protected StatType<?> f_24267833;
        protected int f_34599044;

        public C_33123376(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 20);
            this.f_11773931 = Lists.newArrayList();
            this.f_11773931.add(Stats.MINED);
            this.f_57523728 = Lists.newArrayList(Stats.BROKEN, Stats.CRAFTED, Stats.USED, Stats.PICKED_UP, Stats.DROPPED);
            this.setRenderSelectionHighlights(false);
            this.setHeader(true, 20);
            Set<Item> set = Sets.newIdentityHashSet();

            for (Item item : Registry.ITEM) {
                boolean bl = false;

                for (StatType<Item> statType : this.f_57523728) {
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

                for (StatType<Block> statType2 : this.f_11773931) {
                    if (statType2.contains(block) && StatsScreen.this.stats.get(statType2.get(block)) > 0) {
                        bl2 = true;
                    }
                }

                if (bl2) {
                    set.add(block.asItem());
                }
            }

            set.remove(Items.AIR);
            this.f_72391093 = Lists.newArrayList(set);

            for (int i = 0; i < this.f_72391093.size(); i++) {
                this.add(StatsScreen.this.new C_25754263());
            }
        }

        @Override
        protected void renderHeader(int i, int j, Tessellator tessellator) {
            if (!this.minecraft.mouseHandler.isLeftPressed()) {
                this.f_28835973 = -1;
            }

            for (int k = 0; k < this.f_22594035.length; k++) {
                StatsScreen.this.renderSlot(i + StatsScreen.this.m_90756019(k) - 18, j + 1, 0, this.f_28835973 == k ? 0 : 18);
            }

            if (this.f_24267833 != null) {
                int l = StatsScreen.this.m_90756019(this.m_62833156(this.f_24267833)) - 36;
                int m = this.f_34599044 == 1 ? 2 : 1;
                StatsScreen.this.renderSlot(i + l, j + 1, 18 * m, 0);
            }

            for (int n = 0; n < this.f_22594035.length; n++) {
                int o = this.f_28835973 == n ? 1 : 0;
                StatsScreen.this.renderSlot(i + StatsScreen.this.m_90756019(n) - 18 + o, j + 1 + o, 18 * this.f_22594035[n], 18);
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
            this.f_28835973 = -1;

            for (int k = 0; k < this.f_22594035.length; k++) {
                int l = i - StatsScreen.this.m_90756019(k);
                if (l >= -36 && l <= 0) {
                    this.f_28835973 = k;
                    break;
                }
            }

            if (this.f_28835973 >= 0) {
                this.m_29340981(this.m_41165852(this.f_28835973));
                this.minecraft.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
        }

        private StatType<?> m_41165852(int i) {
            return i < this.f_11773931.size() ? this.f_11773931.get(i) : this.f_57523728.get(i - this.f_11773931.size());
        }

        private int m_62833156(StatType<?> statType) {
            int i = this.f_11773931.indexOf(statType);
            if (i >= 0) {
                return i;
            }

            int j = this.f_57523728.indexOf(statType);
            return j >= 0 ? j + this.f_11773931.size() : -1;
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

                    Item item = this.f_72391093.get(k);
                    this.m_49362663(this.m_51927944(item), i, j);
                } else {
                    Text text = null;
                    int m = i - l;

                    for (int n = 0; n < this.f_22594035.length; n++) {
                        int o = StatsScreen.this.m_90756019(n);
                        if (m >= o - 18 && m <= o) {
                            text = new TranslatableText(this.m_41165852(n).getTranslationKey());
                            break;
                        }
                    }

                    this.m_49362663(text, i, j);
                }
            }
        }

        protected void m_49362663(@Nullable Text text, int i, int j) {
            if (text != null) {
                String string = text.getFormattedString();
                int k = i + 12;
                int l = j - 12;
                int m = StatsScreen.this.textRenderer.getWidth(string);
                this.fillGradient(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
                StatsScreen.this.textRenderer.drawWithShadow(string, k, l, -1);
            }
        }

        protected Text m_51927944(Item item) {
            return item.getName();
        }

        protected void m_29340981(StatType<?> statType) {
            if (statType != this.f_24267833) {
                this.f_24267833 = statType;
                this.f_34599044 = -1;
            } else if (this.f_34599044 == -1) {
                this.f_34599044 = 1;
            } else {
                this.f_24267833 = null;
                this.f_34599044 = 0;
            }

            this.f_72391093.sort(this.f_10013245);
        }

        @Environment(EnvType.CLIENT)
        class C_53458528 implements Comparator<Item> {
            private C_53458528() {
            }

            public int compare(Item item, Item item2) {
                int i;
                int j;
                if (C_33123376.this.f_24267833 == null) {
                    i = 0;
                    j = 0;
                } else if (C_33123376.this.f_11773931.contains(C_33123376.this.f_24267833)) {
                    StatType<Block> statType = (StatType<Block>)C_33123376.this.f_24267833;
                    i = item instanceof BlockItem ? StatsScreen.this.stats.get(statType, ((BlockItem)item).getBlock()) : -1;
                    j = item2 instanceof BlockItem ? StatsScreen.this.stats.get(statType, ((BlockItem)item2).getBlock()) : -1;
                } else {
                    StatType<Item> statType2 = (StatType<Item>)C_33123376.this.f_24267833;
                    i = StatsScreen.this.stats.get(statType2, item);
                    j = StatsScreen.this.stats.get(statType2, item2);
                }

                return i == j
                    ? C_33123376.this.f_34599044 * Integer.compare(Item.getId(item), Item.getId(item2))
                    : C_33123376.this.f_34599044 * Integer.compare(i, j);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_71627285 extends EntryListWidget<StatsScreen.C_95664064> {
        public C_71627285(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 10);
            this.setRenderSelectionHighlights(false);

            for (Stat<Identifier> stat : Stats.CUSTOM) {
                this.add(StatsScreen.this.new C_95664064(stat));
            }
        }

        @Override
        protected void renderBackground() {
            StatsScreen.this.renderBackground();
        }
    }

    @Environment(EnvType.CLIENT)
    class C_73048044 extends EntryListWidget.Entry<StatsScreen.C_73048044> {
        private final EntityType<?> f_42418617;

        public C_73048044(EntityType<?> entityType) {
            this.f_42418617 = entityType;
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            String string = I18n.translate(Utils.makeTranslationKey("entity", EntityType.getKey(this.f_42418617)));
            int m = StatsScreen.this.stats.get(Stats.KILLED.get(this.f_42418617));
            int n = StatsScreen.this.stats.get(Stats.KILLED_BY.get(this.f_42418617));
            int o = this.getX();
            int p = this.getY();
            StatsScreen.this.drawString(StatsScreen.this.textRenderer, string, o + 2 - 10, p + 1, 16777215);
            StatsScreen.this.drawString(StatsScreen.this.textRenderer, this.m_49854213(string, m), o + 2, p + 1 + 9, m == 0 ? 6316128 : 9474192);
            StatsScreen.this.drawString(StatsScreen.this.textRenderer, this.m_66742128(string, n), o + 2, p + 1 + 9 * 2, n == 0 ? 6316128 : 9474192);
        }

        private String m_49854213(String string, int i) {
            String string2 = Stats.KILLED.getTranslationKey();
            return i == 0 ? I18n.translate(string2 + ".none", string) : I18n.translate(string2, i, string);
        }

        private String m_66742128(String string, int i) {
            String string2 = Stats.KILLED_BY.getTranslationKey();
            return i == 0 ? I18n.translate(string2 + ".none", string) : I18n.translate(string2, string, i);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_74844979 extends EntryListWidget<StatsScreen.C_73048044> {
        public C_74844979(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 9 * 4);
            this.setRenderSelectionHighlights(false);

            for (EntityType<?> entityType : Registry.ENTITY_TYPE) {
                if (StatsScreen.this.stats.get(Stats.KILLED.get(entityType)) > 0 || StatsScreen.this.stats.get(Stats.KILLED_BY.get(entityType)) > 0) {
                    this.add(StatsScreen.this.new C_73048044(entityType));
                }
            }
        }

        @Override
        protected void renderBackground() {
            StatsScreen.this.renderBackground();
        }
    }

    @Environment(EnvType.CLIENT)
    class C_95664064 extends EntryListWidget.Entry<StatsScreen.C_95664064> {
        private final Stat<Identifier> f_40149554;

        private C_95664064(Stat<Identifier> stat) {
            this.f_40149554 = stat;
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            Text text = new TranslatableText("stat." + this.f_40149554.getValue().toString().replace(':', '.')).setFormatting(Formatting.GRAY);
            int m = this.getX();
            int n = this.getY();
            StatsScreen.this.drawString(StatsScreen.this.textRenderer, text.getString(), m + 2, n + 1, this.index % 2 == 0 ? 16777215 : 9474192);
            String string = this.f_40149554.format(StatsScreen.this.stats.get(this.f_40149554));
            StatsScreen.this.drawString(
                StatsScreen.this.textRenderer,
                string,
                m + 2 + 213 - StatsScreen.this.textRenderer.getWidth(string),
                n + 1,
                this.index % 2 == 0 ? 16777215 : 9474192
            );
        }
    }
}

