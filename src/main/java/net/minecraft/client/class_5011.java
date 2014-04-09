package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5076;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_5011 extends class_5027 {
    public class_5011(class_5009 var1) {
        super(
            class_5009.method_22006(var1),
            class_5009.method_22008(var1),
            class_5009.method_21994(var1, 2),
            class_5009.method_22010(var1) + 10,
            class_5009.method_21994(var1, 13) - class_5009.method_21994(var1, 2) - 4,
            13,
            "+"
        );
        this.field_22597 = var1;
    }

    @Override
    protected int method_22097() {
        return class_5009.method_22002(this.field_22597).field_22856.size() + 1;
    }

    @Override
    protected void method_22102(int var1, boolean var2) {
        if (var1 < class_5009.method_22002(this.field_22597).field_22856.size()) {
            class_5009.method_21998(this.field_22597, var1);
        }
    }

    @Override
    protected boolean method_22098(int var1) {
        return var1 == class_5009.method_22013(this.field_22597);
    }

    @Override
    protected int method_22103() {
        return this.method_22097() * 12;
    }

    @Override
    protected void method_22104() {
    }

    @Override
    protected void method_22101(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_5009.method_22002(this.field_22597).field_22856.size()) {
            this.method_22032(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public void method_22100(int var1, int var2, int var3, int var4) {
        byte var5 = 1;
        int var6 = var2 + var5;
        if (var3 >= this.field_22702 - 21 && var3 <= this.field_22702 - 12 && var4 >= var6 && var4 <= var6 + 9) {
            if (class_5009.method_22013(this.field_22597) >= 0
                && class_5009.method_22013(this.field_22597) < class_5009.method_22002(this.field_22597).field_22856.size()) {
                String var7 = ((class_5076)class_5009.method_22002(this.field_22597).field_22856.get(class_5009.method_22013(this.field_22597))).method_22334();
                if (class_5009.method_22016(this.field_22597) != null) {
                    if (class_5009.method_22016(this.field_22597).contains(var7)) {
                        class_5009.method_22019(this.field_22597);
                    } else {
                        class_5009.method_22021(this.field_22597);
                    }
                }
            }
        } else if (var3 >= this.field_22702 - 33
            && var3 <= this.field_22702 - 24
            && var4 >= var6
            && var4 <= var6 + 9
            && class_5009.method_22013(this.field_22597) >= 0
            && class_5009.method_22013(this.field_22597) < class_5009.method_22002(this.field_22597).field_22856.size()) {
            class_5009.method_22022(this.field_22597);
        }
    }

    @Override
    protected void method_22105() {
        class_5009.method_22024(this.field_22597)
            .setScreen(new class_5016(class_5009.method_22023(this.field_22597), this.field_22597, class_5009.method_22002(this.field_22597)));
    }

    private void method_22032(int var1, int var2, int var3, int var4, Tessellator var5) {
        String var6 = ((class_5076)class_5009.method_22002(this.field_22597).field_22856.get(var1)).method_22334();
        this.field_22597.method_21884(class_5009.method_22025(this.field_22597), var6, var2 + 2 + 12, var3 + 1, 16777215);
        if (class_5009.method_22016(this.field_22597) != null && class_5009.method_22016(this.field_22597).contains(var6)) {
            class_5009.method_21995(this.field_22597, this.field_22702 - 20, var3 + 1, this.field_22705, this.field_22706);
        } else {
            class_5009.method_21999(this.field_22597, this.field_22702 - 20, var3 + 1, this.field_22705, this.field_22706);
        }

        class_5009.method_22003(this.field_22597, this.field_22702 - 32, var3 + 2, this.field_22705, this.field_22706);
        Identifier var7 = AbstractClientPlayerEntity.getSkinId(var6);
        AbstractClientPlayerEntity.loadSkin(var7, var6);
        class_5009.method_22026(this.field_22597).getTextureManager().bindTexture(var7);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        DrawableHelper.method_21876(var2 + 2, var3 + 1, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 32.0F);
    }
}

