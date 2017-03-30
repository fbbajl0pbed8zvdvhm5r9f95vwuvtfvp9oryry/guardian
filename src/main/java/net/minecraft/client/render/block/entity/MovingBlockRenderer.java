package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;

@Environment(EnvType.CLIENT)
public class MovingBlockRenderer extends BlockEntityRenderer<MovingBlockEntity> {
    private final BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
}

