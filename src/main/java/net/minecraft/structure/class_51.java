package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class class_51 extends class_54 {
    private int field_99;

    public class_51() {
    }

    public class_51(class_50 var1, int var2, Random var3, BlockBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.boundingBox = var4;
        this.field_99 = Math.max(var4.getBlockCountX(), var4.getBlockCountZ());
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putInt("Length", this.field_99);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_99 = var1.getInt("Length");
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        boolean var4 = false;

        for (int var5 = var3.nextInt(5); var5 < this.field_99 - 8; var5 += 2 + var3.nextInt(5)) {
            StructurePiece var6 = this.method_9280((class_50)var1, var2, var3, 0, var5);
            if (var6 != null) {
                var5 += Math.max(var6.boundingBox.getBlockCountX(), var6.boundingBox.getBlockCountZ());
                var4 = true;
            }
        }

        for (int var7 = var3.nextInt(5); var7 < this.field_99 - 8; var7 += 2 + var3.nextInt(5)) {
            StructurePiece var8 = this.method_9282((class_50)var1, var2, var3, 0, var7);
            if (var8 != null) {
                var7 += Math.max(var8.boundingBox.getBlockCountX(), var8.boundingBox.getBlockCountZ());
                var4 = true;
            }
        }

        if (var4 && var3.nextInt(3) > 0 && this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    VillagePieces.method_90(
                        (class_50)var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY,
                        this.boundingBox.minZ,
                        Direction.WEST,
                        this.getChainLength()
                    );
                    break;
                case SOUTH:
                    VillagePieces.method_90(
                        (class_50)var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY,
                        this.boundingBox.maxZ - 2,
                        Direction.WEST,
                        this.getChainLength()
                    );
                    break;
                case WEST:
                    VillagePieces.method_90(
                        (class_50)var1,
                        var2,
                        var3,
                        this.boundingBox.minX,
                        this.boundingBox.minY,
                        this.boundingBox.minZ - 1,
                        Direction.NORTH,
                        this.getChainLength()
                    );
                    break;
                case EAST:
                    VillagePieces.method_90(
                        (class_50)var1,
                        var2,
                        var3,
                        this.boundingBox.maxX - 2,
                        this.boundingBox.minY,
                        this.boundingBox.minZ - 1,
                        Direction.NORTH,
                        this.getChainLength()
                    );
            }
        }

        if (var4 && var3.nextInt(3) > 0 && this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    VillagePieces.method_90(
                        (class_50)var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY,
                        this.boundingBox.minZ,
                        Direction.EAST,
                        this.getChainLength()
                    );
                    break;
                case SOUTH:
                    VillagePieces.method_90(
                        (class_50)var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY,
                        this.boundingBox.maxZ - 2,
                        Direction.EAST,
                        this.getChainLength()
                    );
                    break;
                case WEST:
                    VillagePieces.method_90(
                        (class_50)var1,
                        var2,
                        var3,
                        this.boundingBox.minX,
                        this.boundingBox.minY,
                        this.boundingBox.maxZ + 1,
                        Direction.SOUTH,
                        this.getChainLength()
                    );
                    break;
                case EAST:
                    VillagePieces.method_90(
                        (class_50)var1,
                        var2,
                        var3,
                        this.boundingBox.maxX - 2,
                        this.boundingBox.minY,
                        this.boundingBox.maxZ + 1,
                        Direction.SOUTH,
                        this.getChainLength()
                    );
            }
        }
    }

    public static BlockBox method_106(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6) {
        for (int var7 = 7 * MathHelper.nextInt(var2, 3, 5); var7 >= 7; var7 -= 7) {
            BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 3, 3, var7, var6);
            if (StructurePiece.getOverlappingPiece(var1, var8) == null) {
                return var8;
            }
        }

        return null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        BlockState var4 = this.method_9279(Blocks.GRAVEL.getDefaultState());
        BlockState var5 = this.method_9279(Blocks.COBBLESTONE.getDefaultState());

        for (int var6 = this.boundingBox.minX; var6 <= this.boundingBox.maxX; var6++) {
            for (int var7 = this.boundingBox.minZ; var7 <= this.boundingBox.maxZ; var7++) {
                BlockPos var8 = new BlockPos(var6, 64, var7);
                if (var3.contains(var8)) {
                    var8 = var1.getTopPosition(var8).down();
                    var1.setBlockState(var8, var4, 2);
                    var1.setBlockState(var8.down(), var5, 2);
                }
            }
        }

        return true;
    }
}

