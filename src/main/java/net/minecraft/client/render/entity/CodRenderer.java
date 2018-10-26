package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.water.CodEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_34112184;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CodRenderer extends MobRenderer<CodEntity> {
    private static final Identifier TEXTURE = new Identifier("textures/entity/fish/cod.png");

    public CodRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_34112184(), 0.2F);
    }

    @Nullable
    protected Identifier getTextureLocation(CodEntity codEntity) {
        return TEXTURE;
    }

    protected void applyRotation(CodEntity codEntity, float f, float g, float h) {
        super.applyRotation(codEntity, f, g, h);
        float i = 4.3F * MathHelper.sin(0.6F * f);
        GlStateManager.m_51248307(i, 0.0F, 1.0F, 0.0F);
        if (!codEntity.isInWater()) {
            GlStateManager.m_36201038(0.1F, 0.1F, -0.1F);
            GlStateManager.m_51248307(90.0F, 0.0F, 0.0F, 1.0F);
        }
    }
}

