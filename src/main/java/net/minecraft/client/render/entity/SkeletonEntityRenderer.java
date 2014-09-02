package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4826;
import net.minecraft.client.render.entity.feature.HeldItemRenderer;
import net.minecraft.client.render.entity.model.SkeletonEntityModel;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SkeletonEntityRenderer extends BipedEntityRenderer {
    private static final Identifier SKELETON_TEXTURE = new Identifier("textures/entity/skeleton/skeleton.png");
    private static final Identifier WITHER_SKELETON_TEX = new Identifier("textures/entity/skeleton/wither_skeleton.png");

    public SkeletonEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new SkeletonEntityModel(), 0.5F);
        this.addFeature(new HeldItemRenderer(this));
        this.addFeature(new class_4826(this, this));
    }

    protected void scale(SkeletonEntity var1, float var2) {
        if (var1.getType() == 1) {
            GlStateManager.scale(1.2F, 1.2F, 1.2F);
        }
    }

    @Override
    public void translate() {
        GlStateManager.translate(0.09375F, 0.1875F, 0.0F);
    }

    protected Identifier getTexture(SkeletonEntity var1) {
        return var1.getType() == 1 ? WITHER_SKELETON_TEX : SKELETON_TEXTURE;
    }
}

