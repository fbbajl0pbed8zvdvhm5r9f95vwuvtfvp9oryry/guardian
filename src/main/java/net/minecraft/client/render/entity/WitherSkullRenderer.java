package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.entity.SkullModel;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WitherSkullRenderer extends EntityRenderer<WitherSkullEntity> {
    private static final Identifier WITHER_INVULNERABLE_LOCATION = new Identifier("textures/entity/wither/wither_invulnerable.png");
    private static final Identifier WITHER_LOCATION = new Identifier("textures/entity/wither/wither.png");
    private final SkullModel model = new SkullModel();

    public WitherSkullRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    private float getYaw(float f, float g, float h) {
        float i = g - f;

        while (i < -180.0F) {
            i += 360.0F;
        }

        while (i >= 180.0F) {
            i -= 360.0F;
        }

        return f + h * i;
    }

    public void render(WitherSkullEntity witherSkullEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        float i = this.getYaw(witherSkullEntity.lastYaw, witherSkullEntity.yaw, h);
        float j = MathHelper.m_0266501(h, witherSkullEntity.lastPitch, witherSkullEntity.pitch);
        GlStateManager.translatef((float)d, (float)e, (float)f);
        float k = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        this.bindTexture(witherSkullEntity);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(witherSkullEntity));
        }

        this.model.render(witherSkullEntity, 0.0F, 0.0F, 0.0F, i, j, 0.0625F);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.popMatrix();
        super.render(witherSkullEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(WitherSkullEntity witherSkullEntity) {
        return witherSkullEntity.isCharged() ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION;
    }
}

