package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;

@Environment(EnvType.CLIENT)
public class class_523 {
    public static class_523 field_1809 = new class_523();
    private ChestBlockEntity field_1810 = new ChestBlockEntity();
    private EnderChestBlockEntity field_1811 = new EnderChestBlockEntity();

    public void method_1320(Block var1, int var2, float var3) {
        if (var1.id == Block.ENDERCHEST.id) {
            BlockEntityRenderDispatcher.INSTANCE.renderBlockEntity(this.field_1811, 0.0, 0.0, 0.0, 0.0F);
        } else {
            BlockEntityRenderDispatcher.INSTANCE.renderBlockEntity(this.field_1810, 0.0, 0.0, 0.0, 0.0F);
        }
    }
}

