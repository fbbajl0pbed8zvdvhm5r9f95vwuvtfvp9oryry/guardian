package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_1500 extends class_1490 {
    public class_1500(class_1498 var1) {
        super(class_1498.method_5039(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.field_5867 = var1;
    }

    @Override
    protected int method_4983() {
        return class_1498.method_5043(this.field_5867).size() + 1;
    }

    @Override
    protected void method_4990(int var1, boolean var2) {
        if (var1 < class_1498.method_5043(this.field_5867).size()) {
            class_1513 var3 = (class_1513)class_1498.method_5043(this.field_5867).get(var1);
            class_1498.method_5639(this.field_5867, var3.field_5904);
            if (!class_1498.method_5050(this.field_5867).getSession().getUsername().equals(var3.field_5908)) {
                class_1498.method_5049(this.field_5867).message = CommonI18n.translate("mco.selectServer.leave");
            } else {
                class_1498.method_5049(this.field_5867).message = CommonI18n.translate("mco.selectServer.configure");
            }

            class_1498.method_5052(this.field_5867).active = var3.field_5907.equals("OPEN") && !var3.field_5911;
            if (var2 && class_1498.method_5052(this.field_5867).active) {
                class_1498.method_5044(this.field_5867, class_1498.method_5635(this.field_5867));
            }
        }
    }

    @Override
    protected boolean method_4984(int var1) {
        return var1 == class_1498.method_5643(this.field_5867, class_1498.method_5635(this.field_5867));
    }

    @Override
    protected boolean method_4993(int var1) {
        return var1 < class_1498.method_5043(this.field_5867).size()
            && ((class_1513)class_1498.method_5043(this.field_5867).get(var1))
                .field_5908
                .toLowerCase()
                .equals(class_1498.method_5054(this.field_5867).getSession().getUsername());
    }

    @Override
    protected int method_4992() {
        return this.method_4983() * 36;
    }

    @Override
    protected void method_4996() {
        this.field_5867.renderBackground();
    }

    @Override
    protected void method_4988(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_1498.method_5043(this.field_5867).size()) {
            this.method_5068(var1, var2, var3, var4, var5);
        }
    }

    private void method_5068(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_1513 var6 = (class_1513)class_1498.method_5043(this.field_5867).get(var1);
        this.field_5867.drawWithShadow(class_1498.method_5056(this.field_5867), var6.method_5117(), var2 + 2, var3 + 1, 16777215);
        short var7 = 207;
        byte var8 = 1;
        if (var6.field_5911) {
            class_1498.method_5045(this.field_5867, var2 + var7, var3 + var8, this.field_5804, this.field_5805);
        } else if (var6.field_5907.equals("CLOSED")) {
            class_1498.method_5041(this.field_5867, var2 + var7, var3 + var8, this.field_5804, this.field_5805);
        } else if (var6.field_5908.equals(class_1498.method_5058(this.field_5867).getSession().getUsername()) && var6.field_5912 < 7) {
            this.method_5067(var1, var2 - 14, var3, var6);
            class_1498.method_5032(this.field_5867, var2 + var7, var3 + var8, this.field_5804, this.field_5805, var6.field_5912);
        } else if (var6.field_5907.equals("OPEN")) {
            class_1498.method_5031(this.field_5867, var2 + var7, var3 + var8, this.field_5804, this.field_5805);
            this.method_5067(var1, var2 - 14, var3, var6);
        }

        this.field_5867.drawWithShadow(class_1498.method_5647(this.field_5867), var6.method_5112(), var2 + 2, var3 + 12, 7105644);
        this.field_5867.drawWithShadow(class_1498.method_5062(this.field_5867), var6.field_5908, var2 + 2, var3 + 12 + 11, 5000268);
    }

    private void method_5067(int var1, int var2, int var3, class_1513 var4) {
        if (var4.field_5910 != null) {
            synchronized (class_1498.method_5053()) {
                if (class_1498.method_5055() < 5 && (!var4.field_5916 || var4.field_5917)) {
                    new class_1501(this, var4).start();
                }
            }

            boolean var5 = var4.field_5913 > 73;
            boolean var6 = var4.field_5913 < 73;
            boolean var7 = var5 || var6;
            if (var4.field_5915 != null) {
                this.field_5867
                    .drawWithShadow(
                        class_1498.method_22494(this.field_5867),
                        var4.field_5915,
                        var2 + 215 - class_1498.method_22495(this.field_5867).getStringWidth(var4.field_5915),
                        var3 + 1,
                        8421504
                    );
            }

            String var8 = null;
            if (var7) {
                String var9 = Formatting.DARK_RED + var4.field_23069;
                int var10 = var2 + 230 - class_1498.method_22496(this.field_5867).getStringWidth(var9);
                int var11 = var10 + class_1498.method_22497(this.field_5867).getStringWidth(var9);
                int var12 = var3 + 12;
                int var13 = var12 + 10;
                this.field_5867.drawWithShadow(class_1498.method_22498(this.field_5867), var9, var10, var3 + 12, 8421504);
                var8 = var5 ? "Client out of date!" : "Server out of date!";
                byte var14 = 1;
                if (this.field_5804 >= var10 - var14
                    && this.field_5805 >= var12 - var14
                    && this.field_5804 <= var11 + var14
                    && this.field_5805 <= var13 + var14) {
                    class_1498.method_22493(this.field_5867, var8);
                }
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            class_1498.method_5066(this.field_5867).getTextureManager().bindTexture(DrawableHelper.GUI_ICONS_TEXTURE);
        }
    }
}

