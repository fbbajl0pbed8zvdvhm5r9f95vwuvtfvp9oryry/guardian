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

public class class_19 extends class_31 {
    private static final List field_10224 = Lists.newArrayList(
        new WeightedRandomChestContent(Items.BOOK, 0, 1, 3, 20),
        new WeightedRandomChestContent(Items.PAPER, 0, 2, 7, 20),
        new WeightedRandomChestContent(Items.MAP, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.COMPASS, 0, 1, 1, 1)
    );
    private boolean field_39;

    public class_19() {
    }

    public class_19(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.field_6236 = this.method_40(var2);
        this.boundingBox = var3;
        this.field_39 = var3.getBlockCountY() > 6;
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Tall", this.field_39);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_39 = var1.getBoolean("Tall");
    }

    public static class_19 method_29(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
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
        this.method_41(var1, var2, var3, this.field_6236, 4, 1, 0);
        this.fillWithOutlineUnderSeaLevel(var1, var3, var2, 0.07F, 2, 1, 1, 11, 4, 13, Blocks.COBWEB.getDefaultState(), Blocks.COBWEB.getDefaultState(), false);
        boolean var5 = true;
        byte var6 = 12;

        for (int var7 = 1; var7 <= 13; var7++) {
            if ((var7 - 1) % 4 == 0) {
                this.fillWithOutline(var1, var3, 1, 1, var7, 1, 4, var7, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
                this.fillWithOutline(var1, var3, 12, 1, var7, 12, 4, var7, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
                this.setBlockState(var1, Blocks.TORCH.getDefaultState(), 2, 3, var7, var3);
                this.setBlockState(var1, Blocks.TORCH.getDefaultState(), 11, 3, var7, var3);
                if (this.field_39) {
                    this.fillWithOutline(var1, var3, 1, 6, var7, 1, 9, var7, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
                    this.fillWithOutline(var1, var3, 12, 6, var7, 12, 9, var7, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
                }
            } else {
                this.fillWithOutline(var1, var3, 1, 1, var7, 1, 4, var7, Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState(), false);
                this.fillWithOutline(var1, var3, 12, 1, var7, 12, 4, var7, Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState(), false);
                if (this.field_39) {
                    this.fillWithOutline(var1, var3, 1, 6, var7, 1, 9, var7, Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState(), false);
                    this.fillWithOutline(var1, var3, 12, 6, var7, 12, 9, var7, Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState(), false);
                }
            }
        }

        for (byte var10 = 3; var10 < 12; var10 += 2) {
            this.fillWithOutline(var1, var3, 3, 1, var10, 4, 3, var10, Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 6, 1, var10, 7, 3, var10, Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 9, 1, var10, 10, 3, var10, Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState(), false);
        }

        if (this.field_39) {
            this.fillWithOutline(var1, var3, 1, 5, 1, 3, 5, 13, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 10, 5, 1, 12, 5, 13, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 4, 5, 1, 9, 5, 2, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 4, 5, 12, 9, 5, 13, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
            this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 9, 5, 11, var3);
            this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 8, 5, 11, var3);
            this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 9, 5, 10, var3);
            this.fillWithOutline(var1, var3, 3, 6, 2, 3, 6, 12, Blocks.OAK_FENCE.getDefaultState(), Blocks.OAK_FENCE.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 10, 6, 2, 10, 6, 10, Blocks.OAK_FENCE.getDefaultState(), Blocks.OAK_FENCE.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 4, 6, 2, 9, 6, 2, Blocks.OAK_FENCE.getDefaultState(), Blocks.OAK_FENCE.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 4, 6, 12, 8, 6, 12, Blocks.OAK_FENCE.getDefaultState(), Blocks.OAK_FENCE.getDefaultState(), false);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 9, 6, 11, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 8, 6, 11, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 9, 6, 10, var3);
            int var11 = this.getData(Blocks.LADDER, 3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var11), 10, 1, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var11), 10, 2, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var11), 10, 3, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var11), 10, 4, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var11), 10, 5, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var11), 10, 6, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var11), 10, 7, 13, var3);
            byte var8 = 7;
            byte var9 = 7;
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8 - 1, 9, var9, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8, 9, var9, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8 - 1, 8, var9, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8, 8, var9, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8 - 1, 7, var9, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8, 7, var9, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8 - 2, 7, var9, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8 + 1, 7, var9, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8 - 1, 7, var9 - 1, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8 - 1, 7, var9 + 1, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8, 7, var9 - 1, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), var8, 7, var9 + 1, var3);
            this.setBlockState(var1, Blocks.TORCH.getDefaultState(), var8 - 2, 8, var9, var3);
            this.setBlockState(var1, Blocks.TORCH.getDefaultState(), var8 + 1, 8, var9, var3);
            this.setBlockState(var1, Blocks.TORCH.getDefaultState(), var8 - 1, 8, var9 - 1, var3);
            this.setBlockState(var1, Blocks.TORCH.getDefaultState(), var8 - 1, 8, var9 + 1, var3);
            this.setBlockState(var1, Blocks.TORCH.getDefaultState(), var8, 8, var9 - 1, var3);
            this.setBlockState(var1, Blocks.TORCH.getDefaultState(), var8, 8, var9 + 1, var3);
        }

        this.placeChest(
            var1,
            var3,
            var2,
            3,
            3,
            5,
            WeightedRandomChestContent.combineLootTables(field_10224, Items.ENCHANTED_BOOK.getLootTable(var2, 1, 5, 2)),
            1 + var2.nextInt(4)
        );
        if (this.field_39) {
            this.setBlockState(var1, Blocks.AIR.getDefaultState(), 12, 9, 1, var3);
            this.placeChest(
                var1,
                var3,
                var2,
                12,
                8,
                1,
                WeightedRandomChestContent.combineLootTables(field_10224, Items.ENCHANTED_BOOK.getLootTable(var2, 1, 5, 2)),
                1 + var2.nextInt(4)
            );
        }

        return true;
    }
}

