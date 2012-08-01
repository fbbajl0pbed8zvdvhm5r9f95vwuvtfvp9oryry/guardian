package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;

@Environment(EnvType.CLIENT)
public class BlockEntityItemRenderer {
    public static BlockEntityItemRenderer INSTANCE = new BlockEntityItemRenderer();
    private ChestBlockEntity chest = new ChestBlockEntity();
    private EnderChestBlockEntity enderChest = new EnderChestBlockEntity();

    public void render(Block var1, int var2, float var3) {
        if (var1.id == Block.ENDER_CHEST.id) {
            BlockEntityRenderDispatcher.INSTANCE.render(this.enderChest, 0.0, 0.0, 0.0, 0.0F);
        } else {
            BlockEntityRenderDispatcher.INSTANCE.render(this.chest, 0.0, 0.0, 0.0, 0.0F);
        }
    }
}

