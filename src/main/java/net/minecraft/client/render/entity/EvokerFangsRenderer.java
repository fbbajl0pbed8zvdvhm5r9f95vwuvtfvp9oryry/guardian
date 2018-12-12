package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.EvokerFangsModel;
import net.minecraft.entity.living.mob.monster.illager.EvokerFangsEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EvokerFangsRenderer extends EntityRenderer<EvokerFangsEntity> {
    private static final Identifier FANGS_LOCATION = new Identifier("textures/entity/illager/evoker_fangs.png");
    private final EvokerFangsModel<EvokerFangsEntity> model = new EvokerFangsModel<>();

    public EvokerFangsRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(EvokerFangsEntity evokerFangsEntity, double d, double e, double f, float g, float h) {
        float i = evokerFangsEntity.getAnimationProgress(h);
        if (i != 0.0F) {
            float j = 2.0F;
            if (i > 0.9F) {
                j = (float)(j * ((1.0 - i) / 0.1F));
            }

            GlStateManager.pushMatrix();
            GlStateManager.disableCull();
            GlStateManager.enableAlphaTest();
            this.bindTexture(evokerFangsEntity);
            GlStateManager.translatef((float)d, (float)e, (float)f);
            GlStateManager.rotatef(90.0F - evokerFangsEntity.yaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.scalef(-j, -j, j);
            float k = 0.03125F;
            GlStateManager.translatef(0.0F, -0.626F, 0.0F);
            this.model.render(evokerFangsEntity, i, 0.0F, 0.0F, evokerFangsEntity.yaw, evokerFangsEntity.pitch, 0.03125F);
            GlStateManager.popMatrix();
            GlStateManager.enableCull();
            super.render(evokerFangsEntity, d, e, f, g, h);
        }
    }

    protected Identifier getTextureLocation(EvokerFangsEntity evokerFangsEntity) {
        return FANGS_LOCATION;
    }
}

