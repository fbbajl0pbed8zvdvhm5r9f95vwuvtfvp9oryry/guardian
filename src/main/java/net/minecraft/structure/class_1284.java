package net.minecraft.structure;

import java.util.Random;
import net.minecraft.class_2187;
import net.minecraft.class_2202;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class class_1284 extends class_8 {
    private boolean field_4961;

    public class_1284() {
    }

    public class_1284(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 7, 5, 9);
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Witch", this.field_4961);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_4961 = var1.getBoolean("Witch");
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (!this.method_16(var1, var3, 0)) {
            return false;
        }

        this.fillWithOutline(
            var1,
            var3,
            1,
            1,
            1,
            5,
            1,
            7,
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            1,
            4,
            2,
            5,
            4,
            7,
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            2,
            1,
            0,
            4,
            1,
            0,
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            2,
            2,
            2,
            3,
            3,
            2,
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            1,
            2,
            3,
            1,
            3,
            6,
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            5,
            2,
            3,
            5,
            3,
            6,
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            2,
            2,
            7,
            4,
            3,
            7,
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            Blocks.PLANKS.stateFromData(class_2202.SPRUCE.method_8842()),
            false
        );
        this.fillWithOutline(var1, var3, 1, 0, 2, 1, 3, 2, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 5, 0, 2, 5, 3, 2, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 7, 1, 3, 7, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 5, 0, 7, 5, 3, 7, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 2, 3, 2, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 3, 3, 7, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 1, 3, 4, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 5, 3, 4, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 5, 3, 5, var3);
        this.setBlockState(var1, Blocks.FLOWER_POT.getDefaultState().with(FlowerPotBlock.CONTENTS, class_2187.MUSHROOM_RED), 1, 3, 5, var3);
        this.setBlockState(var1, Blocks.CRAFTING_TABLE.getDefaultState(), 3, 2, 6, var3);
        this.setBlockState(var1, Blocks.CAULDRON.getDefaultState(), 4, 2, 6, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 2, 1, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 5, 2, 1, var3);
        int var4 = this.getData(Blocks.WOODEN_STAIRS, 3);
        int var5 = this.getData(Blocks.WOODEN_STAIRS, 1);
        int var6 = this.getData(Blocks.WOODEN_STAIRS, 0);
        int var7 = this.getData(Blocks.WOODEN_STAIRS, 2);
        this.fillWithOutline(var1, var3, 0, 4, 1, 6, 4, 1, Blocks.SPRUCE_STAIRS.stateFromData(var4), Blocks.SPRUCE_STAIRS.stateFromData(var4), false);
        this.fillWithOutline(var1, var3, 0, 4, 2, 0, 4, 7, Blocks.SPRUCE_STAIRS.stateFromData(var6), Blocks.SPRUCE_STAIRS.stateFromData(var6), false);
        this.fillWithOutline(var1, var3, 6, 4, 2, 6, 4, 7, Blocks.SPRUCE_STAIRS.stateFromData(var5), Blocks.SPRUCE_STAIRS.stateFromData(var5), false);
        this.fillWithOutline(var1, var3, 0, 4, 8, 6, 4, 8, Blocks.SPRUCE_STAIRS.stateFromData(var7), Blocks.SPRUCE_STAIRS.stateFromData(var7), false);

        for (byte var8 = 2; var8 <= 7; var8 += 5) {
            for (byte var9 = 1; var9 <= 5; var9 += 4) {
                this.fillAirAndLiquidsDownwards(var1, Blocks.LOG.getDefaultState(), var9, -1, var8, var3);
            }
        }

        if (!this.field_4961) {
            int var12 = this.applyXTransform(2, 5);
            int var13 = this.applyYTransform(2);
            int var10 = this.applyZTransform(2, 5);
            if (var3.contains(new BlockPos(var12, var13, var10))) {
                this.field_4961 = true;
                WitchEntity var11 = new WitchEntity(var1);
                var11.refreshPositionAndAngles(var12 + 0.5, var13, var10 + 0.5, 0.0F, 0.0F);
                var11.initialize(var1.getLocalDifficulty(new BlockPos(var12, var13, var10)), null);
                var1.spawnEntity(var11);
            }
        }

        return true;
    }
}

