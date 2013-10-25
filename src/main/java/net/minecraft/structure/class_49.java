package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_49 extends class_53 {
    private static final WeightedRandomChestContent[] field_89 = new WeightedRandomChestContent[]{
        new WeightedRandomChestContent(Items.DIAMOND, 0, 1, 3, 3),
        new WeightedRandomChestContent(Items.IRON_INGOT, 0, 1, 5, 10),
        new WeightedRandomChestContent(Items.GOLD_INGOT, 0, 1, 3, 5),
        new WeightedRandomChestContent(Items.BREAD, 0, 1, 3, 15),
        new WeightedRandomChestContent(Items.APPLE, 0, 1, 3, 15),
        new WeightedRandomChestContent(Items.IRON_PICKAXE, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_SWORD, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_CHESTPLATE, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_HELMET, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_LEGGINGS, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_BOOTS, 0, 1, 1, 5),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.OBSIDIAN), 0, 3, 7, 5),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.SAPLING), 0, 3, 7, 5),
        new WeightedRandomChestContent(Items.SADDLE, 0, 1, 1, 3),
        new WeightedRandomChestContent(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    };
    private boolean field_91;

    public class_49() {
    }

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
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Chest", this.field_91);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_91 = var1.getBoolean("Chest");
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 6 - 1, 0);
        }

        this.method_62(var1, var3, 0, 1, 0, 9, 4, 6, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 0, 0, 0, 9, 0, 6, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.method_62(var1, var3, 0, 4, 0, 9, 4, 6, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.method_62(var1, var3, 0, 5, 0, 9, 5, 6, Blocks.STONE_SLAB, Blocks.STONE_SLAB, false);
        this.method_62(var1, var3, 1, 5, 1, 8, 5, 5, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 1, 1, 0, 2, 3, 0, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 0, 1, 0, 0, 4, 0, Blocks.LOG, Blocks.LOG, false);
        this.method_62(var1, var3, 3, 1, 0, 3, 4, 0, Blocks.LOG, Blocks.LOG, false);
        this.method_62(var1, var3, 0, 1, 6, 0, 4, 6, Blocks.LOG, Blocks.LOG, false);
        this.method_56(var1, Blocks.PLANKS, 0, 3, 3, 1, var3);
        this.method_62(var1, var3, 3, 1, 2, 3, 3, 2, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 4, 1, 3, 5, 3, 3, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 0, 1, 1, 0, 3, 5, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 1, 1, 6, 5, 3, 6, Blocks.PLANKS, Blocks.PLANKS, false);
        this.method_62(var1, var3, 5, 1, 0, 5, 3, 0, Blocks.FENCE, Blocks.FENCE, false);
        this.method_62(var1, var3, 9, 1, 0, 9, 3, 0, Blocks.FENCE, Blocks.FENCE, false);
        this.method_62(var1, var3, 6, 1, 4, 9, 4, 6, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.method_56(var1, Blocks.FLOWING_LAVA, 0, 7, 1, 5, var3);
        this.method_56(var1, Blocks.FLOWING_LAVA, 0, 8, 1, 5, var3);
        this.method_56(var1, Blocks.IRON_BARS, 0, 9, 2, 5, var3);
        this.method_56(var1, Blocks.IRON_BARS, 0, 9, 2, 4, var3);
        this.method_62(var1, var3, 7, 2, 4, 8, 2, 5, Blocks.AIR, Blocks.AIR, false);
        this.method_56(var1, Blocks.COBBLESTONE, 0, 6, 1, 3, var3);
        this.method_56(var1, Blocks.FURNACE, 0, 6, 2, 3, var3);
        this.method_56(var1, Blocks.FURNACE, 0, 6, 3, 3, var3);
        this.method_56(var1, Blocks.DOUBLE_STONE_SLAB, 0, 8, 1, 1, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 0, 2, 2, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 0, 2, 4, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 2, 2, 6, var3);
        this.method_56(var1, Blocks.GLASS_PANE, 0, 4, 2, 6, var3);
        this.method_56(var1, Blocks.FENCE, 0, 2, 1, 4, var3);
        this.method_56(var1, Blocks.WOODEN_PRESSURE_PLATE, 0, 2, 2, 4, var3);
        this.method_56(var1, Blocks.PLANKS, 0, 1, 1, 5, var3);
        this.method_56(var1, Blocks.WOODEN_STAIRS, this.getData(Blocks.WOODEN_STAIRS, 3), 2, 1, 5, var3);
        this.method_56(var1, Blocks.WOODEN_STAIRS, this.getData(Blocks.WOODEN_STAIRS, 1), 1, 1, 4, var3);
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
            if (this.method_6567(var1, var7, 0, -1, var3).getMaterial() == Material.AIR
                && this.method_6567(var1, var7, -1, -1, var3).getMaterial() != Material.AIR) {
                this.method_56(var1, Blocks.STONE_STAIRS, this.getData(Blocks.STONE_STAIRS, 3), var7, 0, -1, var3);
            }
        }

        for (int var8 = 0; var8 < 7; var8++) {
            for (int var9 = 0; var9 < 10; var9++) {
                this.clearBlocksUpwards(var1, var9, 6, var8, var3);
                this.method_72(var1, Blocks.COBBLESTONE, 0, var9, -1, var8, var3);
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

