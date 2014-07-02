package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandstoneBlock__Type;
import net.minecraft.block.StoneSlabBlock__Variant;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class TemplePieces__DesertPyramid extends TemplePieces__ScatteredStructurePiece {
    private boolean[] hasChest = new boolean[4];
    private static final List LOOT_ENTRIES = Lists.newArrayList(
        new LootEntry(Items.DIAMOND, 0, 1, 3, 3),
        new LootEntry(Items.IRON_INGOT, 0, 1, 5, 10),
        new LootEntry(Items.GOLD_INGOT, 0, 2, 7, 15),
        new LootEntry(Items.EMERALD, 0, 1, 3, 2),
        new LootEntry(Items.BONE, 0, 4, 6, 20),
        new LootEntry(Items.ROTTEN_FLESH, 0, 3, 7, 16),
        new LootEntry(Items.SADDLE, 0, 1, 1, 3),
        new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1),
        new LootEntry(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 1),
        new LootEntry(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    );

    public TemplePieces__DesertPyramid() {
    }

    public TemplePieces__DesertPyramid(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 21, 15, 21);
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("hasPlacedChest0", this.hasChest[0]);
        var1.putBoolean("hasPlacedChest1", this.hasChest[1]);
        var1.putBoolean("hasPlacedChest2", this.hasChest[2]);
        var1.putBoolean("hasPlacedChest3", this.hasChest[3]);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.hasChest[0] = var1.getBoolean("hasPlacedChest0");
        this.hasChest[1] = var1.getBoolean("hasPlacedChest1");
        this.hasChest[2] = var1.getBoolean("hasPlacedChest2");
        this.hasChest[3] = var1.getBoolean("hasPlacedChest3");
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, -4, 0, this.width - 1, 0, this.depth - 1, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);

        for (int var4 = 1; var4 <= 9; var4++) {
            this.fillWithOutline(
                var1,
                var3,
                var4,
                var4,
                var4,
                this.width - 1 - var4,
                var4,
                this.depth - 1 - var4,
                Blocks.SANDSTONE.defaultState(),
                Blocks.SANDSTONE.defaultState(),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                var4 + 1,
                var4,
                var4 + 1,
                this.width - 2 - var4,
                var4,
                this.depth - 2 - var4,
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
                false
            );
        }

        for (int var14 = 0; var14 < this.width; var14++) {
            for (int var5 = 0; var5 < this.depth; var5++) {
                byte var6 = -5;
                this.fillColumnDown(var1, Blocks.SANDSTONE.defaultState(), var14, var6, var5, var3);
            }
        }

        int var15 = this.postProcessBlockMetadata(Blocks.SANDSTONE_STAIRS, 3);
        int var16 = this.postProcessBlockMetadata(Blocks.SANDSTONE_STAIRS, 2);
        int var17 = this.postProcessBlockMetadata(Blocks.SANDSTONE_STAIRS, 0);
        int var7 = this.postProcessBlockMetadata(Blocks.SANDSTONE_STAIRS, 1);
        int var8 = ~DyeColor.ORANGE.getMetadata() & 15;
        int var9 = ~DyeColor.BLUE.getMetadata() & 15;
        this.fillWithOutline(var1, var3, 0, 0, 0, 4, 9, 4, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 10, 1, 3, 10, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var15), 2, 10, 0, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var16), 2, 10, 4, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var17), 0, 10, 2, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var7), 4, 10, 2, var3);
        this.fillWithOutline(var1, var3, this.width - 5, 0, 0, this.width - 1, 9, 4, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, this.width - 4, 10, 1, this.width - 2, 10, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var15), this.width - 3, 10, 0, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var16), this.width - 3, 10, 4, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var17), this.width - 5, 10, 2, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var7), this.width - 1, 10, 2, var3);
        this.fillWithOutline(var1, var3, 8, 0, 0, 12, 4, 4, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, 1, 0, 11, 3, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 9, 1, 1, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 9, 2, 1, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 9, 3, 1, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 10, 3, 1, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 11, 3, 1, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 11, 2, 1, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 11, 1, 1, var3);
        this.fillWithOutline(var1, var3, 4, 1, 1, 8, 3, 3, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 1, 2, 8, 2, 2, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 12, 1, 1, 16, 3, 3, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 12, 1, 2, 16, 2, 2, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 4, 5, this.width - 6, 4, this.depth - 6, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, 4, 9, 11, 4, 11, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(
            var1,
            var3,
            8,
            1,
            8,
            8,
            3,
            8,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            12,
            1,
            8,
            12,
            3,
            8,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            8,
            1,
            12,
            8,
            3,
            12,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            12,
            1,
            12,
            12,
            3,
            12,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            false
        );
        this.fillWithOutline(var1, var3, 1, 1, 5, 4, 4, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, this.width - 5, 1, 5, this.width - 2, 4, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 6, 7, 9, 6, 7, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, this.width - 7, 7, 9, this.width - 7, 7, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(
            var1,
            var3,
            5,
            5,
            9,
            5,
            7,
            11,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            this.width - 6,
            5,
            9,
            this.width - 6,
            7,
            11,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            false
        );
        this.setBlockState(var1, Blocks.AIR.defaultState(), 5, 5, 10, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 5, 6, 10, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 6, 6, 10, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), this.width - 6, 5, 10, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), this.width - 6, 6, 10, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), this.width - 7, 6, 10, var3);
        this.fillWithOutline(var1, var3, 2, 4, 4, 2, 6, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, this.width - 3, 4, 4, this.width - 3, 6, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var15), 2, 4, 5, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var15), 2, 3, 4, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var15), this.width - 3, 4, 5, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var15), this.width - 3, 3, 4, var3);
        this.fillWithOutline(var1, var3, 1, 1, 3, 2, 2, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, this.width - 3, 1, 3, this.width - 2, 2, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.defaultState(), 1, 1, 2, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.defaultState(), this.width - 2, 1, 2, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.SAND.getId()), 1, 2, 2, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.SAND.getId()), this.width - 2, 2, 2, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var7), 2, 1, 2, var3);
        this.setBlockState(var1, Blocks.SANDSTONE_STAIRS.getStateFromMetadata(var17), this.width - 3, 1, 2, var3);
        this.fillWithOutline(var1, var3, 4, 3, 5, 4, 3, 18, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, this.width - 5, 3, 5, this.width - 5, 3, 17, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 3, 1, 5, 4, 2, 16, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, this.width - 6, 1, 5, this.width - 5, 2, 16, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);

        for (byte var10 = 5; var10 <= 17; var10 += 2) {
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 4, 1, var10, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), 4, 2, var10, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), this.width - 5, 1, var10, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), this.width - 5, 2, var10, var3);
        }

        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 10, 0, 7, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 10, 0, 8, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 9, 0, 9, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 11, 0, 9, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 8, 0, 10, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 12, 0, 10, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 7, 0, 10, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 13, 0, 10, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 9, 0, 11, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 11, 0, 11, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 10, 0, 12, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 10, 0, 13, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var9), 10, 0, 10, var3);

        for (int var18 = 0; var18 <= this.width - 1; var18 += this.width - 1) {
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var18, 2, 1, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 2, 2, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var18, 2, 3, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var18, 3, 1, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 3, 2, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var18, 3, 3, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 4, 1, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), var18, 4, 2, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 4, 3, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var18, 5, 1, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 5, 2, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var18, 5, 3, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 6, 1, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), var18, 6, 2, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 6, 3, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 7, 1, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 7, 2, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var18, 7, 3, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var18, 8, 1, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var18, 8, 2, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var18, 8, 3, var3);
        }

        for (int var19 = 2; var19 <= this.width - 3; var19 += this.width - 3 - 2) {
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var19 - 1, 2, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19, 2, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var19 + 1, 2, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var19 - 1, 3, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19, 3, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var19 + 1, 3, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19 - 1, 4, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), var19, 4, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19 + 1, 4, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var19 - 1, 5, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19, 5, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var19 + 1, 5, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19 - 1, 6, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), var19, 6, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19 + 1, 6, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19 - 1, 7, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19, 7, 0, var3);
            this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), var19 + 1, 7, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var19 - 1, 8, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var19, 8, 0, var3);
            this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), var19 + 1, 8, 0, var3);
        }

        this.fillWithOutline(
            var1,
            var3,
            8,
            4,
            0,
            12,
            6,
            0,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            false
        );
        this.setBlockState(var1, Blocks.AIR.defaultState(), 8, 6, 0, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 12, 6, 0, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 9, 5, 0, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), 10, 5, 0, var3);
        this.setBlockState(var1, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(var8), 11, 5, 0, var3);
        this.fillWithOutline(
            var1,
            var3,
            8,
            -14,
            8,
            12,
            -11,
            12,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            8,
            -10,
            8,
            12,
            -10,
            12,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            8,
            -9,
            8,
            12,
            -9,
            12,
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()),
            false
        );
        this.fillWithOutline(var1, var3, 8, -8, 8, 12, -1, 12, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, -11, 9, 11, -1, 11, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(var1, Blocks.STONE_PRESSURE_PLATE.defaultState(), 10, -11, 10, var3);
        this.fillWithOutline(var1, var3, 9, -13, 9, 11, -13, 11, Blocks.TNT.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 8, -11, 10, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 8, -10, 10, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), 7, -10, 10, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 7, -11, 10, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 12, -11, 10, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 12, -10, 10, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), 13, -10, 10, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 13, -11, 10, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 10, -11, 8, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 10, -10, 8, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), 10, -10, 7, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 10, -11, 7, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 10, -11, 12, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 10, -10, 12, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.CHISELED.getId()), 10, -10, 13, var3);
        this.setBlockState(var1, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId()), 10, -11, 13, var3);

        for (Direction var11 : Direction__Plane.HORIZONTAL) {
            if (!this.hasChest[var11.getIdHorizontal()]) {
                int var12 = var11.getOffsetX() * 2;
                int var13 = var11.getOffsetZ() * 2;
                this.hasChest[var11.getIdHorizontal()] = this.placeChestWithLoot(
                    var1, var3, var2, 10 + var12, -11, 10 + var13, LootEntry.addAll(LOOT_ENTRIES, Items.ENCHANTED_BOOK.createLoot(var2)), 2 + var2.nextInt(5)
                );
            }
        }

        return true;
    }
}

