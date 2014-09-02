package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_47 extends class_53 {
    private boolean field_86;
    private int field_87;

    public class_47() {
    }

    public class_47(class_50 var1, int var2, Random var3, BlockBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.boundingBox = var4;
        this.field_86 = var3.nextBoolean();
        this.field_87 = var3.nextInt(3);
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putInt("T", this.field_87);
        var1.putBoolean("C", this.field_86);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_87 = var1.getInt("T");
        this.field_86 = var1.getBoolean("C");
    }

    public static class_47 method_102(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 4, 6, 5, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_47(var0, var7, var2, var8, var6) : null;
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

        this.fillWithOutline(var1, var3, 1, 1, 1, 3, 5, 4, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 3, 0, 4, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 1, 2, 0, 3, Blocks.DIRT.getDefaultState(), Blocks.DIRT.getDefaultState(), false);
        if (this.field_86) {
            this.fillWithOutline(var1, var3, 1, 4, 1, 2, 4, 3, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        } else {
            this.fillWithOutline(var1, var3, 1, 5, 1, 2, 5, 3, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        }

        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 1, 4, 0, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 2, 4, 0, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 1, 4, 4, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 2, 4, 4, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 0, 4, 1, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 0, 4, 2, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 0, 4, 3, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 3, 4, 1, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 3, 4, 2, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 3, 4, 3, var3);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 3, 0, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 3, 1, 0, 3, 3, 0, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 4, 0, 3, 4, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 3, 1, 4, 3, 3, 4, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 3, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 3, 1, 1, 3, 3, 3, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 2, 3, 0, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 4, 2, 3, 4, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 3, 2, 2, var3);
        if (this.field_87 > 0) {
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), this.field_87, 1, 3, var3);
            this.setBlockState(var1, Blocks.WOODEN_PRESSURE_PLATE.getDefaultState(), this.field_87, 2, 3, var3);
        }

        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 1, 1, 0, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 1, 2, 0, var3);
        this.placeDoor(var1, var3, var2, 1, 1, 0, Direction.fromHorizontal(this.getData(Blocks.OAK_DOOR, 1)));
        if (this.getBlockAt(var1, 1, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockAt(var1, 1, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 3)), 1, 0, -1, var3);
        }

        for (int var4 = 0; var4 < 5; var4++) {
            for (int var5 = 0; var5 < 4; var5++) {
                this.clearBlocksUpwards(var1, var5, 6, var4, var3);
                this.fillAirAndLiquidsDownwards(var1, Blocks.COBBLESTONE.getDefaultState(), var5, -1, var4, var3);
            }
        }

        this.method_109(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

