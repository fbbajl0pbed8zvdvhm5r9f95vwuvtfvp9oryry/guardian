package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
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
import net.minecraft.entity.Entities;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.ItemStat;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen implements StatsListener {
    protected Screen parent;
    protected String title = "Select world";
    private StatsScreen.GeneralStatsListWidget generalStats;
    private StatsScreen.ItemStatsListWidget itemStats;
    private StatsScreen.StatsListWidget blockStats;
    private StatsScreen.EntityStatsListWidget mobStats;
    private PlayerStats stats;
    private ListWidget selectedStatsList;
    private boolean downloadingStats = true;

    public StatsScreen(Screen screen, PlayerStats playerStats) {
        this.parent = screen;
        this.stats = playerStats;
    }

    @Override
    public void init() {
        this.title = I18n.translate("gui.stats");
        this.downloadingStats = true;
        this.minecraft.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Status.REQUEST_STATS));
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        if (this.selectedStatsList != null) {
            this.selectedStatsList.handleMouse();
        }
    }

    public void createLists() {
        this.generalStats = new StatsScreen.GeneralStatsListWidget(this.minecraft);
        this.generalStats.setScrollButtonIds(1, 1);
        this.itemStats = new StatsScreen.ItemStatsListWidget(this.minecraft);
        this.itemStats.setScrollButtonIds(1, 1);
        this.blockStats = new StatsScreen.StatsListWidget(this.minecraft);
        this.blockStats.setScrollButtonIds(1, 1);
        this.mobStats = new StatsScreen.EntityStatsListWidget(this.minecraft);
        this.mobStats.setScrollButtonIds(1, 1);
    }

    public void createButtons() {
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4, this.height - 28, 150, 20, I18n.translate("gui.done")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 160, this.height - 52, 80, 20, I18n.translate("stat.generalButton")));
        ButtonWidget buttonWidget;
        this.buttons.add(buttonWidget = new ButtonWidget(2, this.width / 2 - 80, this.height - 52, 80, 20, I18n.translate("stat.blocksButton")));
        ButtonWidget buttonWidget2;
        this.buttons.add(buttonWidget2 = new ButtonWidget(3, this.width / 2, this.height - 52, 80, 20, I18n.translate("stat.itemsButton")));
        ButtonWidget buttonWidget3;
        this.buttons.add(buttonWidget3 = new ButtonWidget(4, this.width / 2 + 80, this.height - 52, 80, 20, I18n.translate("stat.mobsButton")));
        if (this.blockStats.size() == 0) {
            buttonWidget.active = false;
        }

        if (this.itemStats.size() == 0) {
            buttonWidget2.active = false;
        }

        if (this.mobStats.size() == 0) {
            buttonWidget3.active = false;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (buttonWidget.id == 1) {
                this.selectedStatsList = this.generalStats;
            } else if (buttonWidget.id == 3) {
                this.selectedStatsList = this.itemStats;
            } else if (buttonWidget.id == 2) {
                this.selectedStatsList = this.blockStats;
            } else if (buttonWidget.id == 4) {
                this.selectedStatsList = this.mobStats;
            } else {
                this.selectedStatsList.buttonClicked(buttonWidget);
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.downloadingStats) {
            this.renderBackground();
            this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
            this.drawCenteredString(
                this.textRenderer,
                PROGRESS_BAR_STAGES[(int)(Minecraft.getTime() / 150L % PROGRESS_BAR_STAGES.length)],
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
    public void onStatsReady() {
        if (this.downloadingStats) {
            this.createLists();
            this.createButtons();
            this.selectedStatsList = this.generalStats;
            this.downloadingStats = false;
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return !this.downloadingStats;
    }

    private void renderStatIcon(int i, int j, Item item) {
        this.renderSlot(i + 1, j + 1);
        GlStateManager.enableRescaleNormal();
        Lighting.turnOnGui();
        this.itemRenderer.renderGuiItemModel(new ItemStack(item), i + 2, j + 2);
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
    abstract class AbstractStatsListWidget extends ListWidget {
        protected int clickedIconId = -1;
        protected List<ItemStat> entries;
        protected Comparator<ItemStat> statComparator;
        protected int selectedTab = -1;
        protected int statSortOrder;

        protected AbstractStatsListWidget(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 20);
            this.setRenderSelectionHighlight(false);
            this.setHeader(true, 20);
        }

        @Override
        protected void entryClicked(int i, boolean bl, int j, int k) {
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
        protected void renderHeader(int i, int j, Tesselator tesselator) {
            if (!Mouse.isButtonDown(0)) {
                this.clickedIconId = -1;
            }

            if (this.clickedIconId == 0) {
                StatsScreen.this.renderSlot(i + 115 - 18, j + 1, 0, 0);
            } else {
                StatsScreen.this.renderSlot(i + 115 - 18, j + 1, 0, 18);
            }

            if (this.clickedIconId == 1) {
                StatsScreen.this.renderSlot(i + 165 - 18, j + 1, 0, 0);
            } else {
                StatsScreen.this.renderSlot(i + 165 - 18, j + 1, 0, 18);
            }

            if (this.clickedIconId == 2) {
                StatsScreen.this.renderSlot(i + 215 - 18, j + 1, 0, 0);
            } else {
                StatsScreen.this.renderSlot(i + 215 - 18, j + 1, 0, 18);
            }

            if (this.clickedIconId == 3) {
                StatsScreen.this.renderSlot(i + 265 - 18, j + 1, 0, 0);
            } else {
                StatsScreen.this.renderSlot(i + 265 - 18, j + 1, 0, 18);
            }

            if (this.clickedIconId == 4) {
                StatsScreen.this.renderSlot(i + 315 - 18, j + 1, 0, 0);
            } else {
                StatsScreen.this.renderSlot(i + 315 - 18, j + 1, 0, 18);
            }

            if (this.selectedTab != -1) {
                int k = 79;
                int l = 18;
                if (this.selectedTab == 1) {
                    k = 129;
                } else if (this.selectedTab == 2) {
                    k = 179;
                } else if (this.selectedTab == 3) {
                    k = 229;
                } else if (this.selectedTab == 4) {
                    k = 279;
                }

                if (this.statSortOrder == 1) {
                    l = 36;
                }

                StatsScreen.this.renderSlot(i + k, j + 1, l, 0);
            }
        }

        @Override
        protected void headerClicked(int i, int j) {
            this.clickedIconId = -1;
            if (i >= 79 && i < 115) {
                this.clickedIconId = 0;
            } else if (i >= 129 && i < 165) {
                this.clickedIconId = 1;
            } else if (i >= 179 && i < 215) {
                this.clickedIconId = 2;
            } else if (i >= 229 && i < 265) {
                this.clickedIconId = 3;
            } else if (i >= 279 && i < 315) {
                this.clickedIconId = 4;
            }

            if (this.clickedIconId >= 0) {
                this.click(this.clickedIconId);
                this.minecraft.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
        }

        @Override
        protected final int size() {
            return this.entries.size();
        }

        protected final ItemStat getEntry(int i) {
            return this.entries.get(i);
        }

        protected abstract String getColumnHeader(int i);

        protected void renderStat(Stat stat, int i, int j, boolean bl) {
            if (stat != null) {
                String string = stat.format(StatsScreen.this.stats.get(stat));
                StatsScreen.this.drawString(
                    StatsScreen.this.textRenderer, string, i - StatsScreen.this.textRenderer.getWidth(string), j + 5, bl ? 16777215 : 9474192
                );
            } else {
                String string2 = "-";
                StatsScreen.this.drawString(
                    StatsScreen.this.textRenderer, string2, i - StatsScreen.this.textRenderer.getWidth(string2), j + 5, bl ? 16777215 : 9474192
                );
            }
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

                    ItemStat itemStat = this.getEntry(k);
                    this.renderStat(itemStat, i, j);
                } else {
                    String string = "";
                    if (i >= l + 115 - 18 && i <= l + 115) {
                        string = this.getColumnHeader(0);
                    } else if (i >= l + 165 - 18 && i <= l + 165) {
                        string = this.getColumnHeader(1);
                    } else if (i >= l + 215 - 18 && i <= l + 215) {
                        string = this.getColumnHeader(2);
                    } else if (i >= l + 265 - 18 && i <= l + 265) {
                        string = this.getColumnHeader(3);
                    } else {
                        if (i < l + 315 - 18 || i > l + 315) {
                            return;
                        }

                        string = this.getColumnHeader(4);
                    }

                    string = ("" + I18n.translate(string)).trim();
                    if (!string.isEmpty()) {
                        int m = i + 12;
                        int n = j - 12;
                        int o = StatsScreen.this.textRenderer.getWidth(string);
                        StatsScreen.this.fillGradient(m - 3, n - 3, m + o + 3, n + 8 + 3, -1073741824, -1073741824);
                        StatsScreen.this.textRenderer.drawWithShadow(string, m, n, -1);
                    }
                }
            }
        }

        protected void renderStat(ItemStat itemStat, int i, int j) {
            if (itemStat != null) {
                Item item = itemStat.getItem();
                ItemStack itemStack = new ItemStack(item);
                String string = itemStack.getTranslationKey();
                String string2 = ("" + I18n.translate(string + ".name")).trim();
                if (!string2.isEmpty()) {
                    int k = i + 12;
                    int l = j - 12;
                    int m = StatsScreen.this.textRenderer.getWidth(string2);
                    StatsScreen.this.fillGradient(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
                    StatsScreen.this.textRenderer.drawWithShadow(string2, k, l, -1);
                }
            }
        }

        protected void click(int i) {
            if (i != this.selectedTab) {
                this.selectedTab = i;
                this.statSortOrder = -1;
            } else if (this.statSortOrder == -1) {
                this.statSortOrder = 1;
            } else {
                this.selectedTab = -1;
                this.statSortOrder = 0;
            }

            Collections.sort(this.entries, this.statComparator);
        }
    }

    @Environment(EnvType.CLIENT)
    class EntityStatsListWidget extends ListWidget {
        private final List<Entities.SpawnEggData> entries = Lists.newArrayList();

        public EntityStatsListWidget(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, StatsScreen.this.textRenderer.fontHeight * 4);
            this.setRenderSelectionHighlight(false);

            for (Entities.SpawnEggData spawnEggData : Entities.SPAWN_EGG_DATA.values()) {
                if (StatsScreen.this.stats.get(spawnEggData.killEntityStat) > 0 || StatsScreen.this.stats.get(spawnEggData.entityKilledByStat) > 0) {
                    this.entries.add(spawnEggData);
                }
            }
        }

        @Override
        protected int size() {
            return this.entries.size();
        }

        @Override
        protected void entryClicked(int i, boolean bl, int j, int k) {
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
        protected void renderEntry(int i, int j, int k, int l, int m, int n) {
            Entities.SpawnEggData spawnEggData = this.entries.get(i);
            String string = I18n.translate("entity." + spawnEggData.id + ".name");
            int o = StatsScreen.this.stats.get(spawnEggData.killEntityStat);
            int p = StatsScreen.this.stats.get(spawnEggData.entityKilledByStat);
            String string2 = I18n.translate("stat.entityKills", o, string);
            String string3 = I18n.translate("stat.entityKilledBy", string, p);
            if (o == 0) {
                string2 = I18n.translate("stat.entityKills.none", string);
            }

            if (p == 0) {
                string3 = I18n.translate("stat.entityKilledBy.none", string);
            }

            StatsScreen.this.drawString(StatsScreen.this.textRenderer, string, j + 2 - 10, k + 1, 16777215);
            StatsScreen.this.drawString(
                StatsScreen.this.textRenderer, string2, j + 2, k + 1 + StatsScreen.this.textRenderer.fontHeight, o == 0 ? 6316128 : 9474192
            );
            StatsScreen.this.drawString(
                StatsScreen.this.textRenderer, string3, j + 2, k + 1 + StatsScreen.this.textRenderer.fontHeight * 2, p == 0 ? 6316128 : 9474192
            );
        }
    }

    @Environment(EnvType.CLIENT)
    class GeneralStatsListWidget extends ListWidget {
        public GeneralStatsListWidget(Minecraft minecraft) {
            super(minecraft, StatsScreen.this.width, StatsScreen.this.height, 32, StatsScreen.this.height - 64, 10);
            this.setRenderSelectionHighlight(false);
        }

        @Override
        protected int size() {
            return Stats.GENERAL.size();
        }

        @Override
        protected void entryClicked(int i, boolean bl, int j, int k) {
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
        protected void renderEntry(int i, int j, int k, int l, int m, int n) {
            Stat stat = Stats.GENERAL.get(i);
            StatsScreen.this.drawString(StatsScreen.this.textRenderer, stat.getDecoratedName().getString(), j + 2, k + 1, i % 2 == 0 ? 16777215 : 9474192);
            String string = stat.format(StatsScreen.this.stats.get(stat));
            StatsScreen.this.drawString(
                StatsScreen.this.textRenderer, string, j + 2 + 213 - StatsScreen.this.textRenderer.getWidth(string), k + 1, i % 2 == 0 ? 16777215 : 9474192
            );
        }
    }

    @Environment(EnvType.CLIENT)
    class ItemStatsListWidget extends StatsScreen.AbstractStatsListWidget {
        public ItemStatsListWidget(Minecraft minecraft) {
            super(minecraft);
            this.entries = Lists.newArrayList();

            for (ItemStat itemStat : Stats.USED) {
                boolean bl = false;
                Item item = itemStat.getItem();
                if (StatsScreen.this.stats.get(itemStat) > 0) {
                    bl = true;
                } else if (Stats.itemBroken(item) != null && StatsScreen.this.stats.get(Stats.itemBroken(item)) > 0) {
                    bl = true;
                } else if (Stats.itemCrafted(item) != null && StatsScreen.this.stats.get(Stats.itemCrafted(item)) > 0) {
                    bl = true;
                } else if (Stats.itemPickedUp(item) != null && StatsScreen.this.stats.get(Stats.itemPickedUp(item)) > 0) {
                    bl = true;
                } else if (Stats.itemDropped(item) != null && StatsScreen.this.stats.get(Stats.itemDropped(item)) > 0) {
                    bl = true;
                }

                if (bl) {
                    this.entries.add(itemStat);
                }
            }

            this.statComparator = new Comparator<ItemStat>() {
                public int compare(ItemStat itemStat, ItemStat itemStat2) {
                    Item item = itemStat.getItem();
                    Item item2 = itemStat2.getItem();
                    int i = Item.getId(item);
                    int j = Item.getId(item2);
                    Stat stat = null;
                    Stat stat2 = null;
                    if (ItemStatsListWidget.this.selectedTab == 0) {
                        stat = Stats.itemBroken(item);
                        stat2 = Stats.itemBroken(item2);
                    } else if (ItemStatsListWidget.this.selectedTab == 1) {
                        stat = Stats.itemCrafted(item);
                        stat2 = Stats.itemCrafted(item2);
                    } else if (ItemStatsListWidget.this.selectedTab == 2) {
                        stat = Stats.itemUsed(item);
                        stat2 = Stats.itemUsed(item2);
                    } else if (ItemStatsListWidget.this.selectedTab == 3) {
                        stat = Stats.itemPickedUp(item);
                        stat2 = Stats.itemPickedUp(item2);
                    } else if (ItemStatsListWidget.this.selectedTab == 4) {
                        stat = Stats.itemDropped(item);
                        stat2 = Stats.itemDropped(item2);
                    }

                    if (stat != null || stat2 != null) {
                        if (stat == null) {
                            return 1;
                        }

                        if (stat2 == null) {
                            return -1;
                        }

                        int k = StatsScreen.this.stats.get(stat);
                        int l = StatsScreen.this.stats.get(stat2);
                        if (k != l) {
                            return (k - l) * ItemStatsListWidget.this.statSortOrder;
                        }
                    }

                    return i - j;
                }
            };
        }

        @Override
        protected void renderHeader(int i, int j, Tesselator tesselator) {
            super.renderHeader(i, j, tesselator);
            if (this.clickedIconId == 0) {
                StatsScreen.this.renderSlot(i + 115 - 18 + 1, j + 1 + 1, 72, 18);
            } else {
                StatsScreen.this.renderSlot(i + 115 - 18, j + 1, 72, 18);
            }

            if (this.clickedIconId == 1) {
                StatsScreen.this.renderSlot(i + 165 - 18 + 1, j + 1 + 1, 18, 18);
            } else {
                StatsScreen.this.renderSlot(i + 165 - 18, j + 1, 18, 18);
            }

            if (this.clickedIconId == 2) {
                StatsScreen.this.renderSlot(i + 215 - 18 + 1, j + 1 + 1, 36, 18);
            } else {
                StatsScreen.this.renderSlot(i + 215 - 18, j + 1, 36, 18);
            }

            if (this.clickedIconId == 3) {
                StatsScreen.this.renderSlot(i + 265 - 18 + 1, j + 1 + 1, 90, 18);
            } else {
                StatsScreen.this.renderSlot(i + 265 - 18, j + 1, 90, 18);
            }

            if (this.clickedIconId == 4) {
                StatsScreen.this.renderSlot(i + 315 - 18 + 1, j + 1 + 1, 108, 18);
            } else {
                StatsScreen.this.renderSlot(i + 315 - 18, j + 1, 108, 18);
            }
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n) {
            ItemStat itemStat = this.getEntry(i);
            Item item = itemStat.getItem();
            StatsScreen.this.renderStatIcon(j + 40, k, item);
            this.renderStat(Stats.itemBroken(item), j + 115, k, i % 2 == 0);
            this.renderStat(Stats.itemCrafted(item), j + 165, k, i % 2 == 0);
            this.renderStat(itemStat, j + 215, k, i % 2 == 0);
            this.renderStat(Stats.itemPickedUp(item), j + 265, k, i % 2 == 0);
            this.renderStat(Stats.itemDropped(item), j + 315, k, i % 2 == 0);
        }

        @Override
        protected String getColumnHeader(int i) {
            if (i == 1) {
                return "stat.crafted";
            } else if (i == 2) {
                return "stat.used";
            } else if (i == 3) {
                return "stat.pickup";
            } else {
                return i == 4 ? "stat.dropped" : "stat.depleted";
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class StatsListWidget extends StatsScreen.AbstractStatsListWidget {
        public StatsListWidget(Minecraft minecraft) {
            super(minecraft);
            this.entries = Lists.newArrayList();

            for (ItemStat itemStat : Stats.MINED) {
                boolean bl = false;
                Item item = itemStat.getItem();
                if (StatsScreen.this.stats.get(itemStat) > 0) {
                    bl = true;
                } else if (Stats.itemUsed(item) != null && StatsScreen.this.stats.get(Stats.itemUsed(item)) > 0) {
                    bl = true;
                } else if (Stats.itemCrafted(item) != null && StatsScreen.this.stats.get(Stats.itemCrafted(item)) > 0) {
                    bl = true;
                } else if (Stats.itemPickedUp(item) != null && StatsScreen.this.stats.get(Stats.itemPickedUp(item)) > 0) {
                    bl = true;
                } else if (Stats.itemDropped(item) != null && StatsScreen.this.stats.get(Stats.itemDropped(item)) > 0) {
                    bl = true;
                }

                if (bl) {
                    this.entries.add(itemStat);
                }
            }

            this.statComparator = new Comparator<ItemStat>() {
                public int compare(ItemStat itemStat, ItemStat itemStat2) {
                    Item item = itemStat.getItem();
                    Item item2 = itemStat2.getItem();
                    Stat stat = null;
                    Stat stat2 = null;
                    if (StatsListWidget.this.selectedTab == 2) {
                        stat = Stats.blockMined(Block.byItem(item));
                        stat2 = Stats.blockMined(Block.byItem(item2));
                    } else if (StatsListWidget.this.selectedTab == 0) {
                        stat = Stats.itemCrafted(item);
                        stat2 = Stats.itemCrafted(item2);
                    } else if (StatsListWidget.this.selectedTab == 1) {
                        stat = Stats.itemUsed(item);
                        stat2 = Stats.itemUsed(item2);
                    } else if (StatsListWidget.this.selectedTab == 3) {
                        stat = Stats.itemPickedUp(item);
                        stat2 = Stats.itemPickedUp(item2);
                    } else if (StatsListWidget.this.selectedTab == 4) {
                        stat = Stats.itemDropped(item);
                        stat2 = Stats.itemDropped(item2);
                    }

                    if (stat != null || stat2 != null) {
                        if (stat == null) {
                            return 1;
                        }

                        if (stat2 == null) {
                            return -1;
                        }

                        int i = StatsScreen.this.stats.get(stat);
                        int j = StatsScreen.this.stats.get(stat2);
                        if (i != j) {
                            return (i - j) * StatsListWidget.this.statSortOrder;
                        }
                    }

                    return Item.getId(item) - Item.getId(item2);
                }
            };
        }

        @Override
        protected void renderHeader(int i, int j, Tesselator tesselator) {
            super.renderHeader(i, j, tesselator);
            if (this.clickedIconId == 0) {
                StatsScreen.this.renderSlot(i + 115 - 18 + 1, j + 1 + 1, 18, 18);
            } else {
                StatsScreen.this.renderSlot(i + 115 - 18, j + 1, 18, 18);
            }

            if (this.clickedIconId == 1) {
                StatsScreen.this.renderSlot(i + 165 - 18 + 1, j + 1 + 1, 36, 18);
            } else {
                StatsScreen.this.renderSlot(i + 165 - 18, j + 1, 36, 18);
            }

            if (this.clickedIconId == 2) {
                StatsScreen.this.renderSlot(i + 215 - 18 + 1, j + 1 + 1, 54, 18);
            } else {
                StatsScreen.this.renderSlot(i + 215 - 18, j + 1, 54, 18);
            }

            if (this.clickedIconId == 3) {
                StatsScreen.this.renderSlot(i + 265 - 18 + 1, j + 1 + 1, 90, 18);
            } else {
                StatsScreen.this.renderSlot(i + 265 - 18, j + 1, 90, 18);
            }

            if (this.clickedIconId == 4) {
                StatsScreen.this.renderSlot(i + 315 - 18 + 1, j + 1 + 1, 108, 18);
            } else {
                StatsScreen.this.renderSlot(i + 315 - 18, j + 1, 108, 18);
            }
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n) {
            ItemStat itemStat = this.getEntry(i);
            Item item = itemStat.getItem();
            StatsScreen.this.renderStatIcon(j + 40, k, item);
            this.renderStat(Stats.itemCrafted(item), j + 115, k, i % 2 == 0);
            this.renderStat(Stats.itemUsed(item), j + 165, k, i % 2 == 0);
            this.renderStat(itemStat, j + 215, k, i % 2 == 0);
            this.renderStat(Stats.itemPickedUp(item), j + 265, k, i % 2 == 0);
            this.renderStat(Stats.itemDropped(item), j + 315, k, i % 2 == 0);
        }

        @Override
        protected String getColumnHeader(int i) {
            if (i == 0) {
                return "stat.crafted";
            } else if (i == 1) {
                return "stat.used";
            } else if (i == 3) {
                return "stat.pickup";
            } else {
                return i == 4 ? "stat.dropped" : "stat.mined";
            }
        }
    }
}

