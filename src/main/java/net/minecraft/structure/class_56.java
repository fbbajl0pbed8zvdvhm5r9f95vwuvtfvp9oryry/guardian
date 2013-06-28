package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_56 extends class_53 {
    private final boolean field_23066;
    private int field_23067 = -1;

    public class_56(class_50 var1, int var2, Random var3, int var4, int var5) {
        super(var1, var2);
        this.field_23066 = true;
        this.field_65 = var3.nextInt(4);
        switch (this.field_65) {
            case 0:
            case 2:
                this.boundingBox = new BlockBox(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
                break;
            default:
                this.boundingBox = new BlockBox(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
        }
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        VillagePieces.method_90(
            (class_50)var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.maxY - 4, this.boundingBox.minZ + 1, 1, this.getChainLength()
        );
        VillagePieces.method_90(
            (class_50)var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.maxY - 4, this.boundingBox.minZ + 1, 3, this.getChainLength()
        );
        VillagePieces.method_90(
            (class_50)var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.maxY - 4, this.boundingBox.minZ - 1, 2, this.getChainLength()
        );
        VillagePieces.method_90(
            (class_50)var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.maxY - 4, this.boundingBox.maxZ + 1, 0, this.getChainLength()
        );
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_23067 < 0) {
            this.field_23067 = this.method_113(var1, var3);
            if (this.field_23067 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_23067 - this.boundingBox.maxY + 3, 0);
        }

        this.method_62(var1, var3, 1, 0, 1, 4, 12, 4, Block.STONE_BRICKS.id, Block.FLOWING_WATER.id, false);
        this.method_56(var1, 0, 0, 2, 12, 2, var3);
        this.method_56(var1, 0, 0, 3, 12, 2, var3);
        this.method_56(var1, 0, 0, 2, 12, 3, var3);
        this.method_56(var1, 0, 0, 3, 12, 3, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 13, 1, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 14, 1, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 13, 1, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 14, 1, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 13, 4, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 14, 4, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 13, 4, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 14, 4, var3);
        this.method_62(var1, var3, 1, 15, 1, 4, 15, 4, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);

        for (int var4 = 0; var4 <= 5; var4++) {
            for (int var5 = 0; var5 <= 5; var5++) {
                if (var5 == 0 || var5 == 5 || var4 == 0 || var4 == 5) {
                    this.method_56(var1, Block.GRAVEL_BLOCK.id, 0, var5, 11, var4, var3);
                    this.clearBlocksUpwards(var1, var5, 12, var4, var3);
                }
            }
        }

        return true;
    }
}

