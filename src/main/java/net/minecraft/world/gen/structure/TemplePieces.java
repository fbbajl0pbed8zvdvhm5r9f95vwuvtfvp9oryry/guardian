package net.minecraft.world.gen.structure;

import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.SandstoneBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.block.StonebrickBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.TripwireHookBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class TemplePieces {
    public static void register() {
        StructureRegistry.registerPiece(TemplePieces.DesertPyramid.class, "TeDP");
        StructureRegistry.registerPiece(TemplePieces.JungleTemple.class, "TeJP");
        StructureRegistry.registerPiece(TemplePieces.WitchHut.class, "TeSH");
        StructureRegistry.registerPiece(TemplePieces.Igloo.class, "Iglu");
    }

    public static class DesertPyramid extends TemplePieces.ScatteredStructurePiece {
        private final boolean[] hasChest = new boolean[4];

        public DesertPyramid() {
        }

        public DesertPyramid(Random random, int i, int j) {
            super(random, i, 64, j, 21, 15, 21);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("hasPlacedChest0", this.hasChest[0]);
            nbtCompound.putBoolean("hasPlacedChest1", this.hasChest[1]);
            nbtCompound.putBoolean("hasPlacedChest2", this.hasChest[2]);
            nbtCompound.putBoolean("hasPlacedChest3", this.hasChest[3]);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.hasChest[0] = nbtCompound.getBoolean("hasPlacedChest0");
            this.hasChest[1] = nbtCompound.getBoolean("hasPlacedChest1");
            this.hasChest[2] = nbtCompound.getBoolean("hasPlacedChest2");
            this.hasChest[3] = nbtCompound.getBoolean("hasPlacedChest3");
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(
                world, structureBox, 0, -4, 0, this.width - 1, 0, this.depth - 1, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
            );

            for (int i = 1; i <= 9; i++) {
                this.fillWithOutline(
                    world,
                    structureBox,
                    i,
                    i,
                    i,
                    this.width - 1 - i,
                    i,
                    this.depth - 1 - i,
                    Blocks.SANDSTONE.defaultState(),
                    Blocks.SANDSTONE.defaultState(),
                    false
                );
                this.fillWithOutline(
                    world,
                    structureBox,
                    i + 1,
                    i,
                    i + 1,
                    this.width - 2 - i,
                    i,
                    this.depth - 2 - i,
                    Blocks.AIR.defaultState(),
                    Blocks.AIR.defaultState(),
                    false
                );
            }

            for (int j = 0; j < this.width; j++) {
                for (int k = 0; k < this.depth; k++) {
                    int l = -5;
                    this.fillColumnDown(world, Blocks.SANDSTONE.defaultState(), j, -5, k, structureBox);
                }
            }

            BlockState blockState = Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH);
            BlockState blockState2 = Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH);
            BlockState blockState3 = Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.EAST);
            BlockState blockState4 = Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST);
            int m = ~DyeColor.ORANGE.getMetadata() & 15;
            int n = ~DyeColor.BLUE.getMetadata() & 15;
            this.fillWithOutline(world, structureBox, 0, 0, 0, 4, 9, 4, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 10, 1, 3, 10, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
            this.setBlockState(world, blockState, 2, 10, 0, structureBox);
            this.setBlockState(world, blockState2, 2, 10, 4, structureBox);
            this.setBlockState(world, blockState3, 0, 10, 2, structureBox);
            this.setBlockState(world, blockState4, 4, 10, 2, structureBox);
            this.fillWithOutline(
                world, structureBox, this.width - 5, 0, 0, this.width - 1, 9, 4, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, this.width - 4, 10, 1, this.width - 2, 10, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
            );
            this.setBlockState(world, blockState, this.width - 3, 10, 0, structureBox);
            this.setBlockState(world, blockState2, this.width - 3, 10, 4, structureBox);
            this.setBlockState(world, blockState3, this.width - 5, 10, 2, structureBox);
            this.setBlockState(world, blockState4, this.width - 1, 10, 2, structureBox);
            this.fillWithOutline(world, structureBox, 8, 0, 0, 12, 4, 4, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 9, 1, 0, 11, 3, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 9, 1, 1, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 9, 2, 1, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 9, 3, 1, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 10, 3, 1, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 11, 3, 1, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 11, 2, 1, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 11, 1, 1, structureBox);
            this.fillWithOutline(world, structureBox, 4, 1, 1, 8, 3, 3, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 1, 2, 8, 2, 2, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 12, 1, 1, 16, 3, 3, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 12, 1, 2, 16, 2, 2, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 5, 4, 5, this.width - 6, 4, this.depth - 6, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 9, 4, 9, 11, 4, 11, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(
                world,
                structureBox,
                8,
                1,
                8,
                8,
                3,
                8,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                12,
                1,
                8,
                12,
                3,
                8,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                8,
                1,
                12,
                8,
                3,
                12,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                12,
                1,
                12,
                12,
                3,
                12,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                false
            );
            this.fillWithOutline(world, structureBox, 1, 1, 5, 4, 4, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, this.width - 5, 1, 5, this.width - 2, 4, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 6, 7, 9, 6, 7, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, this.width - 7, 7, 9, this.width - 7, 7, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
            );
            this.fillWithOutline(
                world,
                structureBox,
                5,
                5,
                9,
                5,
                7,
                11,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                this.width - 6,
                5,
                9,
                this.width - 6,
                7,
                11,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                false
            );
            this.setBlockState(world, Blocks.AIR.defaultState(), 5, 5, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 5, 6, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 6, 6, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), this.width - 6, 5, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), this.width - 6, 6, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), this.width - 7, 6, 10, structureBox);
            this.fillWithOutline(world, structureBox, 2, 4, 4, 2, 6, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, this.width - 3, 4, 4, this.width - 3, 6, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.setBlockState(world, blockState, 2, 4, 5, structureBox);
            this.setBlockState(world, blockState, 2, 3, 4, structureBox);
            this.setBlockState(world, blockState, this.width - 3, 4, 5, structureBox);
            this.setBlockState(world, blockState, this.width - 3, 3, 4, structureBox);
            this.fillWithOutline(world, structureBox, 1, 1, 3, 2, 2, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, this.width - 3, 1, 3, this.width - 2, 2, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
            );
            this.setBlockState(world, Blocks.SANDSTONE.defaultState(), 1, 1, 2, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.defaultState(), this.width - 2, 1, 2, structureBox);
            this.setBlockState(world, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock.Variant.SAND.getId()), 1, 2, 2, structureBox);
            this.setBlockState(world, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock.Variant.SAND.getId()), this.width - 2, 2, 2, structureBox);
            this.setBlockState(world, blockState4, 2, 1, 2, structureBox);
            this.setBlockState(world, blockState3, this.width - 3, 1, 2, structureBox);
            this.fillWithOutline(world, structureBox, 4, 3, 5, 4, 3, 18, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, this.width - 5, 3, 5, this.width - 5, 3, 17, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 3, 1, 5, 4, 2, 16, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, this.width - 6, 1, 5, this.width - 5, 2, 16, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);

            for (int o = 5; o <= 17; o += 2) {
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 4, 1, o, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), 4, 2, o, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), this.width - 5, 1, o, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), this.width - 5, 2, o, structureBox);
            }

            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 10, 0, 7, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 10, 0, 8, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 9, 0, 9, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 11, 0, 9, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 8, 0, 10, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 12, 0, 10, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 7, 0, 10, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 13, 0, 10, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 9, 0, 11, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 11, 0, 11, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 10, 0, 12, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 10, 0, 13, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(n), 10, 0, 10, structureBox);

            for (int p = 0; p <= this.width - 1; p += this.width - 1) {
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), p, 2, 1, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 2, 2, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), p, 2, 3, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), p, 3, 1, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 3, 2, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), p, 3, 3, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 4, 1, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), p, 4, 2, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 4, 3, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), p, 5, 1, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 5, 2, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), p, 5, 3, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 6, 1, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), p, 6, 2, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 6, 3, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 7, 1, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 7, 2, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), p, 7, 3, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), p, 8, 1, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), p, 8, 2, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), p, 8, 3, structureBox);
            }

            for (int q = 2; q <= this.width - 3; q += this.width - 3 - 2) {
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), q - 1, 2, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q, 2, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), q + 1, 2, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), q - 1, 3, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q, 3, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), q + 1, 3, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q - 1, 4, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), q, 4, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q + 1, 4, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), q - 1, 5, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q, 5, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), q + 1, 5, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q - 1, 6, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), q, 6, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q + 1, 6, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q - 1, 7, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q, 7, 0, structureBox);
                this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), q + 1, 7, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), q - 1, 8, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), q, 8, 0, structureBox);
                this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), q + 1, 8, 0, structureBox);
            }

            this.fillWithOutline(
                world,
                structureBox,
                8,
                4,
                0,
                12,
                6,
                0,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                false
            );
            this.setBlockState(world, Blocks.AIR.defaultState(), 8, 6, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 12, 6, 0, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 9, 5, 0, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), 10, 5, 0, structureBox);
            this.setBlockState(world, Blocks.STAINED_HARDENED_CLAY.getStateFromMetadata(m), 11, 5, 0, structureBox);
            this.fillWithOutline(
                world,
                structureBox,
                8,
                -14,
                8,
                12,
                -11,
                12,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                8,
                -10,
                8,
                12,
                -10,
                12,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                8,
                -9,
                8,
                12,
                -9,
                12,
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()),
                false
            );
            this.fillWithOutline(world, structureBox, 8, -8, 8, 12, -1, 12, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 9, -11, 9, 11, -1, 11, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.setBlockState(world, Blocks.STONE_PRESSURE_PLATE.defaultState(), 10, -11, 10, structureBox);
            this.fillWithOutline(world, structureBox, 9, -13, 9, 11, -13, 11, Blocks.TNT.defaultState(), Blocks.AIR.defaultState(), false);
            this.setBlockState(world, Blocks.AIR.defaultState(), 8, -11, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 8, -10, 10, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), 7, -10, 10, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 7, -11, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 12, -11, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 12, -10, 10, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), 13, -10, 10, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 13, -11, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 10, -11, 8, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 10, -10, 8, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), 10, -10, 7, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 10, -11, 7, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 10, -11, 12, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 10, -10, 12, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.CHISELED.getId()), 10, -10, 13, structureBox);
            this.setBlockState(world, Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId()), 10, -11, 13, structureBox);

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (!this.hasChest[direction.getIdHorizontal()]) {
                    int r = direction.getOffsetX() * 2;
                    int s = direction.getOffsetZ() * 2;
                    this.hasChest[direction.getIdHorizontal()] = this.placeChestWithLoot(
                        world, structureBox, random, 10 + r, -11, 10 + s, BuiltInLootTables.DESERT_PYRAMID
                    );
                }
            }

            return true;
        }
    }

    public static class Igloo extends TemplePieces.ScatteredStructurePiece {
        private static final Identifier TOP_LOCATION = new Identifier("igloo/igloo_top");
        private static final Identifier MIDDLE_LOCATION = new Identifier("igloo/igloo_middle");
        private static final Identifier BOTTOM_LOCATION = new Identifier("igloo/igloo_bottom");

        public Igloo() {
        }

        public Igloo(Random random, int i, int j) {
            super(random, i, 64, j, 7, 5, 8);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (!this.updateHPos(world, structureBox, -1)) {
                return false;
            }

            StructureBox structureBox2 = this.getBounds();
            BlockPos blockPos = new BlockPos(structureBox2.minX, structureBox2.minY, structureBox2.minZ);
            BlockRotation[] blockRotations = BlockRotation.values();
            MinecraftServer minecraftServer = world.getServer();
            StructureManager structureManager = world.getStorage().getStructureManager();
            StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
                .setRotation(blockRotations[random.nextInt(blockRotations.length)])
                .setIgnoredBlock(Blocks.STRUCTURE_VOID)
                .setBox(structureBox2);
            StructureTemplate structureTemplate = structureManager.getOrCreate(minecraftServer, TOP_LOCATION);
            structureTemplate.placeInChunk(world, blockPos, structurePlaceSettings);
            if (random.nextDouble() < 0.5) {
                StructureTemplate structureTemplate2 = structureManager.getOrCreate(minecraftServer, MIDDLE_LOCATION);
                StructureTemplate structureTemplate3 = structureManager.getOrCreate(minecraftServer, BOTTOM_LOCATION);
                int i = random.nextInt(8) + 4;

                for (int j = 0; j < i; j++) {
                    BlockPos blockPos2 = structureTemplate.findConnectionPos(
                        structurePlaceSettings, new BlockPos(3, -1 - j * 3, 5), structurePlaceSettings, new BlockPos(1, 2, 1)
                    );
                    structureTemplate2.placeInChunk(world, blockPos.add(blockPos2), structurePlaceSettings);
                }

                BlockPos blockPos3 = blockPos.add(
                    structureTemplate.findConnectionPos(structurePlaceSettings, new BlockPos(3, -1 - i * 3, 5), structurePlaceSettings, new BlockPos(3, 5, 7))
                );
                structureTemplate3.placeInChunk(world, blockPos3, structurePlaceSettings);
                Map<BlockPos, String> map = structureTemplate3.filterBlocks(blockPos3, structurePlaceSettings);

                for (Entry<BlockPos, String> entry : map.entrySet()) {
                    if ("chest".equals(entry.getValue())) {
                        BlockPos blockPos4 = entry.getKey();
                        world.setBlockState(blockPos4, Blocks.AIR.defaultState(), 3);
                        BlockEntity blockEntity = world.getBlockEntity(blockPos4.down());
                        if (blockEntity instanceof ChestBlockEntity) {
                            ((ChestBlockEntity)blockEntity).setLootTable(BuiltInLootTables.IGLOO, random.nextLong());
                        }
                    }
                }
            } else {
                BlockPos blockPos5 = StructureTemplate.calculateRelativePos(structurePlaceSettings, new BlockPos(3, 0, 5));
                world.setBlockState(blockPos.add(blockPos5), Blocks.SNOW.defaultState(), 3);
            }

            return true;
        }
    }

    public static class JungleTemple extends TemplePieces.ScatteredStructurePiece {
        private boolean hasMainChest;
        private boolean hasHiddenChest;
        private boolean hasPrimaryTrap;
        private boolean hasSecondaryTrap;
        private static final TemplePieces.JungleTemple.CobblestonePicker COBBLESTONE_PICKER = new TemplePieces.JungleTemple.CobblestonePicker();

        public JungleTemple() {
        }

        public JungleTemple(Random random, int i, int j) {
            super(random, i, 64, j, 12, 10, 15);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("placedMainChest", this.hasMainChest);
            nbtCompound.putBoolean("placedHiddenChest", this.hasHiddenChest);
            nbtCompound.putBoolean("placedTrap1", this.hasPrimaryTrap);
            nbtCompound.putBoolean("placedTrap2", this.hasSecondaryTrap);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.hasMainChest = nbtCompound.getBoolean("placedMainChest");
            this.hasHiddenChest = nbtCompound.getBoolean("placedHiddenChest");
            this.hasPrimaryTrap = nbtCompound.getBoolean("placedTrap1");
            this.hasSecondaryTrap = nbtCompound.getBoolean("placedTrap2");
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (!this.updateHPos(world, structureBox, 0)) {
                return false;
            }

            this.fill(world, structureBox, 0, -4, 0, this.width - 1, 0, this.depth - 1, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 2, 1, 2, 9, 2, 2, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 2, 1, 12, 9, 2, 12, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 2, 1, 3, 2, 2, 11, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 9, 1, 3, 9, 2, 11, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 1, 3, 1, 10, 6, 1, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 1, 3, 13, 10, 6, 13, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 1, 3, 2, 1, 6, 12, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 10, 3, 2, 10, 6, 12, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 2, 3, 2, 9, 3, 12, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 2, 6, 2, 9, 6, 12, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 3, 7, 3, 8, 7, 11, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 4, 8, 4, 7, 8, 10, false, random, COBBLESTONE_PICKER);
            this.fillAir(world, structureBox, 3, 1, 3, 8, 2, 11);
            this.fillAir(world, structureBox, 4, 3, 6, 7, 3, 9);
            this.fillAir(world, structureBox, 2, 4, 2, 9, 5, 12);
            this.fillAir(world, structureBox, 4, 6, 5, 7, 6, 9);
            this.fillAir(world, structureBox, 5, 7, 6, 6, 7, 8);
            this.fillAir(world, structureBox, 5, 1, 2, 6, 2, 2);
            this.fillAir(world, structureBox, 5, 2, 12, 6, 2, 12);
            this.fillAir(world, structureBox, 5, 5, 1, 6, 5, 1);
            this.fillAir(world, structureBox, 5, 5, 13, 6, 5, 13);
            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 5, 5, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 10, 5, 5, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 5, 9, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 10, 5, 9, structureBox);

            for (int i = 0; i <= 14; i += 14) {
                this.fill(world, structureBox, 2, 4, i, 2, 5, i, false, random, COBBLESTONE_PICKER);
                this.fill(world, structureBox, 4, 4, i, 4, 5, i, false, random, COBBLESTONE_PICKER);
                this.fill(world, structureBox, 7, 4, i, 7, 5, i, false, random, COBBLESTONE_PICKER);
                this.fill(world, structureBox, 9, 4, i, 9, 5, i, false, random, COBBLESTONE_PICKER);
            }

            this.fill(world, structureBox, 5, 6, 0, 6, 6, 0, false, random, COBBLESTONE_PICKER);

            for (int j = 0; j <= 11; j += 11) {
                for (int k = 2; k <= 12; k += 2) {
                    this.fill(world, structureBox, j, 4, k, j, 5, k, false, random, COBBLESTONE_PICKER);
                }

                this.fill(world, structureBox, j, 6, 5, j, 6, 5, false, random, COBBLESTONE_PICKER);
                this.fill(world, structureBox, j, 6, 9, j, 6, 9, false, random, COBBLESTONE_PICKER);
            }

            this.fill(world, structureBox, 2, 7, 2, 2, 9, 2, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 9, 7, 2, 9, 9, 2, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 2, 7, 12, 2, 9, 12, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 9, 7, 12, 9, 9, 12, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 4, 9, 4, 4, 9, 4, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 7, 9, 4, 7, 9, 4, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 4, 9, 10, 4, 9, 10, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 7, 9, 10, 7, 9, 10, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 5, 9, 7, 6, 9, 7, false, random, COBBLESTONE_PICKER);
            BlockState blockState = Blocks.STONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.EAST);
            BlockState blockState2 = Blocks.STONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST);
            BlockState blockState3 = Blocks.STONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH);
            BlockState blockState4 = Blocks.STONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH);
            this.setBlockState(world, blockState4, 5, 9, 6, structureBox);
            this.setBlockState(world, blockState4, 6, 9, 6, structureBox);
            this.setBlockState(world, blockState3, 5, 9, 8, structureBox);
            this.setBlockState(world, blockState3, 6, 9, 8, structureBox);
            this.setBlockState(world, blockState4, 4, 0, 0, structureBox);
            this.setBlockState(world, blockState4, 5, 0, 0, structureBox);
            this.setBlockState(world, blockState4, 6, 0, 0, structureBox);
            this.setBlockState(world, blockState4, 7, 0, 0, structureBox);
            this.setBlockState(world, blockState4, 4, 1, 8, structureBox);
            this.setBlockState(world, blockState4, 4, 2, 9, structureBox);
            this.setBlockState(world, blockState4, 4, 3, 10, structureBox);
            this.setBlockState(world, blockState4, 7, 1, 8, structureBox);
            this.setBlockState(world, blockState4, 7, 2, 9, structureBox);
            this.setBlockState(world, blockState4, 7, 3, 10, structureBox);
            this.fill(world, structureBox, 4, 1, 9, 4, 1, 9, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 7, 1, 9, 7, 1, 9, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 4, 1, 10, 7, 2, 10, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 5, 4, 5, 6, 4, 5, false, random, COBBLESTONE_PICKER);
            this.setBlockState(world, blockState, 4, 4, 5, structureBox);
            this.setBlockState(world, blockState2, 7, 4, 5, structureBox);

            for (int l = 0; l < 4; l++) {
                this.setBlockState(world, blockState3, 5, 0 - l, 6 + l, structureBox);
                this.setBlockState(world, blockState3, 6, 0 - l, 6 + l, structureBox);
                this.fillAir(world, structureBox, 5, 0 - l, 7 + l, 6, 0 - l, 9 + l);
            }

            this.fillAir(world, structureBox, 1, -3, 12, 10, -1, 13);
            this.fillAir(world, structureBox, 1, -3, 1, 3, -1, 13);
            this.fillAir(world, structureBox, 1, -3, 1, 9, -1, 5);

            for (int m = 1; m <= 13; m += 2) {
                this.fill(world, structureBox, 1, -3, m, 1, -2, m, false, random, COBBLESTONE_PICKER);
            }

            for (int n = 2; n <= 12; n += 2) {
                this.fill(world, structureBox, 1, -1, n, 3, -1, n, false, random, COBBLESTONE_PICKER);
            }

            this.fill(world, structureBox, 2, -2, 1, 5, -2, 1, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 7, -2, 1, 9, -2, 1, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 6, -3, 1, 6, -3, 1, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 6, -1, 1, 6, -1, 1, false, random, COBBLESTONE_PICKER);
            this.setBlockState(
                world,
                Blocks.TRIPWIRE_HOOK.defaultState().set(TripwireHookBlock.FACING, Direction.EAST).set(TripwireHookBlock.ATTACHED, true),
                1,
                -3,
                8,
                structureBox
            );
            this.setBlockState(
                world,
                Blocks.TRIPWIRE_HOOK.defaultState().set(TripwireHookBlock.FACING, Direction.WEST).set(TripwireHookBlock.ATTACHED, true),
                4,
                -3,
                8,
                structureBox
            );
            this.setBlockState(world, Blocks.TRIPWIRE.defaultState().set(TripwireBlock.ATTACHED, true), 2, -3, 8, structureBox);
            this.setBlockState(world, Blocks.TRIPWIRE.defaultState().set(TripwireBlock.ATTACHED, true), 3, -3, 8, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 5, -3, 7, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 5, -3, 6, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 5, -3, 5, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 5, -3, 4, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 5, -3, 3, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 5, -3, 2, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 5, -3, 1, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 4, -3, 1, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 3, -3, 1, structureBox);
            if (!this.hasPrimaryTrap) {
                this.hasPrimaryTrap = this.placeDispenserWithLoot(
                    world, structureBox, random, 3, -2, 1, Direction.NORTH, BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER
                );
            }

            this.setBlockState(world, Blocks.VINE.defaultState().set(VineBlock.SOUTH, true), 3, -2, 2, structureBox);
            this.setBlockState(
                world,
                Blocks.TRIPWIRE_HOOK.defaultState().set(TripwireHookBlock.FACING, Direction.NORTH).set(TripwireHookBlock.ATTACHED, true),
                7,
                -3,
                1,
                structureBox
            );
            this.setBlockState(
                world,
                Blocks.TRIPWIRE_HOOK.defaultState().set(TripwireHookBlock.FACING, Direction.SOUTH).set(TripwireHookBlock.ATTACHED, true),
                7,
                -3,
                5,
                structureBox
            );
            this.setBlockState(world, Blocks.TRIPWIRE.defaultState().set(TripwireBlock.ATTACHED, true), 7, -3, 2, structureBox);
            this.setBlockState(world, Blocks.TRIPWIRE.defaultState().set(TripwireBlock.ATTACHED, true), 7, -3, 3, structureBox);
            this.setBlockState(world, Blocks.TRIPWIRE.defaultState().set(TripwireBlock.ATTACHED, true), 7, -3, 4, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 8, -3, 6, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 9, -3, 6, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 9, -3, 5, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 9, -3, 4, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 9, -2, 4, structureBox);
            if (!this.hasSecondaryTrap) {
                this.hasSecondaryTrap = this.placeDispenserWithLoot(
                    world, structureBox, random, 9, -2, 3, Direction.WEST, BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER
                );
            }

            this.setBlockState(world, Blocks.VINE.defaultState().set(VineBlock.EAST, true), 8, -1, 3, structureBox);
            this.setBlockState(world, Blocks.VINE.defaultState().set(VineBlock.EAST, true), 8, -2, 3, structureBox);
            if (!this.hasMainChest) {
                this.hasMainChest = this.placeChestWithLoot(world, structureBox, random, 8, -3, 3, BuiltInLootTables.JUNGLE_TEMPLE);
            }

            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 9, -3, 2, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 8, -3, 1, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 4, -3, 5, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 5, -2, 5, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 5, -1, 5, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 6, -3, 5, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 7, -2, 5, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 7, -1, 5, structureBox);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 8, -3, 5, structureBox);
            this.fill(world, structureBox, 9, -1, 1, 9, -1, 5, false, random, COBBLESTONE_PICKER);
            this.fillAir(world, structureBox, 8, -3, 8, 10, -1, 10);
            this.setBlockState(world, Blocks.STONE_BRICKS.getStateFromMetadata(StonebrickBlock.CHISELED_ID), 8, -2, 11, structureBox);
            this.setBlockState(world, Blocks.STONE_BRICKS.getStateFromMetadata(StonebrickBlock.CHISELED_ID), 9, -2, 11, structureBox);
            this.setBlockState(world, Blocks.STONE_BRICKS.getStateFromMetadata(StonebrickBlock.CHISELED_ID), 10, -2, 11, structureBox);
            BlockState blockState5 = Blocks.LEVER.defaultState().set(LeverBlock.FACING, LeverBlock.Facing.NORTH);
            this.setBlockState(world, blockState5, 8, -2, 12, structureBox);
            this.setBlockState(world, blockState5, 9, -2, 12, structureBox);
            this.setBlockState(world, blockState5, 10, -2, 12, structureBox);
            this.fill(world, structureBox, 8, -3, 8, 8, -3, 10, false, random, COBBLESTONE_PICKER);
            this.fill(world, structureBox, 10, -3, 8, 10, -3, 10, false, random, COBBLESTONE_PICKER);
            this.setBlockState(world, Blocks.MOSSY_COBBLESTONE.defaultState(), 10, -2, 9, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 8, -2, 9, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 8, -2, 10, structureBox);
            this.setBlockState(world, Blocks.REDSTONE_WIRE.defaultState(), 10, -1, 9, structureBox);
            this.setBlockState(world, Blocks.STICKY_PISTON.defaultState().set(PistonBaseBlock.FACING, Direction.UP), 9, -2, 8, structureBox);
            this.setBlockState(world, Blocks.STICKY_PISTON.defaultState().set(PistonBaseBlock.FACING, Direction.WEST), 10, -2, 8, structureBox);
            this.setBlockState(world, Blocks.STICKY_PISTON.defaultState().set(PistonBaseBlock.FACING, Direction.WEST), 10, -1, 8, structureBox);
            this.setBlockState(world, Blocks.REPEATER.defaultState().set(RepeaterBlock.FACING, Direction.NORTH), 10, -2, 10, structureBox);
            if (!this.hasHiddenChest) {
                this.hasHiddenChest = this.placeChestWithLoot(world, structureBox, random, 9, -3, 10, BuiltInLootTables.JUNGLE_TEMPLE);
            }

            return true;
        }

        static class CobblestonePicker extends StructurePiece.BlockPicker {
            private CobblestonePicker() {
            }

            @Override
            public void pick(Random random, int i, int j, int k, boolean bl) {
                if (random.nextFloat() < 0.4F) {
                    this.state = Blocks.COBBLESTONE.defaultState();
                } else {
                    this.state = Blocks.MOSSY_COBBLESTONE.defaultState();
                }
            }
        }
    }

    abstract static class ScatteredStructurePiece extends StructurePiece {
        protected int width;
        protected int height;
        protected int depth;
        protected int hPos = -1;

        public ScatteredStructurePiece() {
        }

        protected ScatteredStructurePiece(Random random, int i, int j, int k, int l, int m, int n) {
            super(0);
            this.width = l;
            this.height = m;
            this.depth = n;
            this.setFacing(Direction.Plane.HORIZONTAL.pick(random));
            if (this.getFacing().getAxis() == Direction.Axis.Z) {
                this.bounds = new StructureBox(i, j, k, i + l - 1, j + m - 1, k + n - 1);
            } else {
                this.bounds = new StructureBox(i, j, k, i + n - 1, j + m - 1, k + l - 1);
            }
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            nbtCompound.putInt("Width", this.width);
            nbtCompound.putInt("Height", this.height);
            nbtCompound.putInt("Depth", this.depth);
            nbtCompound.putInt("HPos", this.hPos);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            this.width = nbtCompound.getInt("Width");
            this.height = nbtCompound.getInt("Height");
            this.depth = nbtCompound.getInt("Depth");
            this.hPos = nbtCompound.getInt("HPos");
        }

        protected boolean updateHPos(World world, StructureBox structureBox, int i) {
            if (this.hPos >= 0) {
                return true;
            }

            int j = 0;
            int k = 0;
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int l = this.bounds.minZ; l <= this.bounds.maxZ; l++) {
                for (int m = this.bounds.minX; m <= this.bounds.maxX; m++) {
                    mutable.set(m, 64, l);
                    if (structureBox.contains(mutable)) {
                        j += Math.max(world.getSurfaceHeight(mutable).getY(), world.dimension.getMinSpawnY());
                        k++;
                    }
                }
            }

            if (k == 0) {
                return false;
            }

            this.hPos = j / k;
            this.bounds.move(0, this.hPos - this.bounds.minY + i, 0);
            return true;
        }
    }

    public static class WitchHut extends TemplePieces.ScatteredStructurePiece {
        private boolean hasWitch;

        public WitchHut() {
        }

        public WitchHut(Random random, int i, int j) {
            super(random, i, 64, j, 7, 7, 9);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Witch", this.hasWitch);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.hasWitch = nbtCompound.getBoolean("Witch");
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (!this.updateHPos(world, structureBox, 0)) {
                return false;
            }

            this.fillWithOutline(
                world,
                structureBox,
                1,
                1,
                1,
                5,
                1,
                7,
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                1,
                4,
                2,
                5,
                4,
                7,
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                2,
                1,
                0,
                4,
                1,
                0,
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                2,
                2,
                2,
                3,
                3,
                2,
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                1,
                2,
                3,
                1,
                3,
                6,
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                5,
                2,
                3,
                5,
                3,
                6,
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                2,
                2,
                7,
                4,
                3,
                7,
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                Blocks.PLANKS.getStateFromMetadata(PlanksBlock.Variant.SPRUCE.getId()),
                false
            );
            this.fillWithOutline(world, structureBox, 1, 0, 2, 1, 3, 2, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 0, 2, 5, 3, 2, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 7, 1, 3, 7, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 0, 7, 5, 3, 7, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 2, 3, 2, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 3, 3, 7, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 3, 4, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 5, 3, 4, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 5, 3, 5, structureBox);
            this.setBlockState(
                world, Blocks.FLOWER_POT.defaultState().set(FlowerPotBlock.CONTENTS, FlowerPotBlock.Contents.MUSHROOM_RED), 1, 3, 5, structureBox
            );
            this.setBlockState(world, Blocks.CRAFTING_TABLE.defaultState(), 3, 2, 6, structureBox);
            this.setBlockState(world, Blocks.CAULDRON.defaultState(), 4, 2, 6, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 2, 1, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 5, 2, 1, structureBox);
            BlockState blockState = Blocks.SPRUCE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH);
            BlockState blockState2 = Blocks.SPRUCE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.EAST);
            BlockState blockState3 = Blocks.SPRUCE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST);
            BlockState blockState4 = Blocks.SPRUCE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH);
            this.fillWithOutline(world, structureBox, 0, 4, 1, 6, 4, 1, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 4, 2, 0, 4, 7, blockState2, blockState2, false);
            this.fillWithOutline(world, structureBox, 6, 4, 2, 6, 4, 7, blockState3, blockState3, false);
            this.fillWithOutline(world, structureBox, 0, 4, 8, 6, 4, 8, blockState4, blockState4, false);

            for (int i = 2; i <= 7; i += 5) {
                for (int j = 1; j <= 5; j += 4) {
                    this.fillColumnDown(world, Blocks.LOG.defaultState(), j, -1, i, structureBox);
                }
            }

            if (!this.hasWitch) {
                int k = this.transformX(2, 5);
                int l = this.transformY(2);
                int m = this.transformZ(2, 5);
                if (structureBox.contains(new BlockPos(k, l, m))) {
                    this.hasWitch = true;
                    WitchEntity witchEntity = new WitchEntity(world);
                    witchEntity.setPersistent();
                    witchEntity.setPositionAndAngles(k + 0.5, l, m + 0.5, 0.0F, 0.0F);
                    witchEntity.initialize(world.getLocalDifficulty(new BlockPos(k, l, m)), null);
                    world.addEntity(witchEntity);
                }
            }

            return true;
        }
    }
}

