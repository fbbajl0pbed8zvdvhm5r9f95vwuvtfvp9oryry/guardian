package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.class_2219;
import net.minecraft.class_2560;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.class_32;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_26 extends class_31 {
    private boolean field_49;

    public class_26() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public class_26(int var1, Random var2, int var3, int var4) {
        super(var1);
        this.field_49 = true;
        this.facing = class_2560.HORIZONTAL.method_10551(var2);
        this.field_6236 = class_32.OPENING;
        switch (this.facing) {
            case NORTH:
            case SOUTH:
                this.boundingBox = new BlockBox(var3, 64, var4, var3 + 5 - 1, 74, var4 + 5 - 1);
                break;
            default:
                this.boundingBox = new BlockBox(var3, 64, var4, var3 + 5 - 1, 74, var4 + 5 - 1);
        }
    }

    public class_26(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.field_49 = false;
        this.facing = var4;
        this.field_6236 = this.method_40(var2);
        this.boundingBox = var3;
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Source", this.field_49);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_49 = var1.getBoolean("Source");
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        if (this.field_49) {
            StrongholdPieces.method_19(class_17.class);
        }

        this.method_39((class_27)var1, var2, var3, 1, 1);
    }

    public static class_26 method_35(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -7, 0, 5, 11, 5, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_26(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.method_64(var1, var3, 0, 0, 0, 4, 10, 4, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_6236, 1, 7, 0);
        this.method_41(var1, var2, var3, class_32.OPENING, 1, 1, 4);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 2, 6, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 1, 5, 1, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.STONE.method_8926()), 1, 6, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 1, 5, 2, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 1, 4, 3, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.STONE.method_8926()), 1, 5, 3, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 2, 4, 3, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 3, 3, 3, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.STONE.method_8926()), 3, 4, 3, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 3, 3, 2, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 3, 2, 1, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.STONE.method_8926()), 3, 3, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 2, 2, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 1, 1, 1, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.STONE.method_8926()), 1, 2, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 1, 1, 2, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.STONE.method_8926()), 1, 1, 3, var3);
        return true;
    }
}

