package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_49 extends class_53 {
    private static final WeightedRandomChestContent[] field_89 = new WeightedRandomChestContent[]{
        new WeightedRandomChestContent(Item.DIAMOND.id, 0, 1, 3, 3),
        new WeightedRandomChestContent(Item.IRON_INGOT.id, 0, 1, 5, 10),
        new WeightedRandomChestContent(Item.GOLD_INGOT.id, 0, 1, 3, 5),
        new WeightedRandomChestContent(Item.BREAD.id, 0, 1, 3, 15),
        new WeightedRandomChestContent(Item.APPLE.id, 0, 1, 3, 15),
        new WeightedRandomChestContent(Item.IRON_PICKAXE.id, 0, 1, 1, 5),
        new WeightedRandomChestContent(Item.IRON_SWORD.id, 0, 1, 1, 5),
        new WeightedRandomChestContent(Item.IRON_CHESTPLATE.id, 0, 1, 1, 5),
        new WeightedRandomChestContent(Item.IRON_HELMET.id, 0, 1, 1, 5),
        new WeightedRandomChestContent(Item.IRON_LEGGINGS.id, 0, 1, 1, 5),
        new WeightedRandomChestContent(Item.IRON_BOOTS.id, 0, 1, 1, 5),
        new WeightedRandomChestContent(Block.OBSIDIAN.id, 0, 3, 7, 5),
        new WeightedRandomChestContent(Block.SAPLING.id, 0, 3, 7, 5),
        new WeightedRandomChestContent(Item.SADDLE.id, 0, 1, 1, 3),
        new WeightedRandomChestContent(Item.IRON_HORSE_ARMOR.id, 0, 1, 1, 1),
        new WeightedRandomChestContent(Item.GOLD_HORSE_ARMOR.id, 0, 1, 1, 1),
        new WeightedRandomChestContent(Item.DIAMOND_HORSE_ARMOR.id, 0, 1, 1, 1)
    };
    private int field_23064 = -1;
    private boolean field_91;

    public class_49(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
    }

    public static class_49 method_104(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 10, 6, 7, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_49(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_23064 < 0) {
            this.field_23064 = this.method_113(var1, var3);
            if (this.field_23064 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_23064 - this.boundingBox.maxY + 6 - 1, 0);
        }

        this.method_62(var1, var3, 0, 1, 0, 9, 4, 6, 0, 0, false);
        this.method_62(var1, var3, 0, 0, 0, 9, 0, 6, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 4, 0, 9, 4, 6, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 5, 0, 9, 5, 6, Block.STONE_SLAB.id, Block.STONE_SLAB.id, false);
        this.method_62(var1, var3, 1, 5, 1, 8, 5, 5, 0, 0, false);
        this.method_62(var1, var3, 1, 1, 0, 2, 3, 0, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 1, 0, 0, 4, 0, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 3, 1, 0, 3, 4, 0, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 0, 1, 6, 0, 4, 6, Block.LOG.id, Block.LOG.id, false);
        this.method_56(var1, Block.PLANKS.id, 0, 3, 3, 1, var3);
        this.method_62(var1, var3, 3, 1, 2, 3, 3, 2, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 4, 1, 3, 5, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 1, 1, 0, 3, 5, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 1, 6, 5, 3, 6, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 5, 1, 0, 5, 3, 0, Block.WOODEN_FENCE.id, Block.WOODEN_FENCE.id, false);
        this.method_62(var1, var3, 9, 1, 0, 9, 3, 0, Block.WOODEN_FENCE.id, Block.WOODEN_FENCE.id, false);
        this.method_62(var1, var3, 6, 1, 4, 9, 4, 6, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_56(var1, Block.FLOWING_LAVA.id, 0, 7, 1, 5, var3);
        this.method_56(var1, Block.FLOWING_LAVA.id, 0, 8, 1, 5, var3);
        this.method_56(var1, Block.IRON_BARS.id, 0, 9, 2, 5, var3);
        this.method_56(var1, Block.IRON_BARS.id, 0, 9, 2, 4, var3);
        this.method_62(var1, var3, 7, 2, 4, 8, 2, 5, 0, 0, false);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 6, 1, 3, var3);
        this.method_56(var1, Block.FURNACE.id, 0, 6, 2, 3, var3);
        this.method_56(var1, Block.FURNACE.id, 0, 6, 3, 3, var3);
        this.method_56(var1, Block.DOUBLE_STONE_SLAB.id, 0, 8, 1, 1, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 4, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 2, 6, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 4, 2, 6, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 2, 1, 4, var3);
        this.method_56(var1, Block.WOODEN_PRESSURE_PLATE.id, 0, 2, 2, 4, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 1, 1, 5, var3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, this.method_75(Block.WOODEN_STAIRS.id, 3), 2, 1, 5, var3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, this.method_75(Block.WOODEN_STAIRS.id, 1), 1, 1, 4, var3);
        if (!this.field_91) {
            int var4 = this.applyYTransform(1);
            int var5 = this.applyXTransform(5, 5);
            int var6 = this.applyZTransform(5, 5);
            if (var3.intersects(var5, var4, var6)) {
                this.field_91 = true;
                this.method_69(var1, var3, var2, 5, 1, 5, field_89, 3 + var2.nextInt(6));
            }
        }

        for (int var7 = 6; var7 <= 8; var7++) {
            if (this.method_57(var1, var7, 0, -1, var3) == 0 && this.method_57(var1, var7, -1, -1, var3) != 0) {
                this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), var7, 0, -1, var3);
            }
        }

        for (int var8 = 0; var8 < 7; var8++) {
            for (int var9 = 0; var9 < 10; var9++) {
                this.clearBlocksUpwards(var1, var9, 6, var8, var3);
                this.method_72(var1, Block.STONE_BRICKS.id, 0, var9, -1, var8, var3);
            }
        }

        this.method_109(var1, var3, 7, 1, 1, 1);
        return true;
    }

    @Override
    protected int method_111(int var1) {
        return 3;
    }
}

