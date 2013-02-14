package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class FortressPieces__NetherwartFarm extends FortressPieces__FortressPiece {
    public FortressPieces__NetherwartFarm(int var1, Random var2, StructureBox var3, int var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List<StructurePiece> var2, Random var3) {
        this.generatePieceForward((FortressPieces__Start)var1, var2, var3, 5, 3, true);
        this.generatePieceForward((FortressPieces__Start)var1, var2, var3, 5, 11, true);
    }

    public static FortressPieces__NetherwartFarm of(List<StructurePiece> var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -5, -3, 0, 13, 14, 13, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new FortressPieces__NetherwartFarm(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, 3, 0, 12, 4, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 0, 5, 0, 12, 13, 12, 0, 0, false);
        this.fillWithOutline(var1, var3, 0, 5, 0, 1, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 11, 5, 0, 12, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 2, 5, 11, 4, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 8, 5, 11, 10, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 5, 9, 11, 7, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 2, 5, 0, 4, 12, 1, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 8, 5, 0, 10, 12, 1, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 5, 9, 0, 7, 12, 1, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 2, 11, 2, 10, 12, 10, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);

        for (byte var4 = 1; var4 <= 11; var4 += 2) {
            this.fillWithOutline(var1, var3, var4, 10, 0, var4, 11, 0, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.fillWithOutline(var1, var3, var4, 10, 12, var4, 11, 12, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.fillWithOutline(var1, var3, 0, 10, var4, 0, 11, var4, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.fillWithOutline(var1, var3, 12, 10, var4, 12, 11, var4, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.setBlockWithMetadata(var1, Block.NETHER_BRICKS.id, 0, var4, 13, 0, var3);
            this.setBlockWithMetadata(var1, Block.NETHER_BRICKS.id, 0, var4, 13, 12, var3);
            this.setBlockWithMetadata(var1, Block.NETHER_BRICKS.id, 0, 0, 13, var4, var3);
            this.setBlockWithMetadata(var1, Block.NETHER_BRICKS.id, 0, 12, 13, var4, var3);
            this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, var4 + 1, 13, 0, var3);
            this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, var4 + 1, 13, 12, var3);
            this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, 0, 13, var4 + 1, var3);
            this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, 12, 13, var4 + 1, var3);
        }

        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, 0, 13, 0, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, 0, 13, 12, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, 0, 13, 0, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, 12, 13, 0, var3);

        for (byte var9 = 3; var9 <= 9; var9 += 2) {
            this.fillWithOutline(var1, var3, 1, 7, var9, 1, 8, var9, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.fillWithOutline(var1, var3, 11, 7, var9, 11, 8, var9, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        }

        int var10 = this.postProcessBlockMetadata(Block.NETHER_BRICK_STAIRS.id, 3);

        for (int var5 = 0; var5 <= 6; var5++) {
            int var6 = var5 + 4;

            for (int var7 = 5; var7 <= 7; var7++) {
                this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var10, var7, 5 + var5, var6, var3);
            }

            if (var6 >= 5 && var6 <= 8) {
                this.fillWithOutline(var1, var3, 5, 5, var6, 7, var5 + 4, var6, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
            } else if (var6 >= 9 && var6 <= 10) {
                this.fillWithOutline(var1, var3, 5, 8, var6, 7, var5 + 4, var6, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
            }

            if (var5 >= 1) {
                this.fillWithOutline(var1, var3, 5, 6 + var5, var6, 7, 9 + var5, var6, 0, 0, false);
            }
        }

        for (int var11 = 5; var11 <= 7; var11++) {
            this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var10, var11, 12, 11, var3);
        }

        this.fillWithOutline(var1, var3, 5, 6, 7, 5, 7, 7, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.fillWithOutline(var1, var3, 7, 6, 7, 7, 7, 7, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.fillWithOutline(var1, var3, 5, 13, 12, 7, 13, 12, 0, 0, false);
        this.fillWithOutline(var1, var3, 2, 5, 2, 3, 5, 3, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 2, 5, 9, 3, 5, 10, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 2, 5, 4, 2, 5, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 9, 5, 2, 10, 5, 3, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 9, 5, 9, 10, 5, 10, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 10, 5, 4, 10, 5, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        int var12 = this.postProcessBlockMetadata(Block.NETHER_BRICK_STAIRS.id, 0);
        int var13 = this.postProcessBlockMetadata(Block.NETHER_BRICK_STAIRS.id, 1);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var13, 4, 5, 2, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var13, 4, 5, 3, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var13, 4, 5, 9, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var13, 4, 5, 10, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var12, 8, 5, 2, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var12, 8, 5, 3, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var12, 8, 5, 9, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_STAIRS.id, var12, 8, 5, 10, var3);
        this.fillWithOutline(var1, var3, 3, 4, 4, 4, 4, 8, Block.SOUL_SAND.id, Block.SOUL_SAND.id, false);
        this.fillWithOutline(var1, var3, 8, 4, 4, 9, 4, 8, Block.SOUL_SAND.id, Block.SOUL_SAND.id, false);
        this.fillWithOutline(var1, var3, 3, 5, 4, 4, 5, 8, Block.NETHER_WART.id, Block.NETHER_WART.id, false);
        this.fillWithOutline(var1, var3, 8, 5, 4, 9, 5, 8, Block.NETHER_WART.id, Block.NETHER_WART.id, false);
        this.fillWithOutline(var1, var3, 4, 2, 0, 8, 2, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 0, 2, 4, 12, 2, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 4, 0, 0, 8, 1, 3, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 4, 0, 9, 8, 1, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 0, 0, 4, 3, 1, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 9, 0, 4, 12, 1, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);

        for (int var14 = 4; var14 <= 8; var14++) {
            for (int var8 = 0; var8 <= 2; var8++) {
                this.fillColumnDown(var1, Block.NETHER_BRICKS.id, 0, var14, -1, var8, var3);
                this.fillColumnDown(var1, Block.NETHER_BRICKS.id, 0, var14, -1, 12 - var8, var3);
            }
        }

        for (int var15 = 0; var15 <= 2; var15++) {
            for (int var16 = 4; var16 <= 8; var16++) {
                this.fillColumnDown(var1, Block.NETHER_BRICKS.id, 0, var15, -1, var16, var3);
                this.fillColumnDown(var1, Block.NETHER_BRICKS.id, 0, 12 - var15, -1, var16, var3);
            }
        }

        return true;
    }
}

