package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_46 extends class_53 {
    private boolean field_84;

    public class_46() {
    }

    public class_46(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
        this.field_84 = var3.nextBoolean();
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Terrace", this.field_84);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_84 = var1.getBoolean("Terrace");
    }

    public static class_46 method_101(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 5, 6, 5, var6);
        return StructurePiece.getOverlappingPiece(var1, var8) != null ? null : new class_46(var0, var7, var2, var8, var6);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 6 - 1, 0);
        }

        this.method_62(var1, var3, 0, 0, 0, 4, 0, 4, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.method_62(var1, var3, 0, 4, 0, 4, 4, 4, Blocks.LOG, Blocks.LOG, false);
        this.method_62(var1, var3, 1, 4, 1, 3, 4, 3, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 0, 1, 0, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 0, 2, 0, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 0, 3, 0, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 4, 1, 0, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 4, 2, 0, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 4, 3, 0, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 0, 1, 4, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 0, 2, 4, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 0, 3, 4, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 4, 1, 4, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 4, 2, 4, var3);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 4, 3, 4, var3);
        this.method_62(var1, var3, 0, 1, 1, 0, 3, 3, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 4, 1, 1, 4, 3, 3, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 1, 1, 4, 3, 3, 4, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 0, 2, 2, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 2, 2, 4, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 4, 2, 2, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 1, 1, 0, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 1, 2, 0, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 1, 3, 0, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 2, 3, 0, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 3, 3, 0, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 3, 2, 0, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 3, 1, 0, var3);
        if (this.method_6567(var1, 2, 0, -1, var3).getMaterial() == Material.AIR && this.method_6567(var1, 2, -1, -1, var3).getMaterial() != Material.AIR) {
            this.method_56(var1, Blocks.STONE_STAIRS, this.getData(Blocks.STONE_STAIRS, 3), 2, 0, -1, var3);
        }

        this.method_62(var1, var3, 1, 1, 1, 3, 3, 3, Blocks.AIR, Blocks.AIR, false);
        if (this.field_84) {
            this.method_56(var1, Blocks.FENCE, 0, 0, 5, 0, var3);
            this.method_56(var1, Blocks.FENCE, 0, 1, 5, 0, var3);
            this.method_56(var1, Blocks.FENCE, 0, 2, 5, 0, var3);
            this.method_56(var1, Blocks.FENCE, 0, 3, 5, 0, var3);
            this.method_56(var1, Blocks.FENCE, 0, 4, 5, 0, var3);
            this.method_56(var1, Blocks.FENCE, 0, 0, 5, 4, var3);
            this.method_56(var1, Blocks.FENCE, 0, 1, 5, 4, var3);
            this.method_56(var1, Blocks.FENCE, 0, 2, 5, 4, var3);
            this.method_56(var1, Blocks.FENCE, 0, 3, 5, 4, var3);
            this.method_56(var1, Blocks.FENCE, 0, 4, 5, 4, var3);
            this.method_56(var1, Blocks.FENCE, 0, 4, 5, 1, var3);
            this.method_56(var1, Blocks.FENCE, 0, 4, 5, 2, var3);
            this.method_56(var1, Blocks.FENCE, 0, 4, 5, 3, var3);
            this.method_56(var1, Blocks.FENCE, 0, 0, 5, 1, var3);
            this.method_56(var1, Blocks.FENCE, 0, 0, 5, 2, var3);
            this.method_56(var1, Blocks.FENCE, 0, 0, 5, 3, var3);
        }

        if (this.field_84) {
            int var4 = this.getData(Blocks.LADDER, 3);
            this.method_56(var1, Blocks.LADDER, var4, 3, 1, 3, var3);
            this.method_56(var1, Blocks.LADDER, var4, 3, 2, 3, var3);
            this.method_56(var1, Blocks.LADDER, var4, 3, 3, 3, var3);
            this.method_56(var1, Blocks.LADDER, var4, 3, 4, 3, var3);
        }

        this.method_56(var1, Blocks.TORCH, 0, 2, 3, 1, var3);

        for (int var6 = 0; var6 < 5; var6++) {
            for (int var5 = 0; var5 < 5; var5++) {
                this.clearBlocksUpwards(var1, var5, 6, var6, var3);
                this.method_72(var1, Blocks.COBBLESTONE, 0, var5, -1, var6, var3);
            }
        }

        this.method_109(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

