package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_24 extends class_31 {
    private static final List field_10225 = Lists.newArrayList(
        new WeightedRandomChestContent(Items.IRON_INGOT, 0, 1, 5, 10),
        new WeightedRandomChestContent(Items.GOLD_INGOT, 0, 1, 3, 5),
        new WeightedRandomChestContent(Items.REDSTONE, 0, 4, 9, 5),
        new WeightedRandomChestContent(Items.COAL, 0, 3, 8, 10),
        new WeightedRandomChestContent(Items.BREAD, 0, 1, 3, 15),
        new WeightedRandomChestContent(Items.APPLE, 0, 1, 3, 15),
        new WeightedRandomChestContent(Items.IRON_PICKAXE, 0, 1, 1, 1)
    );
    protected int field_47;

    public class_24() {
    }

    public class_24(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.field_6236 = this.method_40(var2);
        this.boundingBox = var3;
        this.field_47 = var2.nextInt(5);
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putInt("Type", this.field_47);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_47 = var1.getInt("Type");
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_39((class_27)var1, var2, var3, 4, 1);
        this.method_9265((class_27)var1, var2, var3, 1, 4);
        this.method_9266((class_27)var1, var2, var3, 1, 4);
    }

    public static class_24 method_34(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -4, -1, 0, 11, 7, 11, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_24(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.method_64(var1, var3, 0, 0, 0, 10, 6, 10, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_6236, 4, 1, 0);
        this.fillWithOutline(var1, var3, 4, 1, 10, 6, 3, 10, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 4, 0, 3, 6, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 10, 1, 4, 10, 3, 6, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        switch (this.field_47) {
            case 0:
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 5, 1, 5, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 5, 2, 5, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 5, 3, 5, var3);
                this.setBlockState(var1, Blocks.TORCH.getDefaultState(), 4, 3, 5, var3);
                this.setBlockState(var1, Blocks.TORCH.getDefaultState(), 6, 3, 5, var3);
                this.setBlockState(var1, Blocks.TORCH.getDefaultState(), 5, 3, 4, var3);
                this.setBlockState(var1, Blocks.TORCH.getDefaultState(), 5, 3, 6, var3);
                this.setBlockState(var1, Blocks.STONE_SLAB.getDefaultState(), 4, 1, 4, var3);
                this.setBlockState(var1, Blocks.STONE_SLAB.getDefaultState(), 4, 1, 5, var3);
                this.setBlockState(var1, Blocks.STONE_SLAB.getDefaultState(), 4, 1, 6, var3);
                this.setBlockState(var1, Blocks.STONE_SLAB.getDefaultState(), 6, 1, 4, var3);
                this.setBlockState(var1, Blocks.STONE_SLAB.getDefaultState(), 6, 1, 5, var3);
                this.setBlockState(var1, Blocks.STONE_SLAB.getDefaultState(), 6, 1, 6, var3);
                this.setBlockState(var1, Blocks.STONE_SLAB.getDefaultState(), 5, 1, 4, var3);
                this.setBlockState(var1, Blocks.STONE_SLAB.getDefaultState(), 5, 1, 6, var3);
                break;
            case 1:
                for (int var8 = 0; var8 < 5; var8++) {
                    this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 3, 1, 3 + var8, var3);
                    this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 7, 1, 3 + var8, var3);
                    this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 3 + var8, 1, 3, var3);
                    this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 3 + var8, 1, 7, var3);
                }

                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 5, 1, 5, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 5, 2, 5, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 5, 3, 5, var3);
                this.setBlockState(var1, Blocks.FLOWING_WATER.getDefaultState(), 5, 4, 5, var3);
                break;
            case 2:
                for (int var4 = 1; var4 <= 9; var4++) {
                    this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 1, 3, var4, var3);
                    this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 9, 3, var4, var3);
                }

                for (int var5 = 1; var5 <= 9; var5++) {
                    this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), var5, 3, 1, var3);
                    this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), var5, 3, 9, var3);
                }

                this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 5, 1, 4, var3);
                this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 5, 1, 6, var3);
                this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 5, 3, 4, var3);
                this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 5, 3, 6, var3);
                this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, 1, 5, var3);
                this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 6, 1, 5, var3);
                this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, 3, 5, var3);
                this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 6, 3, 5, var3);

                for (int var6 = 1; var6 <= 3; var6++) {
                    this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, var6, 4, var3);
                    this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 6, var6, 4, var3);
                    this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, var6, 6, var3);
                    this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 6, var6, 6, var3);
                }

                this.setBlockState(var1, Blocks.TORCH.getDefaultState(), 5, 3, 5, var3);

                for (int var7 = 2; var7 <= 8; var7++) {
                    this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 2, 3, var7, var3);
                    this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 3, 3, var7, var3);
                    if (var7 <= 3 || var7 >= 7) {
                        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 4, 3, var7, var3);
                        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 5, 3, var7, var3);
                        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 6, 3, var7, var3);
                    }

                    this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 7, 3, var7, var3);
                    this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 8, 3, var7, var3);
                }

                this.setBlockState(var1, Blocks.LADDER.stateFromData(this.getData(Blocks.LADDER, Direction.WEST.getId())), 9, 1, 3, var3);
                this.setBlockState(var1, Blocks.LADDER.stateFromData(this.getData(Blocks.LADDER, Direction.WEST.getId())), 9, 2, 3, var3);
                this.setBlockState(var1, Blocks.LADDER.stateFromData(this.getData(Blocks.LADDER, Direction.WEST.getId())), 9, 3, 3, var3);
                this.placeChest(
                    var1,
                    var3,
                    var2,
                    3,
                    4,
                    8,
                    WeightedRandomChestContent.combineLootTables(field_10225, Items.ENCHANTED_BOOK.getLootTable(var2)),
                    1 + var2.nextInt(4)
                );
        }

        return true;
    }
}

