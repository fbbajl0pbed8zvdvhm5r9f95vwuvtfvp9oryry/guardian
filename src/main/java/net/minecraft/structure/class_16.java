package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_16 extends class_31 {
    private int field_30;

    public class_16() {
    }

    public class_16(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.boundingBox = var3;
        this.field_30 = var4 != Direction.NORTH && var4 != Direction.SOUTH ? var3.getBlockCountX() : var3.getBlockCountZ();
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putInt("Steps", this.field_30);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_30 = var1.getInt("Steps");
    }

    public static BlockBox method_26(List var0, Random var1, int var2, int var3, int var4, Direction var5) {
        byte var6 = 3;
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -1, 0, 5, 5, 4, var5);
        StructurePiece var8 = StructurePiece.getOverlappingPiece(var0, var7);
        if (var8 == null) {
            return null;
        }

        if (var8.getBoundingBox().minY == var7.minY) {
            for (int var9 = 3; var9 >= 1; var9--) {
                var7 = BlockBox.rotated(var2, var3, var4, -1, -1, 0, 5, 5, var9 - 1, var5);
                if (!var8.getBoundingBox().intersects(var7)) {
                    return BlockBox.rotated(var2, var3, var4, -1, -1, 0, 5, 5, var9, var5);
                }
            }
        }

        return null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        for (int var4 = 0; var4 < this.field_30; var4++) {
            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 0, 0, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 1, 0, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 2, 0, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 3, 0, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 4, 0, var4, var3);

            for (int var5 = 1; var5 <= 3; var5++) {
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 0, var5, var4, var3);
                this.setBlockState(var1, Blocks.AIR.getDefaultState(), 1, var5, var4, var3);
                this.setBlockState(var1, Blocks.AIR.getDefaultState(), 2, var5, var4, var3);
                this.setBlockState(var1, Blocks.AIR.getDefaultState(), 3, var5, var4, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 4, var5, var4, var3);
            }

            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 0, 4, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 1, 4, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 2, 4, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 3, 4, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 4, 4, var4, var3);
        }

        return true;
    }
}

