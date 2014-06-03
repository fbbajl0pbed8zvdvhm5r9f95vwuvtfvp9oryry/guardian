package net.minecraft.client;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.stat.CraftingStat;
import net.minecraft.stat.Stat;
import net.minecraft.util.Identifier;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
abstract class class_408 extends ListWidget {
    protected int field_1340;
    protected List field_1341;
    protected Comparator field_1342;
    protected int field_1343;
    protected int field_1344;

    protected class_408(StatsScreen var1) {
        super(StatsScreen.method_1109(var1), var1.width, var1.height, 32, var1.height - 64, 20);
        this.field_1345 = var1;
        this.field_1340 = -1;
        this.field_1343 = -1;
        this.setRenderSelection(false);
        this.setRenderHeader(true, 20);
    }

    @Override
    protected void selectItem(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean isSelectedItem(int var1) {
        return false;
    }

    @Override
    protected void renderBackground() {
        this.field_1345.renderBackground();
    }

    @Override
    protected void renderHeader(int var1, int var2, Tessellator var3) {
        if (!Mouse.isButtonDown(0)) {
            this.field_1340 = -1;
        }

        if (this.field_1340 == 0) {
            StatsScreen.method_1099(this.field_1345, var1 + 115 - 18, var2 + 1, 0, 0);
        } else {
            StatsScreen.method_1099(this.field_1345, var1 + 115 - 18, var2 + 1, 0, 18);
        }

        if (this.field_1340 == 1) {
            StatsScreen.method_1099(this.field_1345, var1 + 165 - 18, var2 + 1, 0, 0);
        } else {
            StatsScreen.method_1099(this.field_1345, var1 + 165 - 18, var2 + 1, 0, 18);
        }

        if (this.field_1340 == 2) {
            StatsScreen.method_1099(this.field_1345, var1 + 215 - 18, var2 + 1, 0, 0);
        } else {
            StatsScreen.method_1099(this.field_1345, var1 + 215 - 18, var2 + 1, 0, 18);
        }

        if (this.field_1343 != -1) {
            short var4 = 79;
            byte var5 = 18;
            if (this.field_1343 == 1) {
                var4 = 129;
            } else if (this.field_1343 == 2) {
                var4 = 179;
            }

            if (this.field_1344 == 1) {
                var5 = 36;
            }

            StatsScreen.method_1099(this.field_1345, var1 + var4, var2 + 1, var5, 0);
        }
    }

    @Override
    protected void clickedHeader(int var1, int var2) {
        this.field_1340 = -1;
        if (var1 >= 79 && var1 < 115) {
            this.field_1340 = 0;
        } else if (var1 >= 129 && var1 < 165) {
            this.field_1340 = 1;
        } else if (var1 >= 179 && var1 < 215) {
            this.field_1340 = 2;
        }

        if (this.field_1340 >= 0) {
            this.method_1126(this.field_1340);
            StatsScreen.method_1111(this.field_1345).getSoundManager().play(PositionedSoundInstance.master(new Identifier("gui.button.press"), 1.0F));
        }
    }

    @Override
    protected final int getItemCount() {
        return this.field_1341.size();
    }

    protected final CraftingStat method_1125(int var1) {
        return (CraftingStat)this.field_1341.get(var1);
    }

    protected abstract String method_1124(int i);

    protected void method_1123(Stat var1, int var2, int var3, boolean var4) {
        if (var1 != null) {
            String var5 = var1.formatValue(StatsScreen.method_1106(this.field_1345).getStatLevel(var1));
            this.field_1345
                .drawString(
                    StatsScreen.method_1112(this.field_1345),
                    var5,
                    var2 - StatsScreen.method_1113(this.field_1345).getStringWidth(var5),
                    var3 + 5,
                    var4 ? 16777215 : 9474192
                );
        } else {
            String var6 = "-";
            this.field_1345
                .drawString(
                    StatsScreen.method_1114(this.field_1345),
                    var6,
                    var2 - StatsScreen.method_1115(this.field_1345).getStringWidth(var6),
                    var3 + 5,
                    var4 ? 16777215 : 9474192
                );
        }
    }

    @Override
    protected void renderDecorations(int var1, int var2) {
        if (var2 >= this.yStart && var2 <= this.yEnd) {
            int var3 = this.getItemAtPosition(var1, var2);
            int var4 = this.width / 2 - 92 - 16;
            if (var3 >= 0) {
                if (var1 < var4 + 40 || var1 > var4 + 40 + 20) {
                    return;
                }

                CraftingStat var11 = this.method_1125(var3);
                this.method_1122(var11, var1, var2);
            } else {
                String var5 = "";
                if (var1 >= var4 + 115 - 18 && var1 <= var4 + 115) {
                    var5 = this.method_1124(0);
                } else if (var1 >= var4 + 165 - 18 && var1 <= var4 + 165) {
                    var5 = this.method_1124(1);
                } else {
                    if (var1 < var4 + 215 - 18 || var1 > var4 + 215) {
                        return;
                    }

                    var5 = this.method_1124(2);
                }

                var5 = ("" + I18n.translate(var5)).trim();
                if (var5.length() > 0) {
                    int var6 = var1 + 12;
                    int var7 = var2 - 12;
                    int var8 = StatsScreen.method_1116(this.field_1345).getStringWidth(var5);
                    StatsScreen.method_1100(this.field_1345, var6 - 3, var7 - 3, var6 + var8 + 3, var7 + 8 + 3, -1073741824, -1073741824);
                    StatsScreen.method_1117(this.field_1345).method_956(var5, var6, var7, -1);
                }
            }
        }
    }

    protected void method_1122(CraftingStat var1, int var2, int var3) {
        if (var1 != null) {
            Item var4 = var1.getItem();
            String var5 = ("" + I18n.translate(var4.getTranslationKey() + ".name")).trim();
            if (var5.length() > 0) {
                int var6 = var2 + 12;
                int var7 = var3 - 12;
                int var8 = StatsScreen.method_1118(this.field_1345).getStringWidth(var5);
                StatsScreen.method_1103(this.field_1345, var6 - 3, var7 - 3, var6 + var8 + 3, var7 + 8 + 3, -1073741824, -1073741824);
                StatsScreen.method_1119(this.field_1345).method_956(var5, var6, var7, -1);
            }
        }
    }

    protected void method_1126(int var1) {
        if (var1 != this.field_1343) {
            this.field_1343 = var1;
            this.field_1344 = -1;
        } else if (this.field_1344 == -1) {
            this.field_1344 = 1;
        } else {
            this.field_1343 = -1;
            this.field_1344 = 0;
        }

        Collections.sort(this.field_1341, this.field_1342);
    }
}

