package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.StoneBrickBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.TripwireHookBlock;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_6 extends class_8 {
    private boolean field_7;
    private boolean field_8;
    private boolean field_9;
    private boolean field_10;
    private static final List field_10219 = Lists.newArrayList(
        new WeightedRandomChestContent(Items.DIAMOND, 0, 1, 3, 3),
        new WeightedRandomChestContent(Items.IRON_INGOT, 0, 1, 5, 10),
        new WeightedRandomChestContent(Items.GOLD_INGOT, 0, 2, 7, 15),
        new WeightedRandomChestContent(Items.EMERALD, 0, 1, 3, 2),
        new WeightedRandomChestContent(Items.BONE, 0, 4, 6, 20),
        new WeightedRandomChestContent(Items.ROTTEN_FLESH, 0, 3, 7, 16),
        new WeightedRandomChestContent(Items.SADDLE, 0, 1, 1, 3),
        new WeightedRandomChestContent(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    );
    private static final List field_10220 = Lists.newArrayList(new WeightedRandomChestContent(Items.ARROW, 0, 2, 7, 30));
    private static class_7 field_13 = new class_7(null);

    public class_6() {
    }

    public class_6(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 12, 10, 15);
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("placedMainChest", this.field_7);
        var1.putBoolean("placedHiddenChest", this.field_8);
        var1.putBoolean("placedTrap1", this.field_9);
        var1.putBoolean("placedTrap2", this.field_10);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_7 = var1.getBoolean("placedMainChest");
        this.field_8 = var1.getBoolean("placedHiddenChest");
        this.field_9 = var1.getBoolean("placedTrap1");
        this.field_10 = var1.getBoolean("placedTrap2");
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (!this.method_16(var1, var3, 0)) {
            return false;
        }

        int var4 = this.getData(Blocks.STONE_STAIRS, 3);
        int var5 = this.getData(Blocks.STONE_STAIRS, 2);
        int var6 = this.getData(Blocks.STONE_STAIRS, 0);
        int var7 = this.getData(Blocks.STONE_STAIRS, 1);
        this.method_64(var1, var3, 0, -4, 0, this.field_14 - 1, 0, this.field_16 - 1, false, var2, field_13);
        this.method_64(var1, var3, 2, 1, 2, 9, 2, 2, false, var2, field_13);
        this.method_64(var1, var3, 2, 1, 12, 9, 2, 12, false, var2, field_13);
        this.method_64(var1, var3, 2, 1, 3, 2, 2, 11, false, var2, field_13);
        this.method_64(var1, var3, 9, 1, 3, 9, 2, 11, false, var2, field_13);
        this.method_64(var1, var3, 1, 3, 1, 10, 6, 1, false, var2, field_13);
        this.method_64(var1, var3, 1, 3, 13, 10, 6, 13, false, var2, field_13);
        this.method_64(var1, var3, 1, 3, 2, 1, 6, 12, false, var2, field_13);
        this.method_64(var1, var3, 10, 3, 2, 10, 6, 12, false, var2, field_13);
        this.method_64(var1, var3, 2, 3, 2, 9, 3, 12, false, var2, field_13);
        this.method_64(var1, var3, 2, 6, 2, 9, 6, 12, false, var2, field_13);
        this.method_64(var1, var3, 3, 7, 3, 8, 7, 11, false, var2, field_13);
        this.method_64(var1, var3, 4, 8, 4, 7, 8, 10, false, var2, field_13);
        this.setAir(var1, var3, 3, 1, 3, 8, 2, 11);
        this.setAir(var1, var3, 4, 3, 6, 7, 3, 9);
        this.setAir(var1, var3, 2, 4, 2, 9, 5, 12);
        this.setAir(var1, var3, 4, 6, 5, 7, 6, 9);
        this.setAir(var1, var3, 5, 7, 6, 6, 7, 8);
        this.setAir(var1, var3, 5, 1, 2, 6, 2, 2);
        this.setAir(var1, var3, 5, 2, 12, 6, 2, 12);
        this.setAir(var1, var3, 5, 5, 1, 6, 5, 1);
        this.setAir(var1, var3, 5, 5, 13, 6, 5, 13);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 1, 5, 5, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 10, 5, 5, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 1, 5, 9, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 10, 5, 9, var3);

        for (byte var8 = 0; var8 <= 14; var8 += 14) {
            this.method_64(var1, var3, 2, 4, var8, 2, 5, var8, false, var2, field_13);
            this.method_64(var1, var3, 4, 4, var8, 4, 5, var8, false, var2, field_13);
            this.method_64(var1, var3, 7, 4, var8, 7, 5, var8, false, var2, field_13);
            this.method_64(var1, var3, 9, 4, var8, 9, 5, var8, false, var2, field_13);
        }

        this.method_64(var1, var3, 5, 6, 0, 6, 6, 0, false, var2, field_13);

        for (byte var10 = 0; var10 <= 11; var10 += 11) {
            for (byte var9 = 2; var9 <= 12; var9 += 2) {
                this.method_64(var1, var3, var10, 4, var9, var10, 5, var9, false, var2, field_13);
            }

            this.method_64(var1, var3, var10, 6, 5, var10, 6, 5, false, var2, field_13);
            this.method_64(var1, var3, var10, 6, 9, var10, 6, 9, false, var2, field_13);
        }

        this.method_64(var1, var3, 2, 7, 2, 2, 9, 2, false, var2, field_13);
        this.method_64(var1, var3, 9, 7, 2, 9, 9, 2, false, var2, field_13);
        this.method_64(var1, var3, 2, 7, 12, 2, 9, 12, false, var2, field_13);
        this.method_64(var1, var3, 9, 7, 12, 9, 9, 12, false, var2, field_13);
        this.method_64(var1, var3, 4, 9, 4, 4, 9, 4, false, var2, field_13);
        this.method_64(var1, var3, 7, 9, 4, 7, 9, 4, false, var2, field_13);
        this.method_64(var1, var3, 4, 9, 10, 4, 9, 10, false, var2, field_13);
        this.method_64(var1, var3, 7, 9, 10, 7, 9, 10, false, var2, field_13);
        this.method_64(var1, var3, 5, 9, 7, 6, 9, 7, false, var2, field_13);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 5, 9, 6, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 6, 9, 6, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var5), 5, 9, 8, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var5), 6, 9, 8, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 4, 0, 0, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 5, 0, 0, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 6, 0, 0, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 7, 0, 0, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 4, 1, 8, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 4, 2, 9, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 4, 3, 10, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 7, 1, 8, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 7, 2, 9, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 7, 3, 10, var3);
        this.method_64(var1, var3, 4, 1, 9, 4, 1, 9, false, var2, field_13);
        this.method_64(var1, var3, 7, 1, 9, 7, 1, 9, false, var2, field_13);
        this.method_64(var1, var3, 4, 1, 10, 7, 2, 10, false, var2, field_13);
        this.method_64(var1, var3, 5, 4, 5, 6, 4, 5, false, var2, field_13);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var6), 4, 4, 5, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var7), 7, 4, 5, var3);

        for (int var11 = 0; var11 < 4; var11++) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var5), 5, 0 - var11, 6 + var11, var3);
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var5), 6, 0 - var11, 6 + var11, var3);
            this.setAir(var1, var3, 5, 0 - var11, 7 + var11, 6, 0 - var11, 9 + var11);
        }

        this.setAir(var1, var3, 1, -3, 12, 10, -1, 13);
        this.setAir(var1, var3, 1, -3, 1, 3, -1, 13);
        this.setAir(var1, var3, 1, -3, 1, 9, -1, 5);

        for (byte var12 = 1; var12 <= 13; var12 += 2) {
            this.method_64(var1, var3, 1, -3, var12, 1, -2, var12, false, var2, field_13);
        }

        for (byte var13 = 2; var13 <= 12; var13 += 2) {
            this.method_64(var1, var3, 1, -1, var13, 3, -1, var13, false, var2, field_13);
        }

        this.method_64(var1, var3, 2, -2, 1, 5, -2, 1, false, var2, field_13);
        this.method_64(var1, var3, 7, -2, 1, 9, -2, 1, false, var2, field_13);
        this.method_64(var1, var3, 6, -3, 1, 6, -3, 1, false, var2, field_13);
        this.method_64(var1, var3, 6, -1, 1, 6, -1, 1, false, var2, field_13);
        this.setBlockState(
            var1,
            Blocks.TRIPWIRE_HOOK.stateFromData(this.getData(Blocks.TRIPWIRE_HOOK, Direction.EAST.getHorizontal())).with(TripwireHookBlock.ATTACHED, true),
            1,
            -3,
            8,
            var3
        );
        this.setBlockState(
            var1,
            Blocks.TRIPWIRE_HOOK.stateFromData(this.getData(Blocks.TRIPWIRE_HOOK, Direction.WEST.getHorizontal())).with(TripwireHookBlock.ATTACHED, true),
            4,
            -3,
            8,
            var3
        );
        this.setBlockState(var1, Blocks.TRIPWIRE.getDefaultState().with(TripwireBlock.ATTACHED, true), 2, -3, 8, var3);
        this.setBlockState(var1, Blocks.TRIPWIRE.getDefaultState().with(TripwireBlock.ATTACHED, true), 3, -3, 8, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 5, -3, 7, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 5, -3, 6, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 5, -3, 5, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 5, -3, 4, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 5, -3, 3, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 5, -3, 2, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 5, -3, 1, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 4, -3, 1, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 3, -3, 1, var3);
        if (!this.field_9) {
            this.field_9 = this.placeDispenser(var1, var3, var2, 3, -2, 1, Direction.NORTH.getId(), field_10220, 2);
        }

        this.setBlockState(var1, Blocks.VINE.stateFromData(15), 3, -2, 2, var3);
        this.setBlockState(
            var1,
            Blocks.TRIPWIRE_HOOK.stateFromData(this.getData(Blocks.TRIPWIRE_HOOK, Direction.NORTH.getHorizontal())).with(TripwireHookBlock.ATTACHED, true),
            7,
            -3,
            1,
            var3
        );
        this.setBlockState(
            var1,
            Blocks.TRIPWIRE_HOOK.stateFromData(this.getData(Blocks.TRIPWIRE_HOOK, Direction.SOUTH.getHorizontal())).with(TripwireHookBlock.ATTACHED, true),
            7,
            -3,
            5,
            var3
        );
        this.setBlockState(var1, Blocks.TRIPWIRE.getDefaultState().with(TripwireBlock.ATTACHED, true), 7, -3, 2, var3);
        this.setBlockState(var1, Blocks.TRIPWIRE.getDefaultState().with(TripwireBlock.ATTACHED, true), 7, -3, 3, var3);
        this.setBlockState(var1, Blocks.TRIPWIRE.getDefaultState().with(TripwireBlock.ATTACHED, true), 7, -3, 4, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 8, -3, 6, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 9, -3, 6, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 9, -3, 5, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 9, -3, 4, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 9, -2, 4, var3);
        if (!this.field_10) {
            this.field_10 = this.placeDispenser(var1, var3, var2, 9, -2, 3, Direction.WEST.getId(), field_10220, 2);
        }

        this.setBlockState(var1, Blocks.VINE.stateFromData(15), 8, -1, 3, var3);
        this.setBlockState(var1, Blocks.VINE.stateFromData(15), 8, -2, 3, var3);
        if (!this.field_7) {
            this.field_7 = this.placeChest(
                var1,
                var3,
                var2,
                8,
                -3,
                3,
                WeightedRandomChestContent.combineLootTables(field_10219, Items.ENCHANTED_BOOK.getLootTable(var2)),
                2 + var2.nextInt(5)
            );
        }

        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 9, -3, 2, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 8, -3, 1, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 4, -3, 5, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 5, -2, 5, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 5, -1, 5, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 6, -3, 5, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 7, -2, 5, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 7, -1, 5, var3);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 8, -3, 5, var3);
        this.method_64(var1, var3, 9, -1, 1, 9, -1, 5, false, var2, field_13);
        this.setAir(var1, var3, 8, -3, 8, 10, -1, 10);
        this.setBlockState(var1, Blocks.STONE_BRICKS.stateFromData(StoneBrickBlock.CHISELED_ID), 8, -2, 11, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.stateFromData(StoneBrickBlock.CHISELED_ID), 9, -2, 11, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.stateFromData(StoneBrickBlock.CHISELED_ID), 10, -2, 11, var3);
        this.setBlockState(
            var1,
            Blocks.LEVER.stateFromData(LeverBlock.getDataFromDirection(Direction.getById(this.getData(Blocks.LEVER, Direction.NORTH.getId())))),
            8,
            -2,
            12,
            var3
        );
        this.setBlockState(
            var1,
            Blocks.LEVER.stateFromData(LeverBlock.getDataFromDirection(Direction.getById(this.getData(Blocks.LEVER, Direction.NORTH.getId())))),
            9,
            -2,
            12,
            var3
        );
        this.setBlockState(
            var1,
            Blocks.LEVER.stateFromData(LeverBlock.getDataFromDirection(Direction.getById(this.getData(Blocks.LEVER, Direction.NORTH.getId())))),
            10,
            -2,
            12,
            var3
        );
        this.method_64(var1, var3, 8, -3, 8, 8, -3, 10, false, var2, field_13);
        this.method_64(var1, var3, 10, -3, 8, 10, -3, 10, false, var2, field_13);
        this.setBlockState(var1, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 10, -2, 9, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 8, -2, 9, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 8, -2, 10, var3);
        this.setBlockState(var1, Blocks.REDSTONE_WIRE.getDefaultState(), 10, -1, 9, var3);
        this.setBlockState(var1, Blocks.STICKY_PISTON.stateFromData(Direction.UP.getId()), 9, -2, 8, var3);
        this.setBlockState(var1, Blocks.STICKY_PISTON.stateFromData(this.getData(Blocks.STICKY_PISTON, Direction.WEST.getId())), 10, -2, 8, var3);
        this.setBlockState(var1, Blocks.STICKY_PISTON.stateFromData(this.getData(Blocks.STICKY_PISTON, Direction.WEST.getId())), 10, -1, 8, var3);
        this.setBlockState(
            var1, Blocks.UNPOWERED_REPEATER.stateFromData(this.getData(Blocks.UNPOWERED_REPEATER, Direction.NORTH.getHorizontal())), 10, -2, 10, var3
        );
        if (!this.field_8) {
            this.field_8 = this.placeChest(
                var1,
                var3,
                var2,
                9,
                -3,
                10,
                WeightedRandomChestContent.combineLootTables(field_10219, Items.ENCHANTED_BOOK.getLootTable(var2)),
                2 + var2.nextInt(5)
            );
        }

        return true;
    }
}

