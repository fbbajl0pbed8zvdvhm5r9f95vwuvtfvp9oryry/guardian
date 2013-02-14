package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.world.World;

public class FortressPieces__BlazeSpawner extends FortressPieces__FortressPiece {
    private boolean shouldGenerateMobSpawner;

    public FortressPieces__BlazeSpawner(int var1, Random var2, StructureBox var3, int var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    public static FortressPieces__BlazeSpawner of(List<StructurePiece> var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -2, 0, 0, 7, 8, 9, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null ? new FortressPieces__BlazeSpawner(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, 2, 0, 6, 7, 7, 0, 0, false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 5, 1, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 1, 2, 1, 5, 2, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 1, 3, 2, 5, 3, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 1, 4, 3, 5, 4, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 1, 4, 2, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 5, 2, 0, 5, 4, 2, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 1, 5, 2, 1, 5, 3, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 5, 5, 2, 5, 5, 3, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 0, 5, 3, 0, 5, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 6, 5, 3, 6, 5, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.fillWithOutline(var1, var3, 1, 5, 8, 5, 5, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, 1, 6, 3, var3);
        this.setBlockWithMetadata(var1, Block.NETHER_BRICK_FENCE.id, 0, 5, 6, 3, var3);
        this.fillWithOutline(var1, var3, 0, 6, 3, 0, 6, 8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.fillWithOutline(var1, var3, 6, 6, 3, 6, 6, 8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.fillWithOutline(var1, var3, 1, 6, 8, 5, 7, 8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.fillWithOutline(var1, var3, 2, 8, 8, 4, 8, 8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        if (!this.shouldGenerateMobSpawner) {
            int var4 = this.transformY(5);
            int var5 = this.transformX(3, 5);
            int var6 = this.transformZ(3, 5);
            if (var3.contains(var5, var4, var6)) {
                this.shouldGenerateMobSpawner = true;
                var1.setBlockWithMetadata(var5, var4, var6, Block.MOB_SPAWNER.id, 0, 2);
                MobSpawnerBlockEntity var7 = (MobSpawnerBlockEntity)var1.getBlockEntity(var5, var4, var6);
                if (var7 != null) {
                    var7.getSpawner().setType("Blaze");
                }
            }
        }

        for (int var8 = 0; var8 <= 6; var8++) {
            for (int var9 = 0; var9 <= 6; var9++) {
                this.fillColumnDown(var1, Block.NETHER_BRICKS.id, 0, var8, -1, var9, var3);
            }
        }

        return true;
    }
}

