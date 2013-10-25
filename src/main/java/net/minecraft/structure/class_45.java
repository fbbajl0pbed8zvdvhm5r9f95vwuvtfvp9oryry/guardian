package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_45 extends class_53 {
    public class_45() {
    }

    public class_45(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
    }

    public static class_45 method_100(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 9, 7, 11, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_45(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 7 - 1, 0);
        }

        this.method_62(var1, var3, 1, 1, 1, 7, 4, 4, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 2, 1, 6, 8, 4, 10, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 2, 0, 6, 8, 0, 10, Blocks.DIRT, Blocks.DIRT, false);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 6, 0, 6, var3);
        this.method_62(var1, var3, 2, 1, 6, 2, 1, 10, Blocks.FENCE, Blocks.FENCE, false);
        this.method_62(var1, var3, 8, 1, 6, 8, 1, 10, Blocks.FENCE, Blocks.FENCE, false);
        this.method_62(var1, var3, 3, 1, 10, 7, 1, 10, Blocks.FENCE, Blocks.FENCE, false);
        this.method_62(var1, var3, 1, 0, 1, 7, 0, 4, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 0, 0, 0, 0, 3, 5, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.method_62(var1, var3, 8, 0, 0, 8, 3, 5, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.method_62(var1, var3, 1, 0, 0, 7, 1, 0, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.method_62(var1, var3, 1, 0, 5, 7, 1, 5, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.method_62(var1, var3, 1, 2, 0, 7, 3, 0, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 1, 2, 5, 7, 3, 5, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 0, 4, 1, 8, 4, 1, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 0, 4, 4, 8, 4, 4, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 0, 5, 2, 8, 5, 3, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_56(var1, Blocks.PLANKS, 0, 0, 4, 2, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 0, 4, 3, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 8, 4, 2, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 8, 4, 3, var3);
        int var4 = this.getData(Blocks.WOODEN_STAIRS, 3);
        int var5 = this.getData(Blocks.WOODEN_STAIRS, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.method_56(var1, Blocks.WOODEN_STAIRS, var4, var7, 4 + var6, var6, var3);
                this.method_56(var1, Blocks.WOODEN_STAIRS, var5, var7, 4 + var6, 5 - var6, var3);
            }
        }

        this.method_56(var1, Blocks.LOG, 0, 0, 2, 1, var3);
        this.method_56(var1, Blocks.LOG, 0, 0, 2, 4, var3);
        this.method_56(var1, Blocks.LOG, 0, 8, 2, 1, var3);
        this.method_56(var1, Blocks.LOG, 0, 8, 2, 4, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 0, 2, 2, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 0, 2, 3, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 8, 2, 2, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 8, 2, 3, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 2, 2, 5, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 3, 2, 5, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 5, 2, 0, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 6, 2, 5, var3);
        this.method_56(var1, Blocks.FENCE, 0, 2, 1, 3, var3);
        this.method_56(var1, Blocks.WOODEN_PRESSURE_PLATE, 0, 2, 2, 3, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 1, 1, 4, var3);
        this.method_56(var1, Blocks.WOODEN_STAIRS, this.getData(Blocks.WOODEN_STAIRS, 3), 2, 1, 4, var3);
        this.method_56(var1, Blocks.WOODEN_STAIRS, this.getData(Blocks.WOODEN_STAIRS, 1), 1, 1, 3, var3);
        this.method_62(var1, var3, 5, 0, 1, 7, 0, 3, Blocks.DOUBLE_STONE_SLAB, Blocks.DOUBLE_STONE_SLAB, false);
        this.method_56(var1, Blocks.DOUBLE_STONE_SLAB, 0, 6, 1, 1, var3);
        this.method_56(var1, Blocks.DOUBLE_STONE_SLAB, 0, 6, 1, 2, var3);
        this.method_56(var1, Blocks.AIR, 0, 2, 1, 0, var3);
        this.method_56(var1, Blocks.AIR, 0, 2, 2, 0, var3);
        this.method_56(var1, Blocks.TORCH, 0, 2, 3, 1, var3);
        this.method_67(var1, var3, var2, 2, 1, 0, this.getData(Blocks.WOODEN_DOOR, 1));
        if (this.method_6567(var1, 2, 0, -1, var3).getMaterial() == Material.AIR && this.method_6567(var1, 2, -1, -1, var3).getMaterial() != Material.AIR) {
            this.method_56(var1, Blocks.STONE_STAIRS, this.getData(Blocks.STONE_STAIRS, 3), 2, 0, -1, var3);
        }

        this.method_56(var1, Blocks.AIR, 0, 6, 1, 5, var3);
        this.method_56(var1, Blocks.AIR, 0, 6, 2, 5, var3);
        this.method_56(var1, Blocks.TORCH, 0, 6, 3, 4, var3);
        this.method_67(var1, var3, var2, 6, 1, 5, this.getData(Blocks.WOODEN_DOOR, 1));

        for (int var8 = 0; var8 < 5; var8++) {
            for (int var9 = 0; var9 < 9; var9++) {
                this.clearBlocksUpwards(var1, var9, 7, var8, var3);
                this.method_72(var1, Blocks.COBBLESTONE, 0, var9, -1, var8, var3);
            }
        }

        this.method_109(var1, var3, 4, 1, 2, 2);
        return true;
    }

    @Override
    protected int method_111(int var1) {
        return var1 == 0 ? 4 : 0;
    }
}

