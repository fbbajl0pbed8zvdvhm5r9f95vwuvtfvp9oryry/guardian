package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.class_32;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_29 extends class_31 {
    private boolean field_55;
    private boolean field_56;

    public class_29() {
    }

    public class_29(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.field_6236 = this.method_40(var2);
        this.boundingBox = var3;
        this.field_55 = var2.nextInt(2) == 0;
        this.field_56 = var2.nextInt(2) == 0;
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Left", this.field_55);
        var1.putBoolean("Right", this.field_56);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_55 = var1.getBoolean("Left");
        this.field_56 = var1.getBoolean("Right");
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_39((class_27)var1, var2, var3, 1, 1);
        if (this.field_55) {
            this.method_9265((class_27)var1, var2, var3, 1, 2);
        }

        if (this.field_56) {
            this.method_9266((class_27)var1, var2, var3, 1, 2);
        }
    }

    public static class_29 method_37(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -1, 0, 5, 5, 7, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_29(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.method_64(var1, var3, 0, 0, 0, 4, 4, 6, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_6236, 1, 1, 0);
        this.method_41(var1, var2, var3, class_32.OPENING, 1, 1, 6);
        this.addBlockWithRandomThreshold(var1, var3, var2, 0.1F, 1, 2, 1, Blocks.TORCH.getDefaultState());
        this.addBlockWithRandomThreshold(var1, var3, var2, 0.1F, 3, 2, 1, Blocks.TORCH.getDefaultState());
        this.addBlockWithRandomThreshold(var1, var3, var2, 0.1F, 1, 2, 5, Blocks.TORCH.getDefaultState());
        this.addBlockWithRandomThreshold(var1, var3, var2, 0.1F, 3, 2, 5, Blocks.TORCH.getDefaultState());
        if (this.field_55) {
            this.fillWithOutline(var1, var3, 0, 1, 2, 0, 3, 4, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        }

        if (this.field_56) {
            this.fillWithOutline(var1, var3, 4, 1, 2, 4, 3, 4, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        }

        return true;
    }
}

