package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.entity.IronGolemModel;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.entity.living.mob.IronGolemEntity;

@Environment(EnvType.CLIENT)
public class IronGolemFlowerInHandLayer extends EntityRenderLayer<IronGolemEntity, IronGolemModel<IronGolemEntity>> {
    public IronGolemFlowerInHandLayer(EntityRenderLayerParent<IronGolemEntity, IronGolemModel<IronGolemEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(IronGolemEntity ironGolemEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (ironGolemEntity.getLookingAtVillagerTicks() != 0) {
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            GlStateManager.rotatef(5.0F + 180.0F * this.getModel().getRightArm().rotationX / (float) Math.PI, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.translatef(-0.9375F, -0.625F, -0.9375F);
            float m = 0.5F;
            GlStateManager.scalef(0.5F, -0.5F, 0.5F);
            int n = ironGolemEntity.getLightLevel();
            int o = n % 65536;
            int p = n / 65536;
            GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, o, p);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            Minecraft.getInstance().getBlockRenderDispatcher().renderAsItem(Blocks.POPPY.defaultState(), 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

