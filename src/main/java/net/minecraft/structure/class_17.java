package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_17 extends class_31 {
    private boolean field_32;
    private boolean field_33;
    private boolean field_34;
    private boolean field_35;

    public class_17() {
    }

    public class_17(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.field_6236 = this.method_40(var2);
        this.boundingBox = var3;
        this.field_32 = var2.nextBoolean();
        this.field_33 = var2.nextBoolean();
        this.field_34 = var2.nextBoolean();
        this.field_35 = var2.nextInt(3) > 0;
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("leftLow", this.field_32);
        var1.putBoolean("leftHigh", this.field_33);
        var1.putBoolean("rightLow", this.field_34);
        var1.putBoolean("rightHigh", this.field_35);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_32 = var1.getBoolean("leftLow");
        this.field_33 = var1.getBoolean("leftHigh");
        this.field_34 = var1.getBoolean("rightLow");
        this.field_35 = var1.getBoolean("rightHigh");
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        int var4 = 3;
        int var5 = 5;
        if (this.facing == Direction.WEST || this.facing == Direction.NORTH) {
            var4 = 8 - var4;
            var5 = 8 - var5;
        }

        this.method_39((class_27)var1, var2, var3, 5, 1);
        if (this.field_32) {
            this.method_9265((class_27)var1, var2, var3, var4, 1);
        }

        if (this.field_33) {
            this.method_9265((class_27)var1, var2, var3, var5, 7);
        }

        if (this.field_34) {
            this.method_9266((class_27)var1, var2, var3, var4, 1);
        }

        if (this.field_35) {
            this.method_9266((class_27)var1, var2, var3, var5, 7);
        }
    }

    public static class_17 method_27(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -4, -3, 0, 10, 9, 11, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_17(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.method_64(var1, var3, 0, 0, 0, 9, 8, 10, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_6236, 4, 3, 0);
        if (this.field_32) {
            this.fillWithOutline(var1, var3, 0, 3, 1, 0, 5, 3, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        }

        if (this.field_34) {
            this.fillWithOutline(var1, var3, 9, 3, 1, 9, 5, 3, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        }

        if (this.field_33) {
            this.fillWithOutline(var1, var3, 0, 5, 7, 0, 7, 9, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        }

        if (this.field_35) {
            this.fillWithOutline(var1, var3, 9, 5, 7, 9, 7, 9, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        }

        this.fillWithOutline(var1, var3, 5, 1, 10, 7, 3, 10, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.method_64(var1, var3, 1, 2, 1, 8, 2, 6, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 4, 1, 5, 4, 4, 9, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 8, 1, 5, 8, 4, 9, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 1, 4, 7, 3, 4, 9, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 1, 3, 5, 3, 3, 6, false, var2, StrongholdPieces.method_21());
        this.fillWithOutline(var1, var3, 1, 3, 4, 3, 3, 4, Blocks.STONE_SLAB.getDefaultState(), Blocks.STONE_SLAB.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 4, 6, 3, 4, 6, Blocks.STONE_SLAB.getDefaultState(), Blocks.STONE_SLAB.getDefaultState(), false);
        this.method_64(var1, var3, 5, 1, 7, 7, 1, 8, false, var2, StrongholdPieces.method_21());
        this.fillWithOutline(var1, var3, 5, 1, 9, 7, 1, 9, Blocks.STONE_SLAB.getDefaultState(), Blocks.STONE_SLAB.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 5, 2, 7, 7, 2, 7, Blocks.STONE_SLAB.getDefaultState(), Blocks.STONE_SLAB.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 5, 7, 4, 5, 9, Blocks.STONE_SLAB.getDefaultState(), Blocks.STONE_SLAB.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 8, 5, 7, 8, 5, 9, Blocks.STONE_SLAB.getDefaultState(), Blocks.STONE_SLAB.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 5, 5, 7, 7, 5, 9, Blocks.DOUBLE_STONE_SLAB.getDefaultState(), Blocks.DOUBLE_STONE_SLAB.getDefaultState(), false);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState(), 6, 5, 6, var3);
        return true;
    }
}

