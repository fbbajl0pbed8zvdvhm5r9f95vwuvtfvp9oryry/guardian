package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.MagmaCubeModel;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MagmaCubeRenderer extends MobRenderer<MagmaCubeEntity, MagmaCubeModel<MagmaCubeEntity>> {
    private static final Identifier MAGMA_CUBE_LOCATION = new Identifier("textures/entity/slime/magmacube.png");

    public MagmaCubeRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new MagmaCubeModel<>(), 0.25F);
    }

    protected Identifier getTextureLocation(MagmaCubeEntity magmaCubeEntity) {
        return MAGMA_CUBE_LOCATION;
    }

    protected void applyScale(MagmaCubeEntity magmaCubeEntity, float f) {
        int i = magmaCubeEntity.getSize();
        float g = MathHelper.m_0266501(f, magmaCubeEntity.lastStretch, magmaCubeEntity.stretch) / (i * 0.5F + 1.0F);
        float h = 1.0F / (g + 1.0F);
        GlStateManager.scalef(h * i, 1.0F / h * i, h * i);
    }
}

