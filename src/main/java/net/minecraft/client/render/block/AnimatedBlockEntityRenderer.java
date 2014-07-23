package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.entity.BlockEntityItemRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class AnimatedBlockEntityRenderer {
    public void render(Block var1, float var2) {
        GlStateManager.color4f(var2, var2, var2, 1.0F);
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        BlockEntityItemRenderer.INSTANCE.render(new ItemStack(var1));
    }
}

