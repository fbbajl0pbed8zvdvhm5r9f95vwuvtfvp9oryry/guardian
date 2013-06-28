package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.class_32;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_19 extends class_31 {
    private static final WeightedRandomChestContent[] field_38 = new WeightedRandomChestContent[]{
        new WeightedRandomChestContent(Item.BOOK.id, 0, 1, 3, 20),
        new WeightedRandomChestContent(Item.PAPER.id, 0, 2, 7, 20),
        new WeightedRandomChestContent(Item.EMPTY_MAP.id, 0, 1, 1, 1),
        new WeightedRandomChestContent(Item.COMPASS.id, 0, 1, 1, 1)
    };
    protected final class_32 field_23050;
    private final boolean field_39;

    public class_19(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.field_23050 = this.method_40(var2);
        this.boundingBox = var3;
        this.field_39 = var3.getBlockCountY() > 6;
    }

    public static class_19 method_29(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -4, -1, 0, 14, 11, 15, var5);
        if (!method_42(var7) || StructurePiece.getOverlappingPiece(var0, var7) != null) {
            var7 = BlockBox.rotated(var2, var3, var4, -4, -1, 0, 14, 6, 15, var5);
            if (!method_42(var7) || StructurePiece.getOverlappingPiece(var0, var7) != null) {
                return null;
            }
        }

        return new class_19(var6, var1, var7, var5);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        byte var4 = 11;
        if (!this.field_39) {
            var4 = 6;
        }

        this.method_64(var1, var3, 0, 0, 0, 13, var4 - 1, 14, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_23050, 4, 1, 0);
        this.method_66(var1, var3, var2, 0.07F, 2, 1, 1, 11, 4, 13, Block.COBWEB.id, Block.COBWEB.id, false);
        boolean var5 = true;
        byte var6 = 12;

        for (int var7 = 1; var7 <= 13; var7++) {
            if ((var7 - 1) % 4 == 0) {
                this.method_62(var1, var3, 1, 1, var7, 1, 4, var7, Block.PLANKS.id, Block.PLANKS.id, false);
                this.method_62(var1, var3, 12, 1, var7, 12, 4, var7, Block.PLANKS.id, Block.PLANKS.id, false);
                this.method_56(var1, Block.TORCH.id, 0, 2, 3, var7, var3);
                this.method_56(var1, Block.TORCH.id, 0, 11, 3, var7, var3);
                if (this.field_39) {
                    this.method_62(var1, var3, 1, 6, var7, 1, 9, var7, Block.PLANKS.id, Block.PLANKS.id, false);
                    this.method_62(var1, var3, 12, 6, var7, 12, 9, var7, Block.PLANKS.id, Block.PLANKS.id, false);
                }
            } else {
                this.method_62(var1, var3, 1, 1, var7, 1, 4, var7, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
                this.method_62(var1, var3, 12, 1, var7, 12, 4, var7, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
                if (this.field_39) {
                    this.method_62(var1, var3, 1, 6, var7, 1, 9, var7, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
                    this.method_62(var1, var3, 12, 6, var7, 12, 9, var7, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
                }
            }
        }

        for (byte var10 = 3; var10 < 12; var10 += 2) {
            this.method_62(var1, var3, 3, 1, var10, 4, 3, var10, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
            this.method_62(var1, var3, 6, 1, var10, 7, 3, var10, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
            this.method_62(var1, var3, 9, 1, var10, 10, 3, var10, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
        }

        if (this.field_39) {
            this.method_62(var1, var3, 1, 5, 1, 3, 5, 13, Block.PLANKS.id, Block.PLANKS.id, false);
            this.method_62(var1, var3, 10, 5, 1, 12, 5, 13, Block.PLANKS.id, Block.PLANKS.id, false);
            this.method_62(var1, var3, 4, 5, 1, 9, 5, 2, Block.PLANKS.id, Block.PLANKS.id, false);
            this.method_62(var1, var3, 4, 5, 12, 9, 5, 13, Block.PLANKS.id, Block.PLANKS.id, false);
            this.method_56(var1, Block.PLANKS.id, 0, 9, 5, 11, var3);
            this.method_56(var1, Block.PLANKS.id, 0, 8, 5, 11, var3);
            this.method_56(var1, Block.PLANKS.id, 0, 9, 5, 10, var3);
            this.method_62(var1, var3, 3, 6, 2, 3, 6, 12, Block.WOODEN_FENCE.id, Block.WOODEN_FENCE.id, false);
            this.method_62(var1, var3, 10, 6, 2, 10, 6, 10, Block.WOODEN_FENCE.id, Block.WOODEN_FENCE.id, false);
            this.method_62(var1, var3, 4, 6, 2, 9, 6, 2, Block.WOODEN_FENCE.id, Block.WOODEN_FENCE.id, false);
            this.method_62(var1, var3, 4, 6, 12, 8, 6, 12, Block.WOODEN_FENCE.id, Block.WOODEN_FENCE.id, false);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 9, 6, 11, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 8, 6, 11, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 9, 6, 10, var3);
            int var11 = this.method_75(Block.LADDER_BLOCK.id, 3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var11, 10, 1, 13, var3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var11, 10, 2, 13, var3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var11, 10, 3, 13, var3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var11, 10, 4, 13, var3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var11, 10, 5, 13, var3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var11, 10, 6, 13, var3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var11, 10, 7, 13, var3);
            byte var8 = 7;
            byte var9 = 7;
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8 - 1, 9, var9, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8, 9, var9, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8 - 1, 8, var9, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8, 8, var9, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8 - 1, 7, var9, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8, 7, var9, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8 - 2, 7, var9, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8 + 1, 7, var9, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8 - 1, 7, var9 - 1, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8 - 1, 7, var9 + 1, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8, 7, var9 - 1, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, var8, 7, var9 + 1, var3);
            this.method_56(var1, Block.TORCH.id, 0, var8 - 2, 8, var9, var3);
            this.method_56(var1, Block.TORCH.id, 0, var8 + 1, 8, var9, var3);
            this.method_56(var1, Block.TORCH.id, 0, var8 - 1, 8, var9 - 1, var3);
            this.method_56(var1, Block.TORCH.id, 0, var8 - 1, 8, var9 + 1, var3);
            this.method_56(var1, Block.TORCH.id, 0, var8, 8, var9 - 1, var3);
            this.method_56(var1, Block.TORCH.id, 0, var8, 8, var9 + 1, var3);
        }

        this.method_69(
            var1, var3, var2, 3, 3, 5, WeightedRandomChestContent.union(field_38, Item.ENCHANTED_BOOK.method_4606(var2, 1, 5, 2)), 1 + var2.nextInt(4)
        );
        if (this.field_39) {
            this.method_56(var1, 0, 0, 12, 9, 1, var3);
            this.method_69(
                var1, var3, var2, 12, 8, 1, WeightedRandomChestContent.union(field_38, Item.ENCHANTED_BOOK.method_4606(var2, 1, 5, 2)), 1 + var2.nextInt(4)
            );
        }

        return true;
    }
}

