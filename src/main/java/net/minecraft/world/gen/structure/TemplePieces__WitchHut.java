package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.PlanksBlock__Variant;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TemplePieces__WitchHut extends TemplePieces__ScatteredStructurePiece {
    private boolean hasWitch;

    public TemplePieces__WitchHut() {
    }

    public TemplePieces__WitchHut(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 7, 5, 9);
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Witch", this.hasWitch);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.hasWitch = var1.getBoolean("Witch");
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (!this.updateHPos(var1, var3, 0)) {
            return false;
        }

        this.fillWithOutline(
            var1, var3, 1, 1, 1, 5, 1, 7, Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), false
        );
        this.fillWithOutline(
            var1, var3, 1, 4, 2, 5, 4, 7, Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), false
        );
        this.fillWithOutline(
            var1, var3, 2, 1, 0, 4, 1, 0, Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), false
        );
        this.fillWithOutline(
            var1, var3, 2, 2, 2, 3, 3, 2, Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), false
        );
        this.fillWithOutline(
            var1, var3, 1, 2, 3, 1, 3, 6, Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), false
        );
        this.fillWithOutline(
            var1, var3, 5, 2, 3, 5, 3, 6, Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), false
        );
        this.fillWithOutline(
            var1, var3, 2, 2, 7, 4, 3, 7, Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), Blocks.PLANKS, PlanksBlock__Variant.SPRUCE.getId(), false
        );
        this.fillWithOutline(var1, var3, 1, 0, 2, 1, 3, 2, Blocks.LOG, Blocks.LOG, false);
        this.fillWithOutline(var1, var3, 5, 0, 2, 5, 3, 2, Blocks.LOG, Blocks.LOG, false);
        this.fillWithOutline(var1, var3, 1, 0, 7, 1, 3, 7, Blocks.LOG, Blocks.LOG, false);
        this.fillWithOutline(var1, var3, 5, 0, 7, 5, 3, 7, Blocks.LOG, Blocks.LOG, false);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 2, 3, 2, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 3, 3, 7, var3);
        this.setBlockWithMetadata(var1, Blocks.AIR, 0, 1, 3, 4, var3);
        this.setBlockWithMetadata(var1, Blocks.AIR, 0, 5, 3, 4, var3);
        this.setBlockWithMetadata(var1, Blocks.AIR, 0, 5, 3, 5, var3);
        this.setBlockWithMetadata(var1, Blocks.FLOWER_POT, 7, 1, 3, 5, var3);
        this.setBlockWithMetadata(var1, Blocks.CRAFTING_TABLE, 0, 3, 2, 6, var3);
        this.setBlockWithMetadata(var1, Blocks.CAULDRON, 0, 4, 2, 6, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 1, 2, 1, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 5, 2, 1, var3);
        int var4 = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3);
        int var5 = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 1);
        int var6 = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 0);
        int var7 = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 2);
        this.fillWithOutline(var1, var3, 0, 4, 1, 6, 4, 1, Blocks.SPRUCE_STAIRS, var4, Blocks.SPRUCE_STAIRS, var4, false);
        this.fillWithOutline(var1, var3, 0, 4, 2, 0, 4, 7, Blocks.SPRUCE_STAIRS, var6, Blocks.SPRUCE_STAIRS, var6, false);
        this.fillWithOutline(var1, var3, 6, 4, 2, 6, 4, 7, Blocks.SPRUCE_STAIRS, var5, Blocks.SPRUCE_STAIRS, var5, false);
        this.fillWithOutline(var1, var3, 0, 4, 8, 6, 4, 8, Blocks.SPRUCE_STAIRS, var7, Blocks.SPRUCE_STAIRS, var7, false);

        for (byte var8 = 2; var8 <= 7; var8 += 5) {
            for (byte var9 = 1; var9 <= 5; var9 += 4) {
                this.fillColumnDown(var1, Blocks.LOG, 0, var9, -1, var8, var3);
            }
        }

        if (!this.hasWitch) {
            int var12 = this.transformX(2, 5);
            int var13 = this.transformY(2);
            int var10 = this.transformZ(2, 5);
            if (var3.contains(new BlockPos(var12, var13, var10))) {
                this.hasWitch = true;
                WitchEntity var11 = new WitchEntity(var1);
                var11.setPositionAndAngles(var12 + 0.5, var13, var10 + 0.5, 0.0F, 0.0F);
                var11.initialize(var1.getLocalDifficulty(new BlockPos(var12, var13, var10)), null);
                var1.addEntity(var11);
            }
        }

        return true;
    }
}

