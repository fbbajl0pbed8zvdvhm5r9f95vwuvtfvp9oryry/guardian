package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.PolarBearModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.PolarBearEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class PolarBearRenderer extends MobRenderer<PolarBearEntity> {
    private static final Identifier POLAR_BEAR_LOCATION = new Identifier("textures/entity/bear/polarbear.png");

    public PolarBearRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new PolarBearModel(), 0.7F);
    }

    protected Identifier getTextureLocation(PolarBearEntity polarBearEntity) {
        return POLAR_BEAR_LOCATION;
    }

    public void render(PolarBearEntity polarBearEntity, double d, double e, double f, float g, float h) {
        super.render(polarBearEntity, d, e, f, g, h);
    }

    protected void applyScale(PolarBearEntity polarBearEntity, float f) {
        GlStateManager.m_77345436(1.2F, 1.2F, 1.2F);
        super.applyScale(polarBearEntity, f);
    }
}

