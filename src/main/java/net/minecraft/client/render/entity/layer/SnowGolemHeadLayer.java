package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.SnowGolemRenderer;
import net.minecraft.client.render.model.block.ModelTransformations__Type;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class SnowGolemHeadLayer implements EntityRenderLayer {
    private final SnowGolemRenderer parent;

    public SnowGolemHeadLayer(SnowGolemRenderer var1) {
        this.parent = var1;
    }

    public void render(SnowGolemEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (!var1.isInvisible()) {
            GlStateManager.pushMatrix();
            this.parent.getModel().head.transform(0.0625F);
            float var9 = 0.625F;
            GlStateManager.translatef(0.0F, -0.34375F, 0.0F);
            GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.scalef(var9, -var9, -var9);
            Minecraft.getInstance().getItemInHandRenderer().render(var1, new ItemStack(Blocks.PUMPKIN, 1), ModelTransformations__Type.HEAD);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

