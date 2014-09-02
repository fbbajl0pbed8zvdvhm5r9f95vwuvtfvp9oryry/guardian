package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4813;
import net.minecraft.client.render.entity.feature.HeldItemRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.mob.GiantEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class GiantEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/zombie/zombie.png");
    private float scale;

    public GiantEntityRenderer(EntityRenderDispatcher var1, EntityModel var2, float var3, float var4) {
        super(var1, var2, var3 * var4);
        this.scale = var4;
        this.addFeature(new HeldItemRenderer(this));
        this.addFeature(new class_4813(this, this));
    }

    @Override
    public void translate() {
        GlStateManager.translate(0.0F, 0.1875F, 0.0F);
    }

    protected void scale(GiantEntity var1, float var2) {
        GlStateManager.scale(this.scale, this.scale, this.scale);
    }

    protected Identifier getTexture(GiantEntity var1) {
        return TEXTURE;
    }
}

