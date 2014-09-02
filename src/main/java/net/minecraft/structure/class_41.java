package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class class_41 extends class_53 {
    private Block field_7542;
    private Block field_7543;
    private Block field_7544;
    private Block field_7545;

    public class_41() {
    }

    public class_41(class_50 var1, int var2, Random var3, BlockBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.boundingBox = var4;
        this.field_7542 = this.method_6571(var3);
        this.field_7543 = this.method_6571(var3);
        this.field_7544 = this.method_6571(var3);
        this.field_7545 = this.method_6571(var3);
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putInt("CA", Block.REGISTRY.getRawId(this.field_7542));
        var1.putInt("CB", Block.REGISTRY.getRawId(this.field_7543));
        var1.putInt("CC", Block.REGISTRY.getRawId(this.field_7544));
        var1.putInt("CD", Block.REGISTRY.getRawId(this.field_7545));
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_7542 = Block.getById(var1.getInt("CA"));
        this.field_7543 = Block.getById(var1.getInt("CB"));
        this.field_7544 = Block.getById(var1.getInt("CC"));
        this.field_7545 = Block.getById(var1.getInt("CD"));
    }

    private Block method_6571(Random var1) {
        switch (var1.nextInt(5)) {
            case 0:
                return Blocks.CARROTS;
            case 1:
                return Blocks.POTATOES;
            default:
                return Blocks.WHEAT;
        }
    }

    public static class_41 method_95(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 13, 4, 9, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_41(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 4 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 0, 1, 0, 12, 4, 8, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 1, 2, 0, 7, Blocks.FARMLAND.getDefaultState(), Blocks.FARMLAND.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 0, 1, 5, 0, 7, Blocks.FARMLAND.getDefaultState(), Blocks.FARMLAND.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 7, 0, 1, 8, 0, 7, Blocks.FARMLAND.getDefaultState(), Blocks.FARMLAND.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 10, 0, 1, 11, 0, 7, Blocks.FARMLAND.getDefaultState(), Blocks.FARMLAND.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 0, 0, 8, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 6, 0, 0, 6, 0, 8, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 12, 0, 0, 12, 0, 8, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 11, 0, 0, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 8, 11, 0, 8, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 3, 0, 1, 3, 0, 7, Blocks.WATER.getDefaultState(), Blocks.WATER.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 9, 0, 1, 9, 0, 7, Blocks.WATER.getDefaultState(), Blocks.WATER.getDefaultState(), false);

        for (int var4 = 1; var4 <= 7; var4++) {
            this.setBlockState(var1, this.field_7542.stateFromData(MathHelper.nextInt(var2, 2, 7)), 1, 1, var4, var3);
            this.setBlockState(var1, this.field_7542.stateFromData(MathHelper.nextInt(var2, 2, 7)), 2, 1, var4, var3);
            this.setBlockState(var1, this.field_7543.stateFromData(MathHelper.nextInt(var2, 2, 7)), 4, 1, var4, var3);
            this.setBlockState(var1, this.field_7543.stateFromData(MathHelper.nextInt(var2, 2, 7)), 5, 1, var4, var3);
            this.setBlockState(var1, this.field_7544.stateFromData(MathHelper.nextInt(var2, 2, 7)), 7, 1, var4, var3);
            this.setBlockState(var1, this.field_7544.stateFromData(MathHelper.nextInt(var2, 2, 7)), 8, 1, var4, var3);
            this.setBlockState(var1, this.field_7545.stateFromData(MathHelper.nextInt(var2, 2, 7)), 10, 1, var4, var3);
            this.setBlockState(var1, this.field_7545.stateFromData(MathHelper.nextInt(var2, 2, 7)), 11, 1, var4, var3);
        }

        for (int var6 = 0; var6 < 9; var6++) {
            for (int var5 = 0; var5 < 13; var5++) {
                this.clearBlocksUpwards(var1, var5, 4, var6, var3);
                this.fillAirAndLiquidsDownwards(var1, Blocks.DIRT.getDefaultState(), var5, -1, var6, var3);
            }
        }

        return true;
    }
}

