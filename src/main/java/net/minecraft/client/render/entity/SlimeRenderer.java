package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.SlimeOuterLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SlimeRenderer extends MobRenderer<SlimeEntity> {
    private static final Identifier SLIME_LOCATION = new Identifier("textures/entity/slime/slime.png");

    public SlimeRenderer(EntityRenderDispatcher entityRenderDispatcher, Model model, float f) {
        super(entityRenderDispatcher, model, f);
        this.addLayer(new SlimeOuterLayer(this));
    }

    public void render(SlimeEntity slimeEntity, double d, double e, double f, float g, float h) {
        this.shadowSize = 0.25F * slimeEntity.getSize();
        super.render(slimeEntity, d, e, f, g, h);
    }

    protected void applyScale(SlimeEntity slimeEntity, float f) {
        float g = slimeEntity.getSize();
        float h = (slimeEntity.lastStretch + (slimeEntity.stretch - slimeEntity.lastStretch) * f) / (g * 0.5F + 1.0F);
        float i = 1.0F / (h + 1.0F);
        GlStateManager.scalef(i * g, 1.0F / i * g, i * g);
    }

    protected Identifier getTextureLocation(SlimeEntity slimeEntity) {
        return SLIME_LOCATION;
    }
}

