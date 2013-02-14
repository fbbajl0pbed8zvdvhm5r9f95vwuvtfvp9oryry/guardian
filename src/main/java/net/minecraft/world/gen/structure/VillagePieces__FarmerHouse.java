package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class VillagePieces__FarmerHouse extends VillagePieces__VillagePiece {
    private int hpos = -1;
    private final boolean lowCeiling;
    private final int tablePosition;

    public VillagePieces__FarmerHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, int var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
        this.lowCeiling = var3.nextBoolean();
        this.tablePosition = var3.nextInt(3);
    }

    public static VillagePieces__FarmerHouse of(
        VillagePieces__Start var0, List<StructurePiece> var1, Random var2, int var3, int var4, int var5, int var6, int var7
    ) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 4, 6, 5, var6);
        return isValidBounds(var8) && StructurePiece.getIntersectingPiece(var1, var8) == null
            ? new VillagePieces__FarmerHouse(var0, var7, var2, var8, var6)
            : null;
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

        this.fillWithOutline(var1, var3, 1, 1, 1, 3, 5, 4, 0, 0, false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 3, 0, 4, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 1, 0, 1, 2, 0, 3, Block.DIRT.id, Block.DIRT.id, false);
        if (this.lowCeiling) {
            this.fillWithOutline(var1, var3, 1, 4, 1, 2, 4, 3, Block.LOG.id, Block.LOG.id, false);
        } else {
            this.fillWithOutline(var1, var3, 1, 5, 1, 2, 5, 3, Block.LOG.id, Block.LOG.id, false);
        }

        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 1, 4, 0, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 2, 4, 0, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 1, 4, 4, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 2, 4, 4, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 0, 4, 1, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 0, 4, 2, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 0, 4, 3, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 3, 4, 1, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 3, 4, 2, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 3, 4, 3, var3);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 3, 0, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 3, 1, 0, 3, 3, 0, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 0, 1, 4, 0, 3, 4, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 3, 1, 4, 3, 3, 4, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 3, 1, 1, 3, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 2, 3, 0, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 1, 1, 4, 2, 3, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 3, 2, 2, var3);
        if (this.tablePosition > 0) {
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, this.tablePosition, 1, 3, var3);
            this.setBlockWithMetadata(var1, Block.WOODEN_PRESSURE_PLATE.id, 0, this.tablePosition, 2, 3, var3);
        }

        this.setBlockWithMetadata(var1, 0, 0, 1, 1, 0, var3);
        this.setBlockWithMetadata(var1, 0, 0, 1, 2, 0, var3);
        this.placeWoodenDoor(var1, var3, var2, 1, 1, 0, this.postProcessBlockMetadata(Block.WOODEN_DOOR.id, 1));
        if (this.getBlock(var1, 1, 0, -1, var3) == 0 && this.getBlock(var1, 1, -1, -1, var3) != 0) {
            this.setBlockWithMetadata(var1, Block.STONE_STAIRS.id, this.postProcessBlockMetadata(Block.STONE_STAIRS.id, 3), 1, 0, -1, var3);
        }

        for (int var4 = 0; var4 < 5; var4++) {
            for (int var5 = 0; var5 < 4; var5++) {
                this.fillAirColumnUp(var1, var5, 6, var4, var3);
                this.fillColumnDown(var1, Block.COBBLESTONE.id, 0, var5, -1, var4, var3);
            }
        }

        this.spawnVillagers(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

