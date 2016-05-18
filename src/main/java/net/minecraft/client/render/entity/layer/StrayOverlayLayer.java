package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.entity.SkeletonModel;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SkeletonType;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class StrayOverlayLayer implements EntityRenderLayer<SkeletonEntity> {
    private static final Identifier OVERLAY_LOCATION = new Identifier("textures/entity/skeleton/stray_overlay.png");
    private final LivingEntityRenderer<?> renderer;
    private SkeletonModel model;

    public StrayOverlayLayer(LivingEntityRenderer<?> livingEntityRenderer) {
        this.renderer = livingEntityRenderer;
        this.model = new SkeletonModel(0.25F, true);
    }

    public void render(SkeletonEntity skeletonEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (skeletonEntity.getType() == SkeletonType.STRAY) {
            this.model.copyPropertiesFrom(this.renderer.getModel());
            this.model.prepare(skeletonEntity, f, g, h);
            this.renderer.bindTexture(OVERLAY_LOCATION);
            this.model.render(skeletonEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

