package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.entity.SkeletonModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.StrayEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class StrayOverlayLayer implements EntityRenderLayer<StrayEntity> {
    private static final Identifier OVERLAY_LOCATION = new Identifier("textures/entity/skeleton/stray_overlay.png");
    private final LivingEntityRenderer<?> renderer;
    private final SkeletonModel model = new SkeletonModel(0.25F, true);

    public StrayOverlayLayer(LivingEntityRenderer<?> livingEntityRenderer) {
        this.renderer = livingEntityRenderer;
    }

    public void render(StrayEntity strayEntity, float f, float g, float h, float i, float j, float k, float l) {
        this.model.copyPropertiesFrom(this.renderer.getModel());
        this.model.prepare(strayEntity, f, g, h);
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        this.renderer.bindTexture(OVERLAY_LOCATION);
        this.model.render(strayEntity, f, g, i, j, k, l);
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

