package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;

@Environment(EnvType.CLIENT)
public class BlockEntityItemRenderer {
    public static BlockEntityItemRenderer INSTANCE = new BlockEntityItemRenderer();
    private ChestBlockEntity chest = new ChestBlockEntity(0);
    private ChestBlockEntity trappedChest = new ChestBlockEntity(1);
    private EnderChestBlockEntity enderChest = new EnderChestBlockEntity();

    public void render(Block var1, int var2, float var3) {
        if (var1 == Blocks.ENDER_CHEST) {
            BlockEntityRenderDispatcher.INSTANCE.render(this.enderChest, 0.0, 0.0, 0.0, 0.0F);
        } else if (var1 == Blocks.TRAPPED_CHEST) {
            BlockEntityRenderDispatcher.INSTANCE.render(this.trappedChest, 0.0, 0.0, 0.0, 0.0F);
        } else {
            BlockEntityRenderDispatcher.INSTANCE.render(this.chest, 0.0, 0.0, 0.0, 0.0F);
        }
    }
}

