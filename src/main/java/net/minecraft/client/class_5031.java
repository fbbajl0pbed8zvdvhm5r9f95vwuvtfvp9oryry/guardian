package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_5031 extends class_5021 {
    public class_5031(class_5029 var1) {
        super(class_5029.method_22146(var1), var1.field_22535, var1.field_22536, 32, var1.field_22536 - 64, 36);
        this.field_22741 = var1;
    }

    @Override
    protected int method_22056() {
        return class_5029.method_22133(this.field_22741).size() + 1;
    }

    @Override
    protected void method_22063(int var1, boolean var2) {
        if (var1 < class_5029.method_22133(this.field_22741).size()) {
            class_5067 var3 = (class_5067)class_5029.method_22133(this.field_22741).get(var1);
            class_5029.method_22128(this.field_22741, var3.field_22850);
            if (!class_5029.method_22144(this.field_22741).getSession().getUsername().equals(var3.field_22855)) {
                class_5029.method_22152(this.field_22741).field_22510 = I18n.translate("mco.selectServer.leave");
            } else {
                class_5029.method_22152(this.field_22741).field_22510 = I18n.translate("mco.selectServer.configure");
            }

            class_5029.method_22152(this.field_22741).field_22511 = !var3.field_22854.equals(class_5070.ADMIN_LOCK.name());
            class_5029.method_22154(this.field_22741).field_22511 = var3.field_22854.equals(class_5070.OPEN.name()) && !var3.field_22858;
            if (var2 && class_5029.method_22154(this.field_22741).field_22511) {
                class_5029.method_22135(this.field_22741, class_5029.method_22118(this.field_22741));
            }
        }
    }

    @Override
    protected boolean method_22057(int var1) {
        return var1 == class_5029.method_22141(this.field_22741, class_5029.method_22118(this.field_22741));
    }

    @Override
    protected boolean method_22413(int var1) {
        try {
            return var1 >= 0
                && var1 < class_5029.method_22133(this.field_22741).size()
                && ((class_5067)class_5029.method_22133(this.field_22741).get(var1))
                    .field_22855
                    .toLowerCase()
                    .equals(class_5029.method_22150(this.field_22741).getSession().getUsername());
        } catch (Exception var3) {
            return false;
        }
    }

    @Override
    protected int method_22065() {
        return this.method_22056() * 36;
    }

    @Override
    protected void method_22068() {
        this.field_22741.method_21946();
    }

    @Override
    protected void method_22061(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_5029.method_22133(this.field_22741).size()) {
            this.method_22178(var1, var2, var3, var4, var5);
        }
    }

    private void method_22178(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_5067 var6 = (class_5067)class_5029.method_22133(this.field_22741).get(var1);
        if (!var6.field_22959) {
            var6.field_22959 = true;
            class_5029.method_22164().submit(new class_5032(this, var6));
        }

        this.field_22741.method_21884(class_5029.method_22157(this.field_22741), var6.method_22322(), var2 + 2, var3 + 1, 16777215);
        short var7 = 207;
        byte var8 = 1;
        if (var6.field_22858) {
            class_5029.method_22119(this.field_22741, var2 + var7, var3 + var8, this.field_22667, this.field_22668);
        } else if (var6.field_22854.equals(class_5070.CLOSED.name())) {
            class_5029.method_22127(this.field_22741, var2 + var7, var3 + var8, this.field_22667, this.field_22668);
        } else if (var6.field_22855.equals(class_5029.method_22175(this.field_22741).getSession().getUsername()) && var6.field_22862 < 7) {
            this.method_22179(var1, var2 - 14, var3, var6);
            class_5029.method_22120(this.field_22741, var2 + var7, var3 + var8, this.field_22667, this.field_22668, var6.field_22862);
        } else if (var6.field_22854.equals(class_5070.OPEN.name())) {
            class_5029.method_22134(this.field_22741, var2 + var7, var3 + var8, this.field_22667, this.field_22668);
            this.method_22179(var1, var2 - 14, var3, var6);
        } else if (var6.field_22854.equals(class_5070.ADMIN_LOCK.name())) {
            class_5029.method_22140(this.field_22741, var2 + var7, var3 + var8, this.field_22667, this.field_22668);
        }

        this.field_22741
            .method_21884(
                class_5029.method_22159(this.field_22741),
                var6.field_22865,
                var2 + 200 - class_5029.method_22169(this.field_22741).getStringWidth(var6.field_22865),
                var3 + 1,
                8421504
            );
        this.field_22741.method_21884(class_5029.method_22171(this.field_22741), var6.method_22316(), var2 + 2, var3 + 12, 7105644);
        this.field_22741.method_21884(class_5029.method_22173(this.field_22741), var6.field_22855, var2 + 2, var3 + 12 + 11, 5000268);
    }

    private void method_22179(int var1, int var2, int var3, class_5067 var4) {
        if (var4.field_22857 != null) {
            if (var4.field_22864 != null) {
                this.field_22741
                    .method_21884(
                        class_5029.method_22176(this.field_22741),
                        var4.field_22864,
                        var2 + 215 - class_5029.method_22177(this.field_22741).getStringWidth(var4.field_22864),
                        var3 + 1,
                        8421504
                    );
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            class_5029.method_22115(this.field_22741).getTextureManager().bindTexture(DrawableHelper.field_22505);
        }
    }
}

