package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.Formatting;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_1500 extends ListWidget {
    public class_1500(class_1498 var1) {
        super(class_1498.method_5039(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.field_5867 = var1;
    }

    @Override
    protected int getEntryCount() {
        return class_1498.method_5043(this.field_5867).size() + 1;
    }

    @Override
    protected void method_1057(int var1, boolean var2) {
        if (var1 < class_1498.method_5043(this.field_5867).size()) {
            class_1498.method_5040(this.field_5867, var1);
            class_1513 var3 = (class_1513)class_1498.method_5043(this.field_5867).get(class_1498.method_5047(this.field_5867));
            class_1498.method_5049(this.field_5867).active = class_1498.method_5050(this.field_5867).session.username.equals(var3.field_5908);
            class_1498.method_5052(this.field_5867).active = var3.field_5907.equals("OPEN") && !var3.field_5911;
            if (var2 && class_1498.method_5052(this.field_5867).active) {
                class_1498.method_5044(this.field_5867, class_1498.method_5047(this.field_5867));
            }
        }
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == class_1498.method_5047(this.field_5867);
    }

    @Override
    protected int getMaxPosition() {
        return this.getEntryCount() * 36;
    }

    @Override
    protected void renderBackground() {
        this.field_5867.renderBackground();
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_1498.method_5043(this.field_5867).size()) {
            this.method_5068(var1, var2, var3, var4, var5);
        }
    }

    private void method_5068(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_1513 var6 = (class_1513)class_1498.method_5043(this.field_5867).get(var1);
        this.field_5867.drawWithShadow(class_1498.method_5056(this.field_5867), var6.method_5117(), var2 + 2, var3 + 1, 16777215);
        short var7 = 207;
        byte var8 = 24;
        if (var6.field_5911) {
            class_1498.method_5031(this.field_5867, var2 + var7, var3 + var8, this.lastMouseX, this.lastMouseY);
        } else if (var6.field_5907.equals("CLOSED")) {
            class_1498.method_5041(this.field_5867, var2 + var7, var3 + var8, this.lastMouseX, this.lastMouseY);
        } else {
            class_1498.method_5045(this.field_5867, var2 + var7, var3 + var8, this.lastMouseX, this.lastMouseY);
            this.method_5067(var1, var2, var3, var6);
        }

        this.field_5867.drawWithShadow(class_1498.method_5060(this.field_5867), var6.method_5112(), var2 + 2, var3 + 12, 7105644);
        this.field_5867.drawWithShadow(class_1498.method_5061(this.field_5867), var6.field_5908, var2 + 2, var3 + 12 + 11, 5000268);
    }

    private void method_5067(int var1, int var2, int var3, class_1513 var4) {
        if (var4.field_5910 != null) {
            synchronized (class_1498.method_5053()) {
                if (class_1498.method_5055() < 5 && !var4.field_5916) {
                    var4.field_5916 = true;
                    var4.field_5918 = -2L;
                    var4.field_5915 = "";
                    class_1498.method_5057();
                    new class_1501(this, var4).start();
                }
            }

            boolean var5 = var4.field_5913 > 60;
            boolean var6 = var4.field_5913 < 60;
            boolean var7 = var5 || var6;
            if (var4.field_5915 != null) {
                this.field_5867
                    .drawWithShadow(
                        class_1498.method_5062(this.field_5867),
                        var4.field_5915,
                        var2 + 215 - class_1498.method_5063(this.field_5867).getStringWidth(var4.field_5915),
                        var3 + 12,
                        8421504
                    );
            }

            if (var7) {
                String var8 = Formatting.DARK_RED + var4.field_5914;
                this.field_5867
                    .drawWithShadow(
                        class_1498.method_5064(this.field_5867),
                        var8,
                        var2 + 200 - class_1498.method_5065(this.field_5867).getStringWidth(var8),
                        var3 + 1,
                        8421504
                    );
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            class_1498.method_5066(this.field_5867).textureManager.method_5146("/gui/icons.png");
            byte var13 = 0;
            int var9 = 0;
            String var10 = "";
            if (var7) {
                var10 = var5 ? "Client out of date!" : "Server out of date!";
                var4.field_5916 = false;
                var9 = 5;
            } else if (var4.field_5916 && var4.field_5918 != -2L) {
                if (var4.field_5918 < 0L) {
                    var9 = 5;
                } else if (var4.field_5918 < 150L) {
                    var9 = 0;
                } else if (var4.field_5918 < 300L) {
                    var9 = 1;
                } else if (var4.field_5918 < 600L) {
                    var9 = 2;
                } else if (var4.field_5918 < 1000L) {
                    var9 = 3;
                } else {
                    var9 = 4;
                }

                if (var4.field_5918 < 0L) {
                    var10 = "(no connection)";
                    var4.field_5916 = false;
                } else {
                    var10 = var4.field_5918 + "ms";
                }
            } else {
                var13 = 1;
                var9 = (int)(Minecraft.getTime() / 100L + var1 * 2 & 7L);
                if (var9 > 4) {
                    var9 = 8 - var9;
                }

                var10 = "Polling..";
            }

            this.field_5867.drawTexture(var2 + 205, var3, 0 + var13 * 10, 176 + var9 * 8, 10, 8);
            byte var11 = 4;
            if (this.lastMouseX >= var2 + 205 - var11
                && this.lastMouseY >= var3 - var11
                && this.lastMouseX <= var2 + 205 + 10 + var11
                && this.lastMouseY <= var3 + 8 + var11) {
                class_1498.method_5034(this.field_5867, var10);
            }
        }
    }
}

