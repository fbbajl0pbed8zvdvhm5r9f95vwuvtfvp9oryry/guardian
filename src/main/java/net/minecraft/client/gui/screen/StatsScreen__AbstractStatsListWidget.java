package net.minecraft.client.gui.screen;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.ItemStat;
import net.minecraft.stat.Stat;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
abstract class StatsScreen__AbstractStatsListWidget extends ListWidget {
    protected int clickedIconId;
    protected List entries;
    protected Comparator statComparator;
    protected int selectedTab;
    protected int statSortOrder;

    protected StatsScreen__AbstractStatsListWidget(StatsScreen var1, Minecraft var2) {
        super(var2, var1.width, var1.height, 32, var1.height - 64, 20);
        this.f_78239547 = var1;
        this.clickedIconId = -1;
        this.selectedTab = -1;
        this.setRenderSelectionHighlight(false);
        this.setHeader(true, 20);
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return false;
    }

    @Override
    protected void renderBackground() {
        this.f_78239547.renderBackground();
    }

    @Override
    protected void renderHeader(int var1, int var2, Tesselator var3) {
        if (!Mouse.isButtonDown(0)) {
            this.clickedIconId = -1;
        }

        if (this.clickedIconId == 0) {
            StatsScreen.m_89183527(this.f_78239547, var1 + 115 - 18, var2 + 1, 0, 0);
        } else {
            StatsScreen.m_89183527(this.f_78239547, var1 + 115 - 18, var2 + 1, 0, 18);
        }

        if (this.clickedIconId == 1) {
            StatsScreen.m_89183527(this.f_78239547, var1 + 165 - 18, var2 + 1, 0, 0);
        } else {
            StatsScreen.m_89183527(this.f_78239547, var1 + 165 - 18, var2 + 1, 0, 18);
        }

        if (this.clickedIconId == 2) {
            StatsScreen.m_89183527(this.f_78239547, var1 + 215 - 18, var2 + 1, 0, 0);
        } else {
            StatsScreen.m_89183527(this.f_78239547, var1 + 215 - 18, var2 + 1, 0, 18);
        }

        if (this.selectedTab != -1) {
            short var4 = 79;
            byte var5 = 18;
            if (this.selectedTab == 1) {
                var4 = 129;
            } else if (this.selectedTab == 2) {
                var4 = 179;
            }

            if (this.statSortOrder == 1) {
                var5 = 36;
            }

            StatsScreen.m_89183527(this.f_78239547, var1 + var4, var2 + 1, var5, 0);
        }
    }

    @Override
    protected void headerClicked(int var1, int var2) {
        this.clickedIconId = -1;
        if (var1 >= 79 && var1 < 115) {
            this.clickedIconId = 0;
        } else if (var1 >= 129 && var1 < 165) {
            this.clickedIconId = 1;
        } else if (var1 >= 179 && var1 < 215) {
            this.clickedIconId = 2;
        }

        if (this.clickedIconId >= 0) {
            this.click(this.clickedIconId);
            this.minecraft.getSoundManager().play(SimpleSoundInstance.of(new Identifier("gui.button.press"), 1.0F));
        }
    }

    @Override
    protected final int size() {
        return this.entries.size();
    }

    protected final ItemStat getEntry(int var1) {
        return (ItemStat)this.entries.get(var1);
    }

    protected abstract String getColumnHeader(int i);

    protected void renderStat(Stat var1, int var2, int var3, boolean var4) {
        if (var1 != null) {
            String var5 = var1.format(StatsScreen.m_44330805(this.f_78239547).get(var1));
            this.f_78239547
                .drawString(
                    StatsScreen.m_64671058(this.f_78239547),
                    var5,
                    var2 - StatsScreen.m_21107745(this.f_78239547).getWidth(var5),
                    var3 + 5,
                    var4 ? 16777215 : 9474192
                );
        } else {
            String var6 = "-";
            this.f_78239547
                .drawString(
                    StatsScreen.m_30160757(this.f_78239547),
                    var6,
                    var2 - StatsScreen.m_37203484(this.f_78239547).getWidth(var6),
                    var3 + 5,
                    var4 ? 16777215 : 9474192
                );
        }
    }

    @Override
    protected void renderDecorations(int var1, int var2) {
        if (var2 >= this.minY && var2 <= this.maxY) {
            int var3 = this.getEntryAt(var1, var2);
            int var4 = this.width / 2 - 92 - 16;
            if (var3 >= 0) {
                if (var1 < var4 + 40 || var1 > var4 + 40 + 20) {
                    return;
                }

                ItemStat var11 = this.getEntry(var3);
                this.renderStat(var11, var1, var2);
            } else {
                String var5 = "";
                if (var1 >= var4 + 115 - 18 && var1 <= var4 + 115) {
                    var5 = this.getColumnHeader(0);
                } else if (var1 >= var4 + 165 - 18 && var1 <= var4 + 165) {
                    var5 = this.getColumnHeader(1);
                } else {
                    if (var1 < var4 + 215 - 18 || var1 > var4 + 215) {
                        return;
                    }

                    var5 = this.getColumnHeader(2);
                }

                var5 = ("" + I18n.translate(var5)).trim();
                if (var5.length() > 0) {
                    int var6 = var1 + 12;
                    int var7 = var2 - 12;
                    int var8 = StatsScreen.m_80304185(this.f_78239547).getWidth(var5);
                    StatsScreen.m_43130922(this.f_78239547, var6 - 3, var7 - 3, var6 + var8 + 3, var7 + 8 + 3, -1073741824, -1073741824);
                    StatsScreen.m_00124748(this.f_78239547).drawWithShadow(var5, var6, var7, -1);
                }
            }
        }
    }

    protected void renderStat(ItemStat var1, int var2, int var3) {
        if (var1 != null) {
            Item var4 = var1.getItem();
            ItemStack var5 = new ItemStack(var4);
            String var6 = var5.getTranslationKey();
            String var7 = ("" + I18n.translate(var6 + ".name")).trim();
            if (var7.length() > 0) {
                int var8 = var2 + 12;
                int var9 = var3 - 12;
                int var10 = StatsScreen.m_57575264(this.f_78239547).getWidth(var7);
                StatsScreen.m_61893581(this.f_78239547, var8 - 3, var9 - 3, var8 + var10 + 3, var9 + 8 + 3, -1073741824, -1073741824);
                StatsScreen.m_14645378(this.f_78239547).drawWithShadow(var7, var8, var9, -1);
            }
        }
    }

    protected void click(int var1) {
        if (var1 != this.selectedTab) {
            this.selectedTab = var1;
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

