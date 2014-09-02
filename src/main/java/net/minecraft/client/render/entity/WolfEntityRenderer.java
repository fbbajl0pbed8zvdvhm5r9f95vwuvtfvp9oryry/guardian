package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.WolfCollarFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class WolfEntityRenderer extends MobEntityRenderer {
    private static final Identifier WOLF_TEX = new Identifier("textures/entity/wolf/wolf.png");
    private static final Identifier WOLF_TAME = new Identifier("textures/entity/wolf/wolf_tame.png");
    private static final Identifier WOLF_ANGRY = new Identifier("textures/entity/wolf/wolf_angry.png");

    public WolfEntityRenderer(EntityRenderDispatcher var1, EntityModel var2, float var3) {
        super(var1, var2, var3);
        this.addFeature(new WolfCollarFeatureRenderer(this));
    }

    protected float method_5783(WolfEntity var1, float var2) {
        return var1.method_2882();
    }

    public void render(WolfEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (var1.method_2881()) {
            float var10 = var1.getBrightnessAtEyes(var9) * var1.method_2879(var9);
            GlStateManager.color(var10, var10, var10);
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(WolfEntity var1) {
        if (var1.isTamed()) {
            return WOLF_TAME;
        } else {
            return var1.isAngry() ? WOLF_ANGRY : WOLF_TEX;
        }
    }
}

