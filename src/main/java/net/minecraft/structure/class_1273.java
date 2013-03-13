package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1273 extends class_1274 {
    private boolean field_4922;

    public class_1273(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.boundingBox = var3;
    }

    public static class_1273 method_4070(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -2, 0, 0, 7, 8, 9, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1273(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_62(var1, var3, 0, 2, 0, 6, 7, 7, 0, 0, false);
        this.method_62(var1, var3, 1, 0, 0, 5, 1, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 1, 2, 1, 5, 2, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 1, 3, 2, 5, 3, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 1, 4, 3, 5, 4, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 1, 2, 0, 1, 4, 2, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 5, 2, 0, 5, 4, 2, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 1, 5, 2, 1, 5, 3, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 5, 5, 2, 5, 5, 3, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 5, 3, 0, 5, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 6, 5, 3, 6, 5, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 1, 5, 8, 5, 5, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, 1, 6, 3, var3);
        this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, 5, 6, 3, var3);
        this.method_62(var1, var3, 0, 6, 3, 0, 6, 8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.method_62(var1, var3, 6, 6, 3, 6, 6, 8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.method_62(var1, var3, 1, 6, 8, 5, 7, 8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.method_62(var1, var3, 2, 8, 8, 4, 8, 8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        if (!this.field_4922) {
            int var4 = this.applyYTransform(5);
            int var5 = this.applyXTransform(3, 5);
            int var6 = this.applyZTransform(3, 5);
            if (var3.intersects(var5, var4, var6)) {
                this.field_4922 = true;
                var1.method_4721(var5, var4, var6, Block.SPAWNER.id, 0, 2);
                MobSpawnerBlockEntity var7 = (MobSpawnerBlockEntity)var1.getBlockEntity(var5, var4, var6);
                if (var7 != null) {
                    var7.getLogic().setEntityId("Blaze");
                }
            }
        }

        for (int var8 = 0; var8 <= 6; var8++) {
            for (int var9 = 0; var9 <= 6; var9++) {
                this.method_72(var1, Block.NETHER_BRICKS.id, 0, var8, -1, var9, var3);
            }
        }

        return true;
    }
}

