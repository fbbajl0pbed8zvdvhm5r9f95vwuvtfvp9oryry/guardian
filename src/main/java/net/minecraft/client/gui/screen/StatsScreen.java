package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ContainerEventHandler;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.menu.StatsListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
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
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen implements StatsListener {
    protected Screen parent;
    protected String title = "Select world";
    private StatsScreen.GeneralStatsListWidget generalStats;
    private StatsScreen.ItemStatsListWidget itemStats;
    private StatsScreen.EntityStatsListWidget mobStats;
    private final PlayerStats stats;
    private ListWidget selectedStatsList;
    private boolean downloadingStats = true;

    public StatsScreen(Screen screen, PlayerStats playerStats) {
        this.parent = screen;
        this.stats = playerStats;
    }

    @Override
    public GuiEventListener getFocused() {
        return this.selectedStatsList;
    }

    @Override
    protected void init() {
        this.title = I18n.translate("gui.stats");
        this.downloadingStats = true;
        this.minecraft.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Status.REQUEST_STATS));
    }

    public void initTabs() {
        this.generalStats = new StatsScreen.GeneralStatsListWidget(this.minecraft);
        this.itemStats = new StatsScreen.ItemStatsListWidget(this.minecraft);
        this.mobStats = new StatsScreen.EntityStatsListWidget(this.minecraft);
    }

    public void addButtons() {
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height - 28, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                StatsScreen.this.minecraft.openScreen(StatsScreen.this.parent);
            }
        });
        this.addButton(new ButtonWidget(1, this.width / 2 - 120, this.height - 52, 80, 20, I18n.translate("stat.generalButton")) {
            @Override
            public void click(double d, double e) {
                StatsScreen.this.selectedStatsList = StatsScreen.this.generalStats;
            }
        });
        ButtonWidget buttonWidget = this.addButton(new ButtonWidget(3, this.width / 2 - 40, this.height - 52, 80, 20, I18n.translate("stat.itemsButton")) {
            @Override
            public void click(double d, double e) {
                StatsScreen.this.selectedStatsList = StatsScreen.this.itemStats;
            }
        });
        ButtonWidget buttonWidget2 = this.addButton(new ButtonWidget(4, this.width / 2 + 40, this.height - 52, 80, 20, I18n.translate("stat.mobsButton")) {
            @Override
            public void click(double d, double e) {
                StatsScreen.this.selectedStatsList = StatsScreen.this.mobStats;
            }
        });
        if (this.itemStats.size() == 0) {
            buttonWidget.active = false;
        }

        if (this.mobStats.size() == 0) {
            buttonWidget2.active = false;
        }

        this.children.add((ContainerEventHandler)() -> this.selectedStatsList);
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
                this.height / 2 + this.textRenderer.fontHeight * 2,
                16777215
            );
        } else {
            this.selectedStatsList.render(i, j, f);
            this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
            super.render(i, j, f);
        }
    }

    @Override
    public void createGui() {
        if (this.downloadingStats) {
            this.initTabs();
            this.addButtons();
            this.selectedStatsList = this.generalStats;
            this.downloadingStats = false;
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return !this.downloadingStats;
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
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(STATS_ICONS_LOCATION);
        float f = 0.0078125F;
        float g = 0.0078125F;
        int m = 18;
        int n = 18;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(i + 0, j + 18, this.drawOffset).texture((k + 0) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
        bufferBuilder.vertex(i + 18, j + 18, this.drawOffset).texture((k + 18) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
        bufferBuilder.vertex(i + 18, j + 0, this.drawOffset).texture((k + 18) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
        bufferBuilder.vertex(i + 0, j + 0, this.drawOffset).texture((k + 0) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
        tesselator.end();
    }

    @Environment(EnvType.CLIENT)
    class EntityStatsListWidget extends ListWidget {
        private final List<EntityType<?>> entries = Lists.newArrayList();

        public EntityStatsListWidget(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, StatsScreen.this.textRenderer.fontHeight * 4);
            this.setRenderSelectionHighlight(false);

            for (EntityType<?> entityType : EntityType.REGISTRY) {
                if (StatsScreen.this.stats.get(Stats.KILLED.get(entityType)) > 0 || StatsScreen.this.stats.get(Stats.KILLED_BY.get(entityType)) > 0) {
                    this.entries.add(entityType);
                }
            }
        }

        @Override
        protected int size() {
            return this.entries.size();
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return false;
        }

        @Override
        protected int getHeight() {
            return this.size() * StatsScreen.this.textRenderer.fontHeight * 4;
        }

        @Override
        protected void renderBackground() {
            StatsScreen.this.renderBackground();
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
            EntityType<?> entityType = this.entries.get(i);
            String string = I18n.translate(Utils.makeTranslationKey("entity", EntityType.getKey(entityType)));
            int o = StatsScreen.this.stats.get(Stats.KILLED.get(entityType));
            int p = StatsScreen.this.stats.get(Stats.KILLED_BY.get(entityType));
            this.drawString(StatsScreen.this.textRenderer, string, j + 2 - 10, k + 1, 16777215);
            this.drawString(
                StatsScreen.this.textRenderer, this.m_91521691(string, o), j + 2, k + 1 + StatsScreen.this.textRenderer.fontHeight, o == 0 ? 6316128 : 9474192
            );
            this.drawString(
                StatsScreen.this.textRenderer,
                this.m_29637757(string, p),
                j + 2,
                k + 1 + StatsScreen.this.textRenderer.fontHeight * 2,
                p == 0 ? 6316128 : 9474192
            );
        }

        private String m_91521691(String string, int i) {
            String string2 = Stats.KILLED.getTranslationKey();
            return i == 0 ? I18n.translate(string2 + ".none", string) : I18n.translate(string2, i, string);
        }

        private String m_29637757(String string, int i) {
            String string2 = Stats.KILLED_BY.getTranslationKey();
            return i == 0 ? I18n.translate(string2 + ".none", string) : I18n.translate(string2, string, i);
        }
    }

    @Environment(EnvType.CLIENT)
    class GeneralStatsListWidget extends ListWidget {
        private Iterator<Stat<Identifier>> f_41190645;

        public GeneralStatsListWidget(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 10);
            this.setRenderSelectionHighlight(false);
        }

        @Override
        protected int size() {
            return Stats.CUSTOM.size();
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return false;
        }

        @Override
        protected int getHeight() {
            return this.size() * 10;
        }

        @Override
        protected void renderBackground() {
            StatsScreen.this.renderBackground();
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
            if (i == 0) {
                this.f_41190645 = Stats.CUSTOM.iterator();
            }

            Stat<Identifier> stat = this.f_41190645.next();
            TranslatableText translatableText = new TranslatableText("stat." + stat.getValue().toString().replace(':', '.'));
            translatableText.getStyle().setColor(Formatting.GRAY);
            this.drawString(StatsScreen.this.textRenderer, translatableText.getString(), j + 2, k + 1, i % 2 == 0 ? 16777215 : 9474192);
            String string = stat.format(StatsScreen.this.stats.get(stat));
            this.drawString(
                StatsScreen.this.textRenderer, string, j + 2 + 213 - StatsScreen.this.textRenderer.getWidth(string), k + 1, i % 2 == 0 ? 16777215 : 9474192
            );
        }
    }

    @Environment(EnvType.CLIENT)
    class ItemStatsListWidget extends ListWidget {
        protected final List<StatType<Block>> f_31278259;
        protected final List<StatType<Item>> f_40303765;
        private final int[] f_70423008 = new int[]{3, 4, 1, 2, 5, 6};
        protected int f_48536713 = -1;
        protected final List<Item> f_18920701;
        protected final Comparator<Item> f_88599341 = new StatsScreen.ItemStatsListWidget.C_53458528();
        @Nullable
        protected StatType<?> f_88023247;
        protected int f_84855980;

        public ItemStatsListWidget(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 20);
            this.f_31278259 = Lists.newArrayList();
            this.f_31278259.add(Stats.MINED);
            this.f_40303765 = Lists.newArrayList(Stats.BROKEN, Stats.CRAFTED, Stats.USED, Stats.PICKED_UP, Stats.DROPPED);
            this.setRenderSelectionHighlight(false);
            this.setHeader(true, 20);
            Set<Item> set = Sets.newIdentityHashSet();

            for (Item item : Item.REGISTRY) {
                boolean bl = false;

                for (StatType<Item> statType : this.f_40303765) {
                    if (statType.contains(item) && StatsScreen.this.stats.get(statType.get(item)) > 0) {
                        bl = true;
                    }
                }

                if (bl) {
                    set.add(item);
                }
            }

            for (Block block : Block.REGISTRY) {
                boolean bl2 = false;

                for (StatType<Block> statType2 : this.f_31278259) {
                    if (statType2.contains(block) && StatsScreen.this.stats.get(statType2.get(block)) > 0) {
                        bl2 = true;
                    }
                }

                if (bl2) {
                    set.add(block.asItem());
                }
            }

            set.remove(Items.AIR);
            this.f_18920701 = Lists.newArrayList(set);
        }

        @Override
        protected void renderHeader(int i, int j, Tesselator tesselator) {
            if (!this.minecraft.mouseHandler.isLeftPressed()) {
                this.f_48536713 = -1;
            }

            for (int k = 0; k < this.f_70423008.length; k++) {
                StatsScreen.this.renderSlot(i + StatsScreen.this.m_90756019(k) - 18, j + 1, 0, this.f_48536713 == k ? 0 : 18);
            }

            if (this.f_88023247 != null) {
                int l = StatsScreen.this.m_90756019(this.m_69691116(this.f_88023247)) - 36;
                int m = this.f_84855980 == 1 ? 2 : 1;
                StatsScreen.this.renderSlot(i + l, j + 1, 18 * m, 0);
            }

            for (int n = 0; n < this.f_70423008.length; n++) {
                int o = this.f_48536713 != n ? 0 : 1;
                StatsScreen.this.renderSlot(i + StatsScreen.this.m_90756019(n) - 18 + o, j + 1 + o, 18 * this.f_70423008[n], 18);
            }
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
            Item item = this.m_47326345(i);
            StatsScreen.this.renderStatIcon(j + 40, k, item);

            for (int o = 0; o < this.f_31278259.size(); o++) {
                Stat<Block> stat;
                if (item instanceof BlockItem) {
                    stat = this.f_31278259.get(o).get(((BlockItem)item).getBlock());
                } else {
                    stat = null;
                }

                this.m_09650110(stat, j + StatsScreen.this.m_90756019(o), k, i % 2 == 0);
            }

            for (int p = 0; p < this.f_40303765.size(); p++) {
                this.m_09650110(this.f_40303765.get(p).get(item), j + StatsScreen.this.m_90756019(p + this.f_31278259.size()), k, i % 2 == 0);
            }
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return false;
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
            this.f_48536713 = -1;

            for (int k = 0; k < this.f_70423008.length; k++) {
                int l = i - StatsScreen.this.m_90756019(k);
                if (l >= -36 && l <= 0) {
                    this.f_48536713 = k;
                    break;
                }
            }

            if (this.f_48536713 >= 0) {
                this.m_82031524(this.m_83206077(this.f_48536713));
                this.minecraft.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
        }

        private StatType<?> m_83206077(int i) {
            return i < this.f_31278259.size() ? this.f_31278259.get(i) : this.f_40303765.get(i - this.f_31278259.size());
        }

        private int m_69691116(StatType<?> statType) {
            int i = this.f_31278259.indexOf(statType);
            if (i >= 0) {
                return i;
            }

            int j = this.f_40303765.indexOf(statType);
            return j >= 0 ? j + this.f_31278259.size() : -1;
        }

        @Override
        protected final int size() {
            return this.f_18920701.size();
        }

        protected final Item m_47326345(int i) {
            return this.f_18920701.get(i);
        }

        protected void m_09650110(@Nullable Stat<?> stat, int i, int j, boolean bl) {
            String string = stat == null ? "-" : stat.format(StatsScreen.this.stats.get(stat));
            this.drawString(StatsScreen.this.textRenderer, string, i - StatsScreen.this.textRenderer.getWidth(string), j + 5, bl ? 16777215 : 9474192);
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

                    Item item = this.m_47326345(k);
                    this.m_35581973(this.m_80279886(item), i, j);
                } else {
                    Text text = null;
                    int m = i - l;

                    for (int n = 0; n < this.f_70423008.length; n++) {
                        int o = StatsScreen.this.m_90756019(n);
                        if (m >= o - 18 && m <= o) {
                            text = new TranslatableText(this.m_83206077(n).getTranslationKey());
                            break;
                        }
                    }

                    this.m_35581973(text, i, j);
                }
            }
        }

        protected void m_35581973(@Nullable Text text, int i, int j) {
            if (text != null) {
                String string = text.getFormattedString();
                int k = i + 12;
                int l = j - 12;
                int m = StatsScreen.this.textRenderer.getWidth(string);
                this.fillGradient(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
                StatsScreen.this.textRenderer.drawWithShadow(string, k, l, -1);
            }
        }

        protected Text m_80279886(Item item) {
            return item.getName();
        }

        protected void m_82031524(StatType<?> statType) {
            if (statType != this.f_88023247) {
                this.f_88023247 = statType;
                this.f_84855980 = -1;
            } else if (this.f_84855980 == -1) {
                this.f_84855980 = 1;
            } else {
                this.f_88023247 = null;
                this.f_84855980 = 0;
            }

            this.f_18920701.sort(this.f_88599341);
        }

        @Environment(EnvType.CLIENT)
        class C_53458528 implements Comparator<Item> {
            private C_53458528() {
            }

            public int compare(Item item, Item item2) {
                int i;
                int j;
                if (ItemStatsListWidget.this.f_88023247 == null) {
                    i = 0;
                    j = 0;
                } else if (ItemStatsListWidget.this.f_31278259.contains(ItemStatsListWidget.this.f_88023247)) {
                    StatType<Block> statType = (StatType<Block>)ItemStatsListWidget.this.f_88023247;
                    i = item instanceof BlockItem ? StatsScreen.this.stats.get(statType, ((BlockItem)item).getBlock()) : -1;
                    j = item2 instanceof BlockItem ? StatsScreen.this.stats.get(statType, ((BlockItem)item2).getBlock()) : -1;
                } else {
                    StatType<Item> statType2 = (StatType<Item>)ItemStatsListWidget.this.f_88023247;
                    i = StatsScreen.this.stats.get(statType2, item);
                    j = StatsScreen.this.stats.get(statType2, item2);
                }

                return i == j
                    ? ItemStatsListWidget.this.f_84855980 * Integer.compare(Item.getId(item), Item.getId(item2))
                    : ItemStatsListWidget.this.f_84855980 * Integer.compare(i, j);
            }
        }
    }
}

