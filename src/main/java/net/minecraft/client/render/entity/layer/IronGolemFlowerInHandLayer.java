package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock__Type;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.IronGolemRenderer;
import net.minecraft.client.render.model.entity.IronGolemModel;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.entity.living.mob.IronGolemEntity;

@Environment(EnvType.CLIENT)
public class IronGolemFlowerInHandLayer implements EntityRenderLayer {
    private final IronGolemRenderer parent;

    public IronGolemFlowerInHandLayer(IronGolemRenderer var1) {
        this.parent = var1;
    }

    public void render(IronGolemEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.getLookingAtVillagerTicks() != 0) {
            BlockRenderDispatcher var9 = Minecraft.getInstance().getBlockRenderDispatcher();
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            GlStateManager.rotatef(5.0F + 180.0F * ((IronGolemModel)this.parent.getModel()).rightArm.rotationX / (float) Math.PI, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.translatef(-0.9375F, -0.25F, -0.9375F);
            float var10 = 0.5F;
            GlStateManager.scalef(var10, -var10, var10);
            int var11 = var1.getLightLevel(var4);
            int var12 = var11 % 65536;
            int var13 = var11 / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var12 / 1.0F, var13 / 1.0F);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.parent.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            var9.renderAsItem(Blocks.RED_FLOWER, FlowerBlock__Type.POPPY.getId(), 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

