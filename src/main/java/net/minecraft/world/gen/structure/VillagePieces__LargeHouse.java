package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class VillagePieces__LargeHouse extends VillagePieces__VillagePiece {
    private int hpos = -1;

    public VillagePieces__LargeHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, int var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
    }

    public static VillagePieces__LargeHouse of(
        VillagePieces__Start var0, List<StructurePiece> var1, Random var2, int var3, int var4, int var5, int var6, int var7
    ) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 9, 7, 12, var6);
        return isValidBounds(var8) && StructurePiece.getIntersectingPiece(var1, var8) == null
            ? new VillagePieces__LargeHouse(var0, var7, var2, var8, var6)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.hpos < 0) {
            this.hpos = this.updateHeight(var1, var3);
            if (this.hpos < 0) {
                return true;
            }

            this.bounds.move(0, this.hpos - this.bounds.maxY + 7 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 7, 4, 4, 0, 0, false);
        this.fillWithOutline(var1, var3, 2, 1, 6, 8, 4, 10, 0, 0, false);
        this.fillWithOutline(var1, var3, 2, 0, 5, 8, 0, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 1, 0, 1, 7, 0, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 0, 3, 5, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 8, 0, 0, 8, 3, 10, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 7, 2, 0, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 1, 0, 5, 2, 1, 5, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 2, 0, 6, 2, 3, 10, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 3, 0, 10, 7, 3, 10, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 7, 3, 0, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 1, 2, 5, 2, 3, 5, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 0, 4, 1, 8, 4, 1, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 0, 4, 4, 3, 4, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 0, 5, 2, 8, 5, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 0, 4, 2, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 0, 4, 3, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 8, 4, 2, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 8, 4, 3, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 8, 4, 4, var3);
        int var4 = this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 3);
        int var5 = this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.setBlockWithMetadata(var1, Block.OAK_STAIRS.id, var4, var7, 4 + var6, var6, var3);
                if ((var6 > -1 || var7 <= 1) && (var6 > 0 || var7 <= 3) && (var6 > 1 || var7 <= 4 || var7 >= 6)) {
                    this.setBlockWithMetadata(var1, Block.OAK_STAIRS.id, var5, var7, 4 + var6, 5 - var6, var3);
                }
            }
        }

        this.fillWithOutline(var1, var3, 3, 4, 5, 3, 4, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 7, 4, 2, 7, 4, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 4, 5, 4, 4, 5, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 6, 5, 4, 6, 5, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 5, 6, 3, 5, 6, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        int var10 = this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 0);

        for (int var11 = 4; var11 >= 1; var11--) {
            this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, var11, 2 + var11, 7 - var11, var3);

            for (int var8 = 8 - var11; var8 <= 10; var8++) {
                this.setBlockWithMetadata(var1, Block.OAK_STAIRS.id, var10, var11, 2 + var11, var8, var3);
            }
        }

        int var12 = this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 1);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 6, 6, 3, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 7, 5, 4, var3);
        this.setBlockWithMetadata(var1, Block.OAK_STAIRS.id, var12, 6, 6, 4, var3);

        for (int var13 = 6; var13 <= 8; var13++) {
            for (int var9 = 5; var9 <= 10; var9++) {
                this.setBlockWithMetadata(var1, Block.OAK_STAIRS.id, var12, var13, 12 - var13, var9, var3);
            }
        }

        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 0, 2, 1, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 0, 2, 4, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 0, 2, 3, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 4, 2, 0, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 5, 2, 0, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 6, 2, 0, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 8, 2, 1, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 8, 2, 2, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 8, 2, 3, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 8, 2, 4, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 8, 2, 5, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 8, 2, 6, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 8, 2, 7, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 8, 2, 8, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 8, 2, 9, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 2, 2, 6, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 2, 2, 7, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 2, 2, 8, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 2, 2, 9, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 4, 4, 10, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 5, 4, 10, var3);
        this.setBlockWithMetadata(var1, Block.LOG.id, 0, 6, 4, 10, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 5, 5, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, 2, 1, 0, var3);
        this.setBlockWithMetadata(var1, 0, 0, 2, 2, 0, var3);
        this.setBlockWithMetadata(var1, Block.TORCH.id, 0, 2, 3, 1, var3);
        this.placeWoodenDoor(var1, var3, var2, 2, 1, 0, this.postProcessBlockMetadata(Block.WOODEN_DOOR.id, 1));
        this.fillWithOutline(var1, var3, 1, 0, -1, 3, 2, -1, 0, 0, false);
        if (this.getBlock(var1, 2, 0, -1, var3) == 0 && this.getBlock(var1, 2, -1, -1, var3) != 0) {
            this.setBlockWithMetadata(var1, Block.STONE_STAIRS.id, this.postProcessBlockMetadata(Block.STONE_STAIRS.id, 3), 2, 0, -1, var3);
        }

        for (int var14 = 0; var14 < 5; var14++) {
            for (int var16 = 0; var16 < 9; var16++) {
                this.fillAirColumnUp(var1, var16, 7, var14, var3);
                this.fillColumnDown(var1, Block.COBBLESTONE.id, 0, var16, -1, var14, var3);
            }
        }

        for (int var15 = 5; var15 < 11; var15++) {
            for (int var17 = 2; var17 < 9; var17++) {
                this.fillAirColumnUp(var1, var17, 7, var15, var3);
                this.fillColumnDown(var1, Block.COBBLESTONE.id, 0, var17, -1, var15, var3);
            }
        }

        this.spawnVillagers(var1, var3, 4, 1, 2, 2);
        return true;
    }
}

