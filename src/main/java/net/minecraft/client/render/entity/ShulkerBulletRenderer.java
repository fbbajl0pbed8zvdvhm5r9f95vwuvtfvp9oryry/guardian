package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.ShulkerBulletModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ShulkerBulletRenderer extends EntityRenderer<ShulkerBulletEntity> {
    private static final Identifier SPARK_LOCATION = new Identifier("textures/entity/shulker/spark.png");
    private final ShulkerBulletModel model = new ShulkerBulletModel();

    public ShulkerBulletRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    private float wrapAndLerpAngle(float f, float g, float h) {
        float i = g - f;

        while (i < -180.0F) {
            i += 360.0F;
        }

        while (i >= 180.0F) {
            i -= 360.0F;
        }

        return f + h * i;
    }

    public void render(ShulkerBulletEntity shulkerBulletEntity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        float i = this.wrapAndLerpAngle(shulkerBulletEntity.lastYaw, shulkerBulletEntity.yaw, h);
        float j = shulkerBulletEntity.lastPitch + (shulkerBulletEntity.pitch - shulkerBulletEntity.lastPitch) * h;
        float k = shulkerBulletEntity.ticks + h;
        GlStateManager.m_36201038((float)d, (float)e + 0.15F, (float)f);
        GlStateManager.m_51248307(MathHelper.sin(k * 0.1F) * 180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(MathHelper.cos(k * 0.1F) * 180.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(MathHelper.sin(k * 0.15F) * 360.0F, 0.0F, 0.0F, 1.0F);
        float l = 0.03125F;
        GlStateManager.enableRescaleNormal();
        GlStateManager.m_77345436(-1.0F, -1.0F, 1.0F);
        this.bindTexture(shulkerBulletEntity);
        this.model.render(shulkerBulletEntity, 0.0F, 0.0F, 0.0F, i, j, 0.03125F);
        GlStateManager.enableBlend();
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 0.5F);
        GlStateManager.m_77345436(1.5F, 1.5F, 1.5F);
        this.model.render(shulkerBulletEntity, 0.0F, 0.0F, 0.0F, i, j, 0.03125F);
        GlStateManager.disableBlend();
        GlStateManager.m_23590488();
        super.render(shulkerBulletEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(ShulkerBulletEntity shulkerBulletEntity) {
        return SPARK_LOCATION;
    }
}

