package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.entity.BlockEntityItemRenderer;
import net.minecraft.client.render.platform.GlStateManager;

@Environment(EnvType.CLIENT)
public class AnimatedBlockEntityRenderer extends BlockRenderer {
    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        if (this.colored) {
            GlStateManager.color4f(var3, var3, var3, 1.0F);
        }

        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        BlockEntityItemRenderer.INSTANCE.render(var1);
    }
}

