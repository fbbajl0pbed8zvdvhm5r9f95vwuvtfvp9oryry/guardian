package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.CreeperRenderer;
import net.minecraft.client.render.model.entity.CreeperModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class CreeperChargeLayer implements EntityRenderLayer {
    private static final Identifier CREEPER_CHARGE_LOCATION = new Identifier("textures/entity/creeper/creeper_armor.png");
    private final CreeperRenderer parent;
    private final CreeperModel model = new CreeperModel(2.0F);

    public CreeperChargeLayer(CreeperRenderer var1) {
        this.parent = var1;
    }

    public void render(CreeperEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.isCharged()) {
            GlStateManager.depthMask(!var1.isInvisible());
            this.parent.bindTexture(CREEPER_CHARGE_LOCATION);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float var9 = var1.ticks + var4;
            GlStateManager.translatef(var9 * 0.01F, var9 * 0.01F, 0.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.enableBlend();
            float var10 = 0.5F;
            GlStateManager.color4f(var10, var10, var10, 1.0F);
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(1, 1);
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

