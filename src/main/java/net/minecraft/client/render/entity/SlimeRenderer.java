package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.SlimeOuterLayer;
import net.minecraft.client.render.model.entity.SlimeModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SlimeRenderer extends MobRenderer<SlimeEntity> {
    private static final Identifier SLIME_LOCATION = new Identifier("textures/entity/slime/slime.png");

    public SlimeRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new SlimeModel(16), 0.25F);
        this.addLayer(new SlimeOuterLayer(this));
    }

    public void render(SlimeEntity slimeEntity, double d, double e, double f, float g, float h) {
        this.shadowSize = 0.25F * slimeEntity.getSize();
        super.render(slimeEntity, d, e, f, g, h);
    }

    protected void applyScale(SlimeEntity slimeEntity, float f) {
        float g = 0.999F;
        GlStateManager.m_77345436(0.999F, 0.999F, 0.999F);
        float h = slimeEntity.getSize();
        float i = (slimeEntity.lastStretch + (slimeEntity.stretch - slimeEntity.lastStretch) * f) / (h * 0.5F + 1.0F);
        float j = 1.0F / (i + 1.0F);
        GlStateManager.m_77345436(j * h, 1.0F / j * h, j * h);
    }

    protected Identifier getTextureLocation(SlimeEntity slimeEntity) {
        return SLIME_LOCATION;
    }
}

