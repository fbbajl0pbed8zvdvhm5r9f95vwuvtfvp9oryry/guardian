package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.entity.EndermanModel;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.entity.living.mob.monster.EndermanEntity;

@Environment(EnvType.CLIENT)
public class EndermanCarriedBlockLayer extends EntityRenderLayer<EndermanEntity, EndermanModel<EndermanEntity>> {
    public EndermanCarriedBlockLayer(EntityRenderLayerParent<EndermanEntity, EndermanModel<EndermanEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(EndermanEntity endermanEntity, float f, float g, float h, float i, float j, float k, float l) {
        BlockState blockState = endermanEntity.getCarriedBlock();
        if (blockState != null) {
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.6875F, -0.75F);
            GlStateManager.rotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.25F, 0.1875F, 0.25F);
            float m = 0.5F;
            GlStateManager.scalef(-0.5F, -0.5F, 0.5F);
            int n = endermanEntity.getLightLevel();
            int o = n % 65536;
            int p = n / 65536;
            GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, o, p);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            Minecraft.getInstance().getBlockRenderDispatcher().renderAsItem(blockState, 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

