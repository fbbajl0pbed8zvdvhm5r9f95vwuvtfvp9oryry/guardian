package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.SalmonModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.water.SalmonEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SalmonRenderer extends MobRenderer<SalmonEntity> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/fish/salmon.png");

    public SalmonRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new SalmonModel(), 0.2F);
    }

    @Nullable
    protected Identifier getTextureLocation(SalmonEntity salmonEntity) {
        return TEXTURE_LOCATION;
    }

    protected void applyRotation(SalmonEntity salmonEntity, float f, float g, float h) {
        super.applyRotation(salmonEntity, f, g, h);
        float i = 1.0F;
        float j = 1.0F;
        if (!salmonEntity.isInWater()) {
            i = 1.3F;
            j = 1.7F;
        }

        float k = i * 4.3F * MathHelper.sin(j * 0.6F * f);
        GlStateManager.m_51248307(k, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_36201038(0.0F, 0.0F, -0.4F);
        if (!salmonEntity.isInWater()) {
            GlStateManager.m_36201038(0.2F, 0.1F, 0.0F);
            GlStateManager.m_51248307(90.0F, 0.0F, 0.0F, 1.0F);
        }
    }
}

