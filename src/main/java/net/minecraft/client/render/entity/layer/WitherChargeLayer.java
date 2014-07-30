package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.WitherRenderer;
import net.minecraft.client.render.model.entity.WitherModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WitherChargeLayer implements EntityRenderLayer {
    private static final Identifier WITHER_CHARGE_LOCATION = new Identifier("textures/entity/wither/wither_armor.png");
    private final WitherRenderer parent;
    private final WitherModel model = new WitherModel(0.5F);

    public WitherChargeLayer(WitherRenderer var1) {
        this.parent = var1;
    }

    public void render(WitherEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.isAtHalfHealth()) {
            GlStateManager.depthMask(!var1.isInvisible());
            this.parent.bindTexture(WITHER_CHARGE_LOCATION);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float var9 = var1.ticks + var4;
            float var10 = MathHelper.cos(var9 * 0.02F) * 3.0F;
            float var11 = var9 * 0.01F;
            GlStateManager.translatef(var10, var11, 0.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.enableBlend();
            float var12 = 0.5F;
            GlStateManager.color4f(var12, var12, var12, 1.0F);
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(1, 1);
            this.model.prepare(var1, var2, var3, var4);
            this.model.copyPropertiesFrom(this.parent.getModel());
            this.model.render(var1, var2, var3, var5, var6, var7, var8);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            GlStateManager.matrixMode(5888);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

