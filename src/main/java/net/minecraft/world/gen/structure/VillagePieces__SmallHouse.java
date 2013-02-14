package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class VillagePieces__SmallHouse extends VillagePieces__VillagePiece {
    private int hpos = -1;
    private final boolean terrace;

    public VillagePieces__SmallHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, int var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
        this.terrace = var3.nextBoolean();
    }

    public static VillagePieces__SmallHouse of(
        VillagePieces__Start var0, List<StructurePiece> var1, Random var2, int var3, int var4, int var5, int var6, int var7
    ) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 5, 6, 5, var6);
        return StructurePiece.getIntersectingPiece(var1, var8) != null ? null : new VillagePieces__SmallHouse(var0, var7, var2, var8, var6);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.hpos < 0) {
            this.hpos = this.updateHeight(var1, var3);
            if (this.hpos < 0) {
                return true;
            }

            this.bounds.move(0, this.hpos - this.bounds.maxY + 6 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 0, 0, 0, 4, 0, 4, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 0, 4, 0, 4, 4, 4, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 1, 4, 1, 3, 4, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 0, 1, 0, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 0, 2, 0, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 0, 3, 0, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, 1, 0, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, 2, 0, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, 3, 0, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 0, 1, 4, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 0, 2, 4, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 0, 3, 4, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, 1, 4, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, 2, 4, var3);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, 3, 4, var3);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 4, 1, 1, 4, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 1, 1, 4, 3, 3, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 2, 2, 4, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 4, 2, 2, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 1, 1, 0, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 1, 2, 0, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 1, 3, 0, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 2, 3, 0, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 3, 3, 0, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 3, 2, 0, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 3, 1, 0, var3);
        if (this.getBlock(var1, 2, 0, -1, var3) == 0 && this.getBlock(var1, 2, -1, -1, var3) != 0) {
            this.setBlockWithMetadata(var1, Block.STONE_STAIRS.id, this.postProcessBlockMetadata(Block.STONE_STAIRS.id, 3), 2, 0, -1, var3);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 3, 3, 3, 0, 0, false);
        if (this.terrace) {
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 0, 5, 0, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 1, 5, 0, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 2, 5, 0, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 3, 5, 0, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 4, 5, 0, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 0, 5, 4, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 1, 5, 4, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 2, 5, 4, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 3, 5, 4, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 4, 5, 4, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 4, 5, 1, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 4, 5, 2, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 4, 5, 3, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 0, 5, 1, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 0, 5, 2, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 0, 5, 3, var3);
        }

        if (this.terrace) {
            int var4 = this.postProcessBlockMetadata(Block.LADDER.id, 3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var4, 3, 1, 3, var3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var4, 3, 2, 3, var3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var4, 3, 3, 3, var3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var4, 3, 4, 3, var3);
        }

        this.setBlockWithMetadata(var1, Block.TORCH.id, 0, 2, 3, 1, var3);

        for (int var6 = 0; var6 < 5; var6++) {
            for (int var5 = 0; var5 < 5; var5++) {
                this.fillAirColumnUp(var1, var5, 6, var6, var3);
                this.fillColumnDown(var1, Block.COBBLESTONE.id, 0, var5, -1, var6, var3);
            }
        }

        this.spawnVillagers(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

