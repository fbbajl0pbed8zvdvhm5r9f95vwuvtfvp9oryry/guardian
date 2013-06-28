package net.minecraft.structure;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1284 extends class_8 {
    private boolean field_4961;

    public class_1284(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 7, 5, 9);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (!this.method_16(var1, var3, 0)) {
            return false;
        }

        this.method_61(var1, var3, 1, 1, 1, 5, 1, 7, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.method_61(var1, var3, 1, 4, 2, 5, 4, 7, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.method_61(var1, var3, 2, 1, 0, 4, 1, 0, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.method_61(var1, var3, 2, 2, 2, 3, 3, 2, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.method_61(var1, var3, 1, 2, 3, 1, 3, 6, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.method_61(var1, var3, 5, 2, 3, 5, 3, 6, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.method_61(var1, var3, 2, 2, 7, 4, 3, 7, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.method_62(var1, var3, 1, 0, 2, 1, 3, 2, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 5, 0, 2, 5, 3, 2, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 1, 0, 7, 1, 3, 7, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 5, 0, 7, 5, 3, 7, Block.LOG.id, Block.LOG.id, false);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 2, 3, 2, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 3, 3, 7, var3);
        this.method_56(var1, 0, 0, 1, 3, 4, var3);
        this.method_56(var1, 0, 0, 5, 3, 4, var3);
        this.method_56(var1, 0, 0, 5, 3, 5, var3);
        this.method_56(var1, Block.FLOWER_POT.id, 7, 1, 3, 5, var3);
        this.method_56(var1, Block.CRAFTING_TABLE.id, 0, 3, 2, 6, var3);
        this.method_56(var1, Block.CAULDRON.id, 0, 4, 2, 6, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 2, 1, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 5, 2, 1, var3);
        int var4 = this.method_75(Block.WOODEN_STAIRS.id, 3);
        int var5 = this.method_75(Block.WOODEN_STAIRS.id, 1);
        int var6 = this.method_75(Block.WOODEN_STAIRS.id, 0);
        int var7 = this.method_75(Block.WOODEN_STAIRS.id, 2);
        this.method_61(var1, var3, 0, 4, 1, 6, 4, 1, Block.SPRUCE_STAIRS.id, var4, Block.SPRUCE_STAIRS.id, var4, false);
        this.method_61(var1, var3, 0, 4, 2, 0, 4, 7, Block.SPRUCE_STAIRS.id, var6, Block.SPRUCE_STAIRS.id, var6, false);
        this.method_61(var1, var3, 6, 4, 2, 6, 4, 7, Block.SPRUCE_STAIRS.id, var5, Block.SPRUCE_STAIRS.id, var5, false);
        this.method_61(var1, var3, 0, 4, 8, 6, 4, 8, Block.SPRUCE_STAIRS.id, var7, Block.SPRUCE_STAIRS.id, var7, false);

        for (byte var8 = 2; var8 <= 7; var8 += 5) {
            for (byte var9 = 1; var9 <= 5; var9 += 4) {
                this.method_72(var1, Block.LOG.id, 0, var9, -1, var8, var3);
            }
        }

        if (!this.field_4961) {
            int var12 = this.applyXTransform(2, 5);
            int var13 = this.applyYTransform(2);
            int var10 = this.applyZTransform(2, 5);
            if (var3.intersects(var12, var13, var10)) {
                this.field_4961 = true;
                WitchEntity var11 = new WitchEntity(var1);
                var11.refreshPositionAndAngles(var12 + 0.5, var13, var10 + 0.5, 0.0F, 0.0F);
                var11.method_6156(null);
                var1.spawnEntity(var11);
            }
        }

        return true;
    }
}

