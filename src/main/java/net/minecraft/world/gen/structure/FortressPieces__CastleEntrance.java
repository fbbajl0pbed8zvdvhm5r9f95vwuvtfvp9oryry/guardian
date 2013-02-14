package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class FortressPieces__CastleEntrance extends FortressPieces__FortressPiece {
    public FortressPieces__CastleEntrance(int var1, Random var2, StructureBox var3, int var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List<StructurePiece> var2, Random var3) {
        this.generatePieceForward((FortressPieces__Start)var1, var2, var3, 5, 3, true);
    }

    public static FortressPieces__CastleEntrance of(List<StructurePiece> var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -5, -3, 0, 13, 14, 13, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new FortressPieces__CastleEntrance(var6, var1, var7, var5)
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
        this.fillWithOutline(var1, var3, 5, 8, 0, 7, 8, 0, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);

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

        for (byte var7 = 3; var7 <= 9; var7 += 2) {
            this.fillWithOutline(var1, var3, 1, 7, var7, 1, 8, var7, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.fillWithOutline(var1, var3, 11, 7, var7, 11, 8, var7, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        }

        this.fillWithOutline(var1, var3, 4, 2, 0, 8, 2, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 0, 2, 4, 12, 2, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 4, 0, 0, 8, 1, 3, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 4, 0, 9, 8, 1, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 0, 0, 4, 3, 1, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 9, 0, 4, 12, 1, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);

        for (int var8 = 4; var8 <= 8; var8++) {
            for (int var5 = 0; var5 <= 2; var5++) {
                this.fillColumnDown(var1, Block.NETHER_BRICKS.id, 0, var8, -1, var5, var3);
                this.fillColumnDown(var1, Block.NETHER_BRICKS.id, 0, var8, -1, 12 - var5, var3);
            }
        }

        for (int var9 = 0; var9 <= 2; var9++) {
            for (int var11 = 4; var11 <= 8; var11++) {
                this.fillColumnDown(var1, Block.NETHER_BRICKS.id, 0, var9, -1, var11, var3);
                this.fillColumnDown(var1, Block.NETHER_BRICKS.id, 0, 12 - var9, -1, var11, var3);
            }
        }

        this.fillWithOutline(var1, var3, 5, 5, 5, 7, 5, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 6, 1, 6, 6, 4, 6, 0, 0, false);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICKS.id, 0, 6, 0, 6, var3);
        this.setBlockWithMetadata(var1, Block.FLOWING_LAVA.id, 0, 6, 5, 6, var3);
        int var10 = this.transformX(6, 6);
        int var12 = this.transformY(5);
        int var6 = this.transformZ(6, 6);
        if (var3.contains(var10, var12, var6)) {
            var1.doTicksImmediately = true;
            Block.BY_ID[Block.FLOWING_LAVA.id].tick(var1, var10, var12, var6, var2);
            var1.doTicksImmediately = false;
        }

        return true;
    }
}

