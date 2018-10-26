package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.entity.BlockEntityItemRenderer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class AnimatedBlockEntityRenderer {
    public void render(Block block, float f) {
        GlStateManager.m_64365553(f, f, f, 1.0F);
        GlStateManager.m_51248307(90.0F, 0.0F, 1.0F, 0.0F);
        BlockEntityItemRenderer.INSTANCE.render(new ItemStack(block));
    }
}

