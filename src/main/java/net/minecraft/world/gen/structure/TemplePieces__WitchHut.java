package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.world.World;

public class TemplePieces__WitchHut extends TemplePieces__ScatteredStructurePiece {
    private boolean hasWitch;

    public TemplePieces__WitchHut(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 7, 5, 9);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (!this.updateHPos(var1, var3, 0)) {
            return false;
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 5, 1, 7, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.fillWithOutline(var1, var3, 1, 4, 2, 5, 4, 7, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.fillWithOutline(var1, var3, 2, 1, 0, 4, 1, 0, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.fillWithOutline(var1, var3, 2, 2, 2, 3, 3, 2, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.fillWithOutline(var1, var3, 1, 2, 3, 1, 3, 6, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.fillWithOutline(var1, var3, 5, 2, 3, 5, 3, 6, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.fillWithOutline(var1, var3, 2, 2, 7, 4, 3, 7, Block.PLANKS.id, 1, Block.PLANKS.id, 1, false);
        this.fillWithOutline(var1, var3, 1, 0, 2, 1, 3, 2, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 5, 0, 2, 5, 3, 2, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 1, 0, 7, 1, 3, 7, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 5, 0, 7, 5, 3, 7, Block.LOG.id, Block.LOG.id, false);
        this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 2, 3, 2, var3);
        this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 3, 3, 7, var3);
        this.setBlockWithMetadata(var1, 0, 0, 1, 3, 4, var3);
        this.setBlockWithMetadata(var1, 0, 0, 5, 3, 4, var3);
        this.setBlockWithMetadata(var1, 0, 0, 5, 3, 5, var3);
        this.setBlockWithMetadata(var1, Block.FLOWER_POT.id, 7, 1, 3, 5, var3);
        this.setBlockWithMetadata(var1, Block.CRAFTING_TABLE.id, 0, 3, 2, 6, var3);
        this.setBlockWithMetadata(var1, Block.CAULDRON.id, 0, 4, 2, 6, var3);
        this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 1, 2, 1, var3);
        this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 5, 2, 1, var3);
        int var4 = this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 3);
        int var5 = this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 1);
        int var6 = this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 0);
        int var7 = this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 2);
        this.fillWithOutline(var1, var3, 0, 4, 1, 6, 4, 1, Block.SPRUCE_STAIRS.id, var4, Block.SPRUCE_STAIRS.id, var4, false);
        this.fillWithOutline(var1, var3, 0, 4, 2, 0, 4, 7, Block.SPRUCE_STAIRS.id, var6, Block.SPRUCE_STAIRS.id, var6, false);
        this.fillWithOutline(var1, var3, 6, 4, 2, 6, 4, 7, Block.SPRUCE_STAIRS.id, var5, Block.SPRUCE_STAIRS.id, var5, false);
        this.fillWithOutline(var1, var3, 0, 4, 8, 6, 4, 8, Block.SPRUCE_STAIRS.id, var7, Block.SPRUCE_STAIRS.id, var7, false);

        for (byte var8 = 2; var8 <= 7; var8 += 5) {
            for (byte var9 = 1; var9 <= 5; var9 += 4) {
                this.fillColumnDown(var1, Block.LOG.id, 0, var9, -1, var8, var3);
            }
        }

        if (!this.hasWitch) {
            int var12 = this.transformX(2, 5);
            int var13 = this.transformY(2);
            int var10 = this.transformZ(2, 5);
            if (var3.contains(var12, var13, var10)) {
                this.hasWitch = true;
                WitchEntity var11 = new WitchEntity(var1);
                var11.setPositionAndAngles(var12 + 0.5, var13, var10 + 0.5, 0.0F, 0.0F);
                var11.initialize(null);
                var1.addEntity(var11);
            }
        }

        return true;
    }
}

