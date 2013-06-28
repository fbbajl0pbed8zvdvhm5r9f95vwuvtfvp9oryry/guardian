package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.class_32;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_24 extends class_31 {
    private static final WeightedRandomChestContent[] field_48 = new WeightedRandomChestContent[]{
        new WeightedRandomChestContent(Item.IRON_INGOT.id, 0, 1, 5, 10),
        new WeightedRandomChestContent(Item.GOLD_INGOT.id, 0, 1, 3, 5),
        new WeightedRandomChestContent(Item.REDSTONE.id, 0, 4, 9, 5),
        new WeightedRandomChestContent(Item.COAL.id, 0, 3, 8, 10),
        new WeightedRandomChestContent(Item.BREAD.id, 0, 1, 3, 15),
        new WeightedRandomChestContent(Item.APPLE.id, 0, 1, 3, 15),
        new WeightedRandomChestContent(Item.IRON_PICKAXE.id, 0, 1, 1, 1)
    };
    protected final class_32 field_23052;
    protected final int field_47;

    public class_24(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.field_23052 = this.method_40(var2);
        this.boundingBox = var3;
        this.field_47 = var2.nextInt(5);
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_39((class_27)var1, var2, var3, 4, 1);
        this.method_43((class_27)var1, var2, var3, 1, 4);
        this.method_44((class_27)var1, var2, var3, 1, 4);
    }

    public static class_24 method_34(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -4, -1, 0, 11, 7, 11, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_24(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.method_64(var1, var3, 0, 0, 0, 10, 6, 10, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_23052, 4, 1, 0);
        this.method_62(var1, var3, 4, 1, 10, 6, 3, 10, 0, 0, false);
        this.method_62(var1, var3, 0, 1, 4, 0, 3, 6, 0, 0, false);
        this.method_62(var1, var3, 10, 1, 4, 10, 3, 6, 0, 0, false);
        switch (this.field_47) {
            case 0:
                this.method_56(var1, Block.STONE_BRICK.id, 0, 5, 1, 5, var3);
                this.method_56(var1, Block.STONE_BRICK.id, 0, 5, 2, 5, var3);
                this.method_56(var1, Block.STONE_BRICK.id, 0, 5, 3, 5, var3);
                this.method_56(var1, Block.TORCH.id, 0, 4, 3, 5, var3);
                this.method_56(var1, Block.TORCH.id, 0, 6, 3, 5, var3);
                this.method_56(var1, Block.TORCH.id, 0, 5, 3, 4, var3);
                this.method_56(var1, Block.TORCH.id, 0, 5, 3, 6, var3);
                this.method_56(var1, Block.STONE_SLAB.id, 0, 4, 1, 4, var3);
                this.method_56(var1, Block.STONE_SLAB.id, 0, 4, 1, 5, var3);
                this.method_56(var1, Block.STONE_SLAB.id, 0, 4, 1, 6, var3);
                this.method_56(var1, Block.STONE_SLAB.id, 0, 6, 1, 4, var3);
                this.method_56(var1, Block.STONE_SLAB.id, 0, 6, 1, 5, var3);
                this.method_56(var1, Block.STONE_SLAB.id, 0, 6, 1, 6, var3);
                this.method_56(var1, Block.STONE_SLAB.id, 0, 5, 1, 4, var3);
                this.method_56(var1, Block.STONE_SLAB.id, 0, 5, 1, 6, var3);
                break;
            case 1:
                for (int var8 = 0; var8 < 5; var8++) {
                    this.method_56(var1, Block.STONE_BRICK.id, 0, 3, 1, 3 + var8, var3);
                    this.method_56(var1, Block.STONE_BRICK.id, 0, 7, 1, 3 + var8, var3);
                    this.method_56(var1, Block.STONE_BRICK.id, 0, 3 + var8, 1, 3, var3);
                    this.method_56(var1, Block.STONE_BRICK.id, 0, 3 + var8, 1, 7, var3);
                }

                this.method_56(var1, Block.STONE_BRICK.id, 0, 5, 1, 5, var3);
                this.method_56(var1, Block.STONE_BRICK.id, 0, 5, 2, 5, var3);
                this.method_56(var1, Block.STONE_BRICK.id, 0, 5, 3, 5, var3);
                this.method_56(var1, Block.FLOWING_WATER.id, 0, 5, 4, 5, var3);
                break;
            case 2:
                for (int var4 = 1; var4 <= 9; var4++) {
                    this.method_56(var1, Block.STONE_BRICKS.id, 0, 1, 3, var4, var3);
                    this.method_56(var1, Block.STONE_BRICKS.id, 0, 9, 3, var4, var3);
                }

                for (int var5 = 1; var5 <= 9; var5++) {
                    this.method_56(var1, Block.STONE_BRICKS.id, 0, var5, 3, 1, var3);
                    this.method_56(var1, Block.STONE_BRICKS.id, 0, var5, 3, 9, var3);
                }

                this.method_56(var1, Block.STONE_BRICKS.id, 0, 5, 1, 4, var3);
                this.method_56(var1, Block.STONE_BRICKS.id, 0, 5, 1, 6, var3);
                this.method_56(var1, Block.STONE_BRICKS.id, 0, 5, 3, 4, var3);
                this.method_56(var1, Block.STONE_BRICKS.id, 0, 5, 3, 6, var3);
                this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, 1, 5, var3);
                this.method_56(var1, Block.STONE_BRICKS.id, 0, 6, 1, 5, var3);
                this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, 3, 5, var3);
                this.method_56(var1, Block.STONE_BRICKS.id, 0, 6, 3, 5, var3);

                for (int var6 = 1; var6 <= 3; var6++) {
                    this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, var6, 4, var3);
                    this.method_56(var1, Block.STONE_BRICKS.id, 0, 6, var6, 4, var3);
                    this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, var6, 6, var3);
                    this.method_56(var1, Block.STONE_BRICKS.id, 0, 6, var6, 6, var3);
                }

                this.method_56(var1, Block.TORCH.id, 0, 5, 3, 5, var3);

                for (int var7 = 2; var7 <= 8; var7++) {
                    this.method_56(var1, Block.PLANKS.id, 0, 2, 3, var7, var3);
                    this.method_56(var1, Block.PLANKS.id, 0, 3, 3, var7, var3);
                    if (var7 <= 3 || var7 >= 7) {
                        this.method_56(var1, Block.PLANKS.id, 0, 4, 3, var7, var3);
                        this.method_56(var1, Block.PLANKS.id, 0, 5, 3, var7, var3);
                        this.method_56(var1, Block.PLANKS.id, 0, 6, 3, var7, var3);
                    }

                    this.method_56(var1, Block.PLANKS.id, 0, 7, 3, var7, var3);
                    this.method_56(var1, Block.PLANKS.id, 0, 8, 3, var7, var3);
                }

                this.method_56(var1, Block.LADDER_BLOCK.id, this.method_75(Block.LADDER_BLOCK.id, 4), 9, 1, 3, var3);
                this.method_56(var1, Block.LADDER_BLOCK.id, this.method_75(Block.LADDER_BLOCK.id, 4), 9, 2, 3, var3);
                this.method_56(var1, Block.LADDER_BLOCK.id, this.method_75(Block.LADDER_BLOCK.id, 4), 9, 3, 3, var3);
                this.method_69(
                    var1, var3, var2, 3, 4, 8, WeightedRandomChestContent.union(field_48, Item.ENCHANTED_BOOK.getLootTable(var2)), 1 + var2.nextInt(4)
                );
        }

        return true;
    }
}

