package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.class_2219;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.class_32;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_15 extends class_31 {
    private static final List field_10223 = Lists.newArrayList(
        new WeightedRandomChestContent(Items.ENDER_PEARL, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.DIAMOND, 0, 1, 3, 3),
        new WeightedRandomChestContent(Items.IRON_INGOT, 0, 1, 5, 10),
        new WeightedRandomChestContent(Items.GOLD_INGOT, 0, 1, 3, 5),
        new WeightedRandomChestContent(Items.REDSTONE, 0, 4, 9, 5),
        new WeightedRandomChestContent(Items.BREAD, 0, 1, 3, 15),
        new WeightedRandomChestContent(Items.APPLE, 0, 1, 3, 15),
        new WeightedRandomChestContent(Items.IRON_PICKAXE, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_SWORD, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_CHESTPLATE, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_HELMET, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_LEGGINGS, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.IRON_BOOTS, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.GOLDEN_APPLE, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.SADDLE, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    );
    private boolean field_29;

    public class_15() {
    }

    public class_15(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.field_6236 = this.method_40(var2);
        this.boundingBox = var3;
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Chest", this.field_29);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_29 = var1.getBoolean("Chest");
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_39((class_27)var1, var2, var3, 1, 1);
    }

    public static class_15 method_25(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -1, 0, 5, 5, 7, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_15(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.method_64(var1, var3, 0, 0, 0, 4, 4, 6, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_6236, 1, 1, 0);
        this.method_41(var1, var2, var3, class_32.OPENING, 1, 1, 6);
        this.fillWithOutline(var1, var3, 3, 1, 2, 3, 1, 4, Blocks.STONE_BRICKS.getDefaultState(), Blocks.STONE_BRICKS.getDefaultState(), false);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.SMOOTHBRICK.method_8926()), 3, 1, 1, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.SMOOTHBRICK.method_8926()), 3, 1, 5, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.SMOOTHBRICK.method_8926()), 3, 2, 2, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.SMOOTHBRICK.method_8926()), 3, 2, 4, var3);

        for (int var4 = 2; var4 <= 4; var4++) {
            this.setBlockState(var1, Blocks.STONE_SLAB.stateFromData(class_2219.SMOOTHBRICK.method_8926()), 2, 1, var4, var3);
        }

        if (!this.field_29 && var3.contains(new BlockPos(this.applyXTransform(3, 3), this.applyYTransform(2), this.applyZTransform(3, 3)))) {
            this.field_29 = true;
            this.placeChest(
                var1,
                var3,
                var2,
                3,
                2,
                3,
                WeightedRandomChestContent.combineLootTables(field_10223, Items.ENCHANTED_BOOK.getLootTable(var2)),
                2 + var2.nextInt(2)
            );
        }

        return true;
    }
}

