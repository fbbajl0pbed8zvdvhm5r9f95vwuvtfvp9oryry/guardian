package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.AbstractLogBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.GlassPaneBlock;
import net.minecraft.block.IronBarsBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.WheatBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.monster.ZombieVillagerEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.DesertBiome;
import net.minecraft.world.biome.SavannaBiome;
import net.minecraft.world.biome.TaigaBiome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;

public class VillagePieces {
    public static void register() {
        StructureRegistry.registerPiece(VillagePieces.LibrarianHouse.class, "ViBH");
        StructureRegistry.registerPiece(VillagePieces.DoubleFarm.class, "ViDF");
        StructureRegistry.registerPiece(VillagePieces.Farm.class, "ViF");
        StructureRegistry.registerPiece(VillagePieces.LampPost.class, "ViL");
        StructureRegistry.registerPiece(VillagePieces.ButcherHouse.class, "ViPH");
        StructureRegistry.registerPiece(VillagePieces.SmallHouse.class, "ViSH");
        StructureRegistry.registerPiece(VillagePieces.FarmerHouse.class, "ViSmH");
        StructureRegistry.registerPiece(VillagePieces.PriestHouse.class, "ViST");
        StructureRegistry.registerPiece(VillagePieces.BlacksmithHouse.class, "ViS");
        StructureRegistry.registerPiece(VillagePieces.Start.class, "ViStart");
        StructureRegistry.registerPiece(VillagePieces.Road.class, "ViSR");
        StructureRegistry.registerPiece(VillagePieces.LargeHouse.class, "ViTRH");
        StructureRegistry.registerPiece(VillagePieces.Well.class, "ViW");
    }

    public static List<VillagePieces.VillagePieceWeight> getPieceWeights(Random random, int i) {
        List<VillagePieces.VillagePieceWeight> list = Lists.newArrayList();
        list.add(new VillagePieces.VillagePieceWeight(VillagePieces.SmallHouse.class, 4, MathHelper.nextInt(random, 2 + i, 4 + i * 2)));
        list.add(new VillagePieces.VillagePieceWeight(VillagePieces.PriestHouse.class, 20, MathHelper.nextInt(random, 0 + i, 1 + i)));
        list.add(new VillagePieces.VillagePieceWeight(VillagePieces.LibrarianHouse.class, 20, MathHelper.nextInt(random, 0 + i, 2 + i)));
        list.add(new VillagePieces.VillagePieceWeight(VillagePieces.FarmerHouse.class, 3, MathHelper.nextInt(random, 2 + i, 5 + i * 3)));
        list.add(new VillagePieces.VillagePieceWeight(VillagePieces.ButcherHouse.class, 15, MathHelper.nextInt(random, 0 + i, 2 + i)));
        list.add(new VillagePieces.VillagePieceWeight(VillagePieces.DoubleFarm.class, 3, MathHelper.nextInt(random, 1 + i, 4 + i)));
        list.add(new VillagePieces.VillagePieceWeight(VillagePieces.Farm.class, 3, MathHelper.nextInt(random, 2 + i, 4 + i * 2)));
        list.add(new VillagePieces.VillagePieceWeight(VillagePieces.BlacksmithHouse.class, 15, MathHelper.nextInt(random, 0, 1 + i)));
        list.add(new VillagePieces.VillagePieceWeight(VillagePieces.LargeHouse.class, 8, MathHelper.nextInt(random, 0 + i, 3 + i * 2)));
        Iterator<VillagePieces.VillagePieceWeight> iterator = list.iterator();

        while (iterator.hasNext()) {
            if (iterator.next().maxAmount == 0) {
                iterator.remove();
            }
        }

        return list;
    }

    private static int updateTotalWeight(List<VillagePieces.VillagePieceWeight> list) {
        boolean bl = false;
        int i = 0;

        for (VillagePieces.VillagePieceWeight villagePieceWeight : list) {
            if (villagePieceWeight.maxAmount > 0 && villagePieceWeight.amountGenerated < villagePieceWeight.maxAmount) {
                bl = true;
            }

            i += villagePieceWeight.weight;
        }

        return bl ? i : -1;
    }

    private static VillagePieces.VillagePiece createBuildingPiece(
        VillagePieces.Start start,
        VillagePieces.VillagePieceWeight villagePieceWeight,
        List<StructurePiece> list,
        Random random,
        int i,
        int j,
        int k,
        Direction direction,
        int l
    ) {
        Class<? extends VillagePieces.VillagePiece> class_ = villagePieceWeight.type;
        VillagePieces.VillagePiece villagePiece = null;
        if (class_ == VillagePieces.SmallHouse.class) {
            villagePiece = VillagePieces.SmallHouse.of(start, list, random, i, j, k, direction, l);
        } else if (class_ == VillagePieces.PriestHouse.class) {
            villagePiece = VillagePieces.PriestHouse.of(start, list, random, i, j, k, direction, l);
        } else if (class_ == VillagePieces.LibrarianHouse.class) {
            villagePiece = VillagePieces.LibrarianHouse.of(start, list, random, i, j, k, direction, l);
        } else if (class_ == VillagePieces.FarmerHouse.class) {
            villagePiece = VillagePieces.FarmerHouse.of(start, list, random, i, j, k, direction, l);
        } else if (class_ == VillagePieces.ButcherHouse.class) {
            villagePiece = VillagePieces.ButcherHouse.of(start, list, random, i, j, k, direction, l);
        } else if (class_ == VillagePieces.DoubleFarm.class) {
            villagePiece = VillagePieces.DoubleFarm.of(start, list, random, i, j, k, direction, l);
        } else if (class_ == VillagePieces.Farm.class) {
            villagePiece = VillagePieces.Farm.create(start, list, random, i, j, k, direction, l);
        } else if (class_ == VillagePieces.BlacksmithHouse.class) {
            villagePiece = VillagePieces.BlacksmithHouse.of(start, list, random, i, j, k, direction, l);
        } else if (class_ == VillagePieces.LargeHouse.class) {
            villagePiece = VillagePieces.LargeHouse.of(start, list, random, i, j, k, direction, l);
        }

        return villagePiece;
    }

    private static VillagePieces.VillagePiece generateNextBuildingPiece(
        VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
    ) {
        int m = updateTotalWeight(start.weights);
        if (m <= 0) {
            return null;
        }

        int n = 0;

        while (n < 5) {
            n++;
            int o = random.nextInt(m);

            for (VillagePieces.VillagePieceWeight villagePieceWeight : start.weights) {
                o -= villagePieceWeight.weight;
                if (o < 0) {
                    if (!villagePieceWeight.isValid(l) || villagePieceWeight == start.previous && start.weights.size() > 1) {
                        break;
                    }

                    VillagePieces.VillagePiece villagePiece = createBuildingPiece(start, villagePieceWeight, list, random, i, j, k, direction, l);
                    if (villagePiece != null) {
                        villagePieceWeight.amountGenerated++;
                        start.previous = villagePieceWeight;
                        if (!villagePieceWeight.isValid()) {
                            start.weights.remove(villagePieceWeight);
                        }

                        return villagePiece;
                    }
                }
            }
        }

        StructureBox structureBox = VillagePieces.LampPost.findSize(start, list, random, i, j, k, direction);
        return structureBox != null ? new VillagePieces.LampPost(start, l, random, structureBox, direction) : null;
    }

    private static StructurePiece generateBuildingPiece(
        VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
    ) {
        if (l > 50) {
            return null;
        }

        if (Math.abs(i - start.getBounds().minX) <= 112 && Math.abs(k - start.getBounds().minZ) <= 112) {
            StructurePiece structurePiece = generateNextBuildingPiece(start, list, random, i, j, k, direction, l + 1);
            if (structurePiece != null) {
                list.add(structurePiece);
                start.buildingPieces.add(structurePiece);
                return structurePiece;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private static StructurePiece generateRoadPiece(
        VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
    ) {
        if (l > 3 + start.size) {
            return null;
        }

        if (Math.abs(i - start.getBounds().minX) <= 112 && Math.abs(k - start.getBounds().minZ) <= 112) {
            StructureBox structureBox = VillagePieces.Road.findSize(start, list, random, i, j, k, direction);
            if (structureBox != null && structureBox.minY > 10) {
                StructurePiece structurePiece = new VillagePieces.Road(start, l, random, structureBox, direction);
                list.add(structurePiece);
                start.roadPieces.add(structurePiece);
                return structurePiece;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public static class BlacksmithHouse extends VillagePieces.VillagePiece {
        private boolean hasChest;

        public BlacksmithHouse() {
        }

        public BlacksmithHouse(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
        }

        public static VillagePieces.BlacksmithHouse of(
            VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
        ) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 10, 6, 7, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new VillagePieces.BlacksmithHouse(start, l, random, structureBox, direction)
                : null;
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Chest", this.hasChest);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.hasChest = nbtCompound.getBoolean("Chest");
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 6 - 1, 0);
            }

            BlockState blockState = Blocks.COBBLESTONE.defaultState();
            BlockState blockState2 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH));
            BlockState blockState3 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST));
            BlockState blockState4 = this.getBlockForVariant(Blocks.OAK_PLANKS.defaultState());
            BlockState blockState5 = this.getBlockForVariant(Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH));
            BlockState blockState6 = this.getBlockForVariant(Blocks.OAK_LOG.defaultState());
            BlockState blockState7 = this.getBlockForVariant(Blocks.FENCE.defaultState());
            this.fillWithOutline(world, structureBox, 0, 1, 0, 9, 4, 6, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 9, 0, 6, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 4, 0, 9, 4, 6, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 9, 5, 6, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 5, 1, 8, 5, 5, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 2, 3, 0, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 4, 0, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 3, 1, 0, 3, 4, 0, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 0, 1, 6, 0, 4, 6, blockState6, blockState6, false);
            this.setBlockState(world, blockState4, 3, 3, 1, structureBox);
            this.fillWithOutline(world, structureBox, 3, 1, 2, 3, 3, 2, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 4, 1, 3, 5, 3, 3, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 3, 5, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 1, 1, 6, 5, 3, 6, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 5, 1, 0, 5, 3, 0, blockState7, blockState7, false);
            this.fillWithOutline(world, structureBox, 9, 1, 0, 9, 3, 0, blockState7, blockState7, false);
            this.fillWithOutline(world, structureBox, 6, 1, 4, 9, 4, 6, blockState, blockState, false);
            this.setBlockState(world, Blocks.FLOWING_LAVA.defaultState(), 7, 1, 5, structureBox);
            this.setBlockState(world, Blocks.FLOWING_LAVA.defaultState(), 8, 1, 5, structureBox);
            this.setBlockState(world, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.NORTH, true).set(IronBarsBlock.SOUTH, true), 9, 2, 5, structureBox);
            this.setBlockState(world, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.NORTH, true), 9, 2, 4, structureBox);
            this.fillWithOutline(world, structureBox, 7, 2, 4, 8, 2, 5, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.setBlockState(world, blockState, 6, 1, 3, structureBox);
            this.setBlockState(world, Blocks.FURNACE.defaultState().set(FurnaceBlock.FACING, Direction.SOUTH), 6, 2, 3, structureBox);
            this.setBlockState(world, Blocks.FURNACE.defaultState().set(FurnaceBlock.FACING, Direction.SOUTH), 6, 3, 3, structureBox);
            this.setBlockState(world, Blocks.STONE_SLAB.defaultState().set(SlabBlock.HALF, SlabBlock.Half.f_2858758), 8, 1, 1, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 2, 2, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 4, 2, 6, structureBox);
            this.setBlockState(world, blockState7, 2, 1, 4, structureBox);
            this.setBlockState(world, Blocks.OAK_PRESSURE_PLATE.defaultState(), 2, 2, 4, structureBox);
            this.setBlockState(world, blockState4, 1, 1, 5, structureBox);
            this.setBlockState(world, blockState2, 2, 1, 5, structureBox);
            this.setBlockState(world, blockState3, 1, 1, 4, structureBox);
            if (!this.hasChest && structureBox.contains(new BlockPos(this.transformX(5, 5), this.transformY(1), this.transformZ(5, 5)))) {
                this.hasChest = true;
                this.placeChestWithLoot(world, structureBox, random, 5, 1, 5, BuiltInLootTables.VILLAGE_BLACKSMITH);
            }

            for (int i = 6; i <= 8; i++) {
                if (this.getBlockState(world, i, 0, -1, structureBox).isAir() && !this.getBlockState(world, i, -1, -1, structureBox).isAir()) {
                    this.setBlockState(world, blockState5, i, 0, -1, structureBox);
                    if (this.getBlockState(world, i, -1, -1, structureBox).getBlock() == Blocks.GRASS_PATH) {
                        this.setBlockState(world, Blocks.GRASS_BLOCK.defaultState(), i, -1, -1, structureBox);
                    }
                }
            }

            for (int j = 0; j < 7; j++) {
                for (int k = 0; k < 10; k++) {
                    this.fillAirColumnUp(world, k, 6, j, structureBox);
                    this.fillColumnDown(world, blockState, k, -1, j, structureBox);
                }
            }

            this.spawnVillagers(world, structureBox, 7, 1, 1, 1);
            return true;
        }

        @Override
        protected int getVillagerProfession(int i, int j) {
            return 3;
        }
    }

    public static class ButcherHouse extends VillagePieces.VillagePiece {
        public ButcherHouse() {
        }

        public ButcherHouse(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
        }

        public static VillagePieces.ButcherHouse of(
            VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
        ) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 9, 7, 11, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new VillagePieces.ButcherHouse(start, l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 7 - 1, 0);
            }

            BlockState blockState = this.getBlockForVariant(Blocks.COBBLESTONE.defaultState());
            BlockState blockState2 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH));
            BlockState blockState3 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH));
            BlockState blockState4 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST));
            BlockState blockState5 = this.getBlockForVariant(Blocks.OAK_PLANKS.defaultState());
            BlockState blockState6 = this.getBlockForVariant(Blocks.OAK_LOG.defaultState());
            BlockState blockState7 = this.getBlockForVariant(Blocks.FENCE.defaultState());
            this.fillWithOutline(world, structureBox, 1, 1, 1, 7, 4, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 1, 6, 8, 4, 10, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 0, 6, 8, 0, 10, Blocks.DIRT.defaultState(), Blocks.DIRT.defaultState(), false);
            this.setBlockState(world, blockState, 6, 0, 6, structureBox);
            BlockState blockState8 = blockState7.set(FenceBlock.NORTH, true).set(FenceBlock.SOUTH, true);
            BlockState blockState9 = blockState7.set(FenceBlock.WEST, true).set(FenceBlock.EAST, true);
            this.fillWithOutline(world, structureBox, 2, 1, 6, 2, 1, 9, blockState8, blockState8, false);
            this.setBlockState(world, blockState7.set(FenceBlock.SOUTH, true).set(FenceBlock.EAST, true), 2, 1, 10, structureBox);
            this.fillWithOutline(world, structureBox, 8, 1, 6, 8, 1, 9, blockState8, blockState8, false);
            this.setBlockState(world, blockState7.set(FenceBlock.SOUTH, true).set(FenceBlock.WEST, true), 8, 1, 10, structureBox);
            this.fillWithOutline(world, structureBox, 3, 1, 10, 7, 1, 10, blockState9, blockState9, false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 7, 0, 4, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 0, 3, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 8, 0, 0, 8, 3, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 7, 1, 0, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 0, 5, 7, 1, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 7, 3, 0, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 1, 2, 5, 7, 3, 5, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 0, 4, 1, 8, 4, 1, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 0, 4, 4, 8, 4, 4, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 0, 5, 2, 8, 5, 3, blockState5, blockState5, false);
            this.setBlockState(world, blockState5, 0, 4, 2, structureBox);
            this.setBlockState(world, blockState5, 0, 4, 3, structureBox);
            this.setBlockState(world, blockState5, 8, 4, 2, structureBox);
            this.setBlockState(world, blockState5, 8, 4, 3, structureBox);
            BlockState blockState10 = blockState2;
            BlockState blockState11 = blockState3;
            BlockState blockState12 = blockState4;

            for (int i = -1; i <= 2; i++) {
                for (int j = 0; j <= 8; j++) {
                    this.setBlockState(world, blockState10, j, 4 + i, i, structureBox);
                    this.setBlockState(world, blockState11, j, 4 + i, 5 - i, structureBox);
                }
            }

            this.setBlockState(world, blockState6, 0, 2, 1, structureBox);
            this.setBlockState(world, blockState6, 0, 2, 4, structureBox);
            this.setBlockState(world, blockState6, 8, 2, 1, structureBox);
            this.setBlockState(world, blockState6, 8, 2, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 2, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 2, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 3, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 5, 2, 0, structureBox);
            this.setBlockState(world, blockState7, 2, 1, 3, structureBox);
            this.setBlockState(world, Blocks.OAK_PRESSURE_PLATE.defaultState(), 2, 2, 3, structureBox);
            this.setBlockState(world, blockState5, 1, 1, 4, structureBox);
            this.setBlockState(world, blockState10, 2, 1, 4, structureBox);
            this.setBlockState(world, blockState12, 1, 1, 3, structureBox);
            BlockState blockState13 = Blocks.STONE_SLAB.defaultState().set(SlabBlock.HALF, SlabBlock.Half.f_2858758);
            this.fillWithOutline(world, structureBox, 5, 0, 1, 7, 0, 3, blockState13, blockState13, false);
            this.setBlockState(world, blockState13, 6, 1, 1, structureBox);
            this.setBlockState(world, blockState13, 6, 1, 2, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 2, 0, structureBox);
            this.placeTorchIfNotZombie(world, Direction.NORTH, 2, 3, 1, structureBox);
            this.placeDoorIfNotZombie(world, structureBox, random, 2, 1, 0, Direction.NORTH);
            if (this.getBlockState(world, 2, 0, -1, structureBox).isAir() && !this.getBlockState(world, 2, -1, -1, structureBox).isAir()) {
                this.setBlockState(world, blockState10, 2, 0, -1, structureBox);
                if (this.getBlockState(world, 2, -1, -1, structureBox).getBlock() == Blocks.GRASS_PATH) {
                    this.setBlockState(world, Blocks.GRASS_BLOCK.defaultState(), 2, -1, -1, structureBox);
                }
            }

            this.setBlockState(world, Blocks.AIR.defaultState(), 6, 1, 5, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 6, 2, 5, structureBox);
            this.placeTorchIfNotZombie(world, Direction.SOUTH, 6, 3, 4, structureBox);
            this.placeDoorIfNotZombie(world, structureBox, random, 6, 1, 5, Direction.SOUTH);

            for (int k = 0; k < 5; k++) {
                for (int l = 0; l < 9; l++) {
                    this.fillAirColumnUp(world, l, 7, k, structureBox);
                    this.fillColumnDown(world, blockState, l, -1, k, structureBox);
                }
            }

            this.spawnVillagers(world, structureBox, 4, 1, 2, 2);
            return true;
        }

        @Override
        protected int getVillagerProfession(int i, int j) {
            return i == 0 ? 4 : super.getVillagerProfession(i, j);
        }
    }

    public static class DoubleFarm extends VillagePieces.VillagePiece {
        private BlockState crop1;
        private BlockState crop2;
        private BlockState crop3;
        private BlockState crop4;

        public DoubleFarm() {
        }

        public DoubleFarm(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
            this.crop1 = VillagePieces.Farm.pickCrop(random);
            this.crop2 = VillagePieces.Farm.pickCrop(random);
            this.crop3 = VillagePieces.Farm.pickCrop(random);
            this.crop4 = VillagePieces.Farm.pickCrop(random);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.put("CA", NbtUtils.writeBlockState(new NbtCompound(), this.crop1));
            nbtCompound.put("CB", NbtUtils.writeBlockState(new NbtCompound(), this.crop2));
            nbtCompound.put("CC", NbtUtils.writeBlockState(new NbtCompound(), this.crop3));
            nbtCompound.put("CD", NbtUtils.writeBlockState(new NbtCompound(), this.crop4));
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.crop1 = NbtUtils.readBlockState(nbtCompound.getCompound("CA"));
            this.crop2 = NbtUtils.readBlockState(nbtCompound.getCompound("CB"));
            this.crop3 = NbtUtils.readBlockState(nbtCompound.getCompound("CC"));
            this.crop4 = NbtUtils.readBlockState(nbtCompound.getCompound("CD"));
            if (!(this.crop1.getBlock() instanceof WheatBlock)) {
                this.crop1 = Blocks.WHEAT.defaultState();
            }

            if (!(this.crop2.getBlock() instanceof WheatBlock)) {
                this.crop2 = Blocks.CARROTS.defaultState();
            }

            if (!(this.crop3.getBlock() instanceof WheatBlock)) {
                this.crop3 = Blocks.POTATOES.defaultState();
            }

            if (!(this.crop4.getBlock() instanceof WheatBlock)) {
                this.crop4 = Blocks.BEETROOTS.defaultState();
            }
        }

        public static VillagePieces.DoubleFarm of(
            VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
        ) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 13, 4, 9, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new VillagePieces.DoubleFarm(start, l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 4 - 1, 0);
            }

            BlockState blockState = this.getBlockForVariant(Blocks.OAK_LOG.defaultState());
            this.fillWithOutline(world, structureBox, 0, 1, 0, 12, 4, 8, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 2, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 0, 1, 5, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 7, 0, 1, 8, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 10, 0, 1, 11, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 0, 0, 8, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 6, 0, 0, 6, 0, 8, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 12, 0, 0, 12, 0, 8, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 11, 0, 0, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 0, 8, 11, 0, 8, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 3, 0, 1, 3, 0, 7, Blocks.WATER.defaultState(), Blocks.WATER.defaultState(), false);
            this.fillWithOutline(world, structureBox, 9, 0, 1, 9, 0, 7, Blocks.WATER.defaultState(), Blocks.WATER.defaultState(), false);

            for (int i = 1; i <= 7; i++) {
                WheatBlock wheatBlock = (WheatBlock)this.crop1.getBlock();
                int j = wheatBlock.getMaxAge();
                int k = j / 3;
                this.setBlockState(world, this.crop1.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, k, j)), 1, 1, i, structureBox);
                this.setBlockState(world, this.crop1.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, k, j)), 2, 1, i, structureBox);
                wheatBlock = (WheatBlock)this.crop2.getBlock();
                int l = wheatBlock.getMaxAge();
                int m = l / 3;
                this.setBlockState(world, this.crop2.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, m, l)), 4, 1, i, structureBox);
                this.setBlockState(world, this.crop2.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, m, l)), 5, 1, i, structureBox);
                wheatBlock = (WheatBlock)this.crop3.getBlock();
                int n = wheatBlock.getMaxAge();
                int o = n / 3;
                this.setBlockState(world, this.crop3.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, o, n)), 7, 1, i, structureBox);
                this.setBlockState(world, this.crop3.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, o, n)), 8, 1, i, structureBox);
                wheatBlock = (WheatBlock)this.crop4.getBlock();
                int p = wheatBlock.getMaxAge();
                int q = p / 3;
                this.setBlockState(world, this.crop4.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, q, p)), 10, 1, i, structureBox);
                this.setBlockState(world, this.crop4.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, q, p)), 11, 1, i, structureBox);
            }

            for (int r = 0; r < 9; r++) {
                for (int s = 0; s < 13; s++) {
                    this.fillAirColumnUp(world, s, 4, r, structureBox);
                    this.fillColumnDown(world, Blocks.DIRT.defaultState(), s, -1, r, structureBox);
                }
            }

            return true;
        }
    }

    public static class Farm extends VillagePieces.VillagePiece {
        private BlockState crop1;
        private BlockState crop2;

        public Farm() {
        }

        public Farm(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
            this.crop1 = pickCrop(random);
            this.crop2 = pickCrop(random);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.put("CA", NbtUtils.writeBlockState(new NbtCompound(), this.crop1));
            nbtCompound.put("CB", NbtUtils.writeBlockState(new NbtCompound(), this.crop2));
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.crop1 = NbtUtils.readBlockState(nbtCompound.getCompound("CA"));
            this.crop2 = NbtUtils.readBlockState(nbtCompound.getCompound("CB"));
        }

        private static BlockState pickCrop(Random random) {
            switch (random.nextInt(10)) {
                case 0:
                case 1:
                    return Blocks.CARROTS.defaultState();
                case 2:
                case 3:
                    return Blocks.POTATOES.defaultState();
                case 4:
                    return Blocks.BEETROOTS.defaultState();
                default:
                    return Blocks.WHEAT.defaultState();
            }
        }

        public static VillagePieces.Farm create(
            VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
        ) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 7, 4, 9, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new VillagePieces.Farm(start, l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 4 - 1, 0);
            }

            BlockState blockState = this.getBlockForVariant(Blocks.OAK_LOG.defaultState());
            this.fillWithOutline(world, structureBox, 0, 1, 0, 6, 4, 8, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 2, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 0, 1, 5, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 0, 0, 8, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 6, 0, 0, 6, 0, 8, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 5, 0, 0, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 0, 8, 5, 0, 8, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 3, 0, 1, 3, 0, 7, Blocks.WATER.defaultState(), Blocks.WATER.defaultState(), false);

            for (int i = 1; i <= 7; i++) {
                WheatBlock wheatBlock = (WheatBlock)this.crop1.getBlock();
                int j = wheatBlock.getMaxAge();
                int k = j / 3;
                this.setBlockState(world, this.crop1.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, k, j)), 1, 1, i, structureBox);
                this.setBlockState(world, this.crop1.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, k, j)), 2, 1, i, structureBox);
                wheatBlock = (WheatBlock)this.crop2.getBlock();
                int l = wheatBlock.getMaxAge();
                int m = l / 3;
                this.setBlockState(world, this.crop2.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, m, l)), 4, 1, i, structureBox);
                this.setBlockState(world, this.crop2.set(wheatBlock.getAgeProperty(), MathHelper.nextInt(random, m, l)), 5, 1, i, structureBox);
            }

            for (int n = 0; n < 9; n++) {
                for (int o = 0; o < 7; o++) {
                    this.fillAirColumnUp(world, o, 4, n, structureBox);
                    this.fillColumnDown(world, Blocks.DIRT.defaultState(), o, -1, n, structureBox);
                }
            }

            return true;
        }
    }

    public static class FarmerHouse extends VillagePieces.VillagePiece {
        private boolean lowCeiling;
        private int tablePosition;

        public FarmerHouse() {
        }

        public FarmerHouse(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
            this.lowCeiling = random.nextBoolean();
            this.tablePosition = random.nextInt(3);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putInt("T", this.tablePosition);
            nbtCompound.putBoolean("C", this.lowCeiling);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.tablePosition = nbtCompound.getInt("T");
            this.lowCeiling = nbtCompound.getBoolean("C");
        }

        public static VillagePieces.FarmerHouse of(
            VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
        ) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 4, 6, 5, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new VillagePieces.FarmerHouse(start, l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 6 - 1, 0);
            }

            BlockState blockState = this.getBlockForVariant(Blocks.COBBLESTONE.defaultState());
            BlockState blockState2 = this.getBlockForVariant(Blocks.OAK_PLANKS.defaultState());
            BlockState blockState3 = this.getBlockForVariant(Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH));
            BlockState blockState4 = this.getBlockForVariant(Blocks.OAK_LOG.defaultState());
            BlockState blockState5 = this.getBlockForVariant(Blocks.FENCE.defaultState());
            this.fillWithOutline(world, structureBox, 1, 1, 1, 3, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 3, 0, 4, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 2, 0, 3, Blocks.DIRT.defaultState(), Blocks.DIRT.defaultState(), false);
            if (this.lowCeiling) {
                this.fillWithOutline(world, structureBox, 1, 4, 1, 2, 4, 3, blockState4, blockState4, false);
            } else {
                this.fillWithOutline(world, structureBox, 1, 5, 1, 2, 5, 3, blockState4, blockState4, false);
            }

            this.setBlockState(world, blockState4, 1, 4, 0, structureBox);
            this.setBlockState(world, blockState4, 2, 4, 0, structureBox);
            this.setBlockState(world, blockState4, 1, 4, 4, structureBox);
            this.setBlockState(world, blockState4, 2, 4, 4, structureBox);
            this.setBlockState(world, blockState4, 0, 4, 1, structureBox);
            this.setBlockState(world, blockState4, 0, 4, 2, structureBox);
            this.setBlockState(world, blockState4, 0, 4, 3, structureBox);
            this.setBlockState(world, blockState4, 3, 4, 1, structureBox);
            this.setBlockState(world, blockState4, 3, 4, 2, structureBox);
            this.setBlockState(world, blockState4, 3, 4, 3, structureBox);
            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 3, 0, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 3, 1, 0, 3, 3, 0, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 0, 1, 4, 0, 3, 4, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 3, 1, 4, 3, 3, 4, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 3, 3, blockState2, blockState2, false);
            this.fillWithOutline(world, structureBox, 3, 1, 1, 3, 3, 3, blockState2, blockState2, false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 2, 3, 0, blockState2, blockState2, false);
            this.fillWithOutline(world, structureBox, 1, 1, 4, 2, 3, 4, blockState2, blockState2, false);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 3, 2, 2, structureBox);
            if (this.tablePosition > 0) {
                this.setBlockState(
                    world,
                    blockState5.set(FenceBlock.NORTH, true).set(this.tablePosition == 1 ? FenceBlock.WEST : FenceBlock.EAST, true),
                    this.tablePosition,
                    1,
                    3,
                    structureBox
                );
                this.setBlockState(world, Blocks.OAK_PRESSURE_PLATE.defaultState(), this.tablePosition, 2, 3, structureBox);
            }

            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 2, 0, structureBox);
            this.placeDoorIfNotZombie(world, structureBox, random, 1, 1, 0, Direction.NORTH);
            if (this.getBlockState(world, 1, 0, -1, structureBox).isAir() && !this.getBlockState(world, 1, -1, -1, structureBox).isAir()) {
                this.setBlockState(world, blockState3, 1, 0, -1, structureBox);
                if (this.getBlockState(world, 1, -1, -1, structureBox).getBlock() == Blocks.GRASS_PATH) {
                    this.setBlockState(world, Blocks.GRASS_BLOCK.defaultState(), 1, -1, -1, structureBox);
                }
            }

            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 4; j++) {
                    this.fillAirColumnUp(world, j, 6, i, structureBox);
                    this.fillColumnDown(world, blockState, j, -1, i, structureBox);
                }
            }

            this.spawnVillagers(world, structureBox, 1, 1, 2, 1);
            return true;
        }
    }

    public static class LampPost extends VillagePieces.VillagePiece {
        public LampPost() {
        }

        public LampPost(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
        }

        public static StructureBox findSize(VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 3, 4, 2, direction);
            return StructurePiece.getIntersectingPiece(list, structureBox) != null ? null : structureBox;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 4 - 1, 0);
            }

            BlockState blockState = this.getBlockForVariant(Blocks.FENCE.defaultState());
            this.fillWithOutline(world, structureBox, 0, 0, 0, 2, 3, 1, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.setBlockState(world, blockState, 1, 0, 0, structureBox);
            this.setBlockState(world, blockState, 1, 1, 0, structureBox);
            this.setBlockState(world, blockState, 1, 2, 0, structureBox);
            this.setBlockState(world, Blocks.BLACK_WOOL.defaultState(), 1, 3, 0, structureBox);
            this.placeTorchIfNotZombie(world, Direction.EAST, 2, 3, 0, structureBox);
            this.placeTorchIfNotZombie(world, Direction.NORTH, 1, 3, 1, structureBox);
            this.placeTorchIfNotZombie(world, Direction.WEST, 0, 3, 0, structureBox);
            this.placeTorchIfNotZombie(world, Direction.SOUTH, 1, 3, -1, structureBox);
            return true;
        }
    }

    public static class LargeHouse extends VillagePieces.VillagePiece {
        public LargeHouse() {
        }

        public LargeHouse(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
        }

        public static VillagePieces.LargeHouse of(
            VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
        ) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 9, 7, 12, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new VillagePieces.LargeHouse(start, l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 7 - 1, 0);
            }

            BlockState blockState = this.getBlockForVariant(Blocks.COBBLESTONE.defaultState());
            BlockState blockState2 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH));
            BlockState blockState3 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH));
            BlockState blockState4 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.EAST));
            BlockState blockState5 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST));
            BlockState blockState6 = this.getBlockForVariant(Blocks.OAK_PLANKS.defaultState());
            BlockState blockState7 = this.getBlockForVariant(Blocks.OAK_LOG.defaultState());
            this.fillWithOutline(world, structureBox, 1, 1, 1, 7, 4, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 1, 6, 8, 4, 10, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 0, 5, 8, 0, 10, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 7, 0, 4, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 0, 3, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 8, 0, 0, 8, 3, 10, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 7, 2, 0, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 0, 5, 2, 1, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 2, 0, 6, 2, 3, 10, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 3, 0, 10, 7, 3, 10, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 7, 3, 0, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 1, 2, 5, 2, 3, 5, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 0, 4, 1, 8, 4, 1, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 0, 4, 4, 3, 4, 4, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 0, 5, 2, 8, 5, 3, blockState6, blockState6, false);
            this.setBlockState(world, blockState6, 0, 4, 2, structureBox);
            this.setBlockState(world, blockState6, 0, 4, 3, structureBox);
            this.setBlockState(world, blockState6, 8, 4, 2, structureBox);
            this.setBlockState(world, blockState6, 8, 4, 3, structureBox);
            this.setBlockState(world, blockState6, 8, 4, 4, structureBox);
            BlockState blockState8 = blockState2;
            BlockState blockState9 = blockState3;
            BlockState blockState10 = blockState5;
            BlockState blockState11 = blockState4;

            for (int i = -1; i <= 2; i++) {
                for (int j = 0; j <= 8; j++) {
                    this.setBlockState(world, blockState8, j, 4 + i, i, structureBox);
                    if ((i > -1 || j <= 1) && (i > 0 || j <= 3) && (i > 1 || j <= 4 || j >= 6)) {
                        this.setBlockState(world, blockState9, j, 4 + i, 5 - i, structureBox);
                    }
                }
            }

            this.fillWithOutline(world, structureBox, 3, 4, 5, 3, 4, 10, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 7, 4, 2, 7, 4, 10, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 4, 5, 4, 4, 5, 10, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 6, 5, 4, 6, 5, 10, blockState6, blockState6, false);
            this.fillWithOutline(world, structureBox, 5, 6, 3, 5, 6, 10, blockState6, blockState6, false);

            for (int k = 4; k >= 1; k--) {
                this.setBlockState(world, blockState6, k, 2 + k, 7 - k, structureBox);

                for (int l = 8 - k; l <= 10; l++) {
                    this.setBlockState(world, blockState11, k, 2 + k, l, structureBox);
                }
            }

            this.setBlockState(world, blockState6, 6, 6, 3, structureBox);
            this.setBlockState(world, blockState6, 7, 5, 4, structureBox);
            this.setBlockState(world, blockState10, 6, 6, 4, structureBox);

            for (int m = 6; m <= 8; m++) {
                for (int n = 5; n <= 10; n++) {
                    this.setBlockState(world, blockState10, m, 12 - m, n, structureBox);
                }
            }

            this.setBlockState(world, blockState7, 0, 2, 1, structureBox);
            this.setBlockState(world, blockState7, 0, 2, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 3, structureBox);
            this.setBlockState(world, blockState7, 4, 2, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 5, 2, 0, structureBox);
            this.setBlockState(world, blockState7, 6, 2, 0, structureBox);
            this.setBlockState(world, blockState7, 8, 2, 1, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 2, 3, structureBox);
            this.setBlockState(world, blockState7, 8, 2, 4, structureBox);
            this.setBlockState(world, blockState6, 8, 2, 5, structureBox);
            this.setBlockState(world, blockState7, 8, 2, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 2, 7, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 2, 8, structureBox);
            this.setBlockState(world, blockState7, 8, 2, 9, structureBox);
            this.setBlockState(world, blockState7, 2, 2, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 2, 2, 7, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 2, 2, 8, structureBox);
            this.setBlockState(world, blockState7, 2, 2, 9, structureBox);
            this.setBlockState(world, blockState7, 4, 4, 10, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 5, 4, 10, structureBox);
            this.setBlockState(world, blockState7, 6, 4, 10, structureBox);
            this.setBlockState(world, blockState6, 5, 5, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 2, 0, structureBox);
            this.placeTorchIfNotZombie(world, Direction.NORTH, 2, 3, 1, structureBox);
            this.placeDoorIfNotZombie(world, structureBox, random, 2, 1, 0, Direction.NORTH);
            this.fillWithOutline(world, structureBox, 1, 0, -1, 3, 2, -1, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            if (this.getBlockState(world, 2, 0, -1, structureBox).isAir() && !this.getBlockState(world, 2, -1, -1, structureBox).isAir()) {
                this.setBlockState(world, blockState8, 2, 0, -1, structureBox);
                if (this.getBlockState(world, 2, -1, -1, structureBox).getBlock() == Blocks.GRASS_PATH) {
                    this.setBlockState(world, Blocks.GRASS_BLOCK.defaultState(), 2, -1, -1, structureBox);
                }
            }

            for (int o = 0; o < 5; o++) {
                for (int p = 0; p < 9; p++) {
                    this.fillAirColumnUp(world, p, 7, o, structureBox);
                    this.fillColumnDown(world, blockState, p, -1, o, structureBox);
                }
            }

            for (int q = 5; q < 11; q++) {
                for (int r = 2; r < 9; r++) {
                    this.fillAirColumnUp(world, r, 7, q, structureBox);
                    this.fillColumnDown(world, blockState, r, -1, q, structureBox);
                }
            }

            this.spawnVillagers(world, structureBox, 4, 1, 2, 2);
            return true;
        }
    }

    public static class LibrarianHouse extends VillagePieces.VillagePiece {
        public LibrarianHouse() {
        }

        public LibrarianHouse(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
        }

        public static VillagePieces.LibrarianHouse of(
            VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
        ) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 9, 9, 6, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new VillagePieces.LibrarianHouse(start, l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 9 - 1, 0);
            }

            BlockState blockState = this.getBlockForVariant(Blocks.COBBLESTONE.defaultState());
            BlockState blockState2 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH));
            BlockState blockState3 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH));
            BlockState blockState4 = this.getBlockForVariant(Blocks.OAK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.EAST));
            BlockState blockState5 = this.getBlockForVariant(Blocks.OAK_PLANKS.defaultState());
            BlockState blockState6 = this.getBlockForVariant(Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH));
            BlockState blockState7 = this.getBlockForVariant(Blocks.FENCE.defaultState());
            this.fillWithOutline(world, structureBox, 1, 1, 1, 7, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 8, 0, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 8, 5, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 6, 1, 8, 6, 4, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 7, 2, 8, 7, 3, blockState, blockState, false);

            for (int i = -1; i <= 2; i++) {
                for (int j = 0; j <= 8; j++) {
                    this.setBlockState(world, blockState2, j, 6 + i, i, structureBox);
                    this.setBlockState(world, blockState3, j, 6 + i, 5 - i, structureBox);
                }
            }

            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 1, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 1, 5, 8, 1, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 8, 1, 0, 8, 1, 4, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 2, 1, 0, 7, 1, 0, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 4, 0, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 2, 5, 0, 4, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 8, 2, 5, 8, 4, 5, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 8, 2, 0, 8, 4, 0, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 2, 1, 0, 4, 4, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 1, 2, 5, 7, 4, 5, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 8, 2, 1, 8, 4, 4, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 7, 4, 0, blockState5, blockState5, false);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 4, 2, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 5, 2, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 6, 2, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 4, 3, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 5, 3, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 6, 3, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 3, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 3, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 2, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 3, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 8, 3, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 2, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 3, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 5, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 6, 2, 5, structureBox);
            this.fillWithOutline(world, structureBox, 1, 4, 1, 7, 4, 1, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 1, 4, 4, 7, 4, 4, blockState5, blockState5, false);
            this.fillWithOutline(world, structureBox, 1, 3, 4, 7, 3, 4, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
            this.setBlockState(world, blockState5, 7, 1, 4, structureBox);
            this.setBlockState(world, blockState4, 7, 1, 3, structureBox);
            BlockState blockState8 = blockState2;
            this.setBlockState(world, blockState8, 6, 1, 4, structureBox);
            this.setBlockState(world, blockState8, 5, 1, 4, structureBox);
            this.setBlockState(world, blockState8, 4, 1, 4, structureBox);
            this.setBlockState(world, blockState8, 3, 1, 4, structureBox);
            this.setBlockState(world, blockState7, 6, 1, 3, structureBox);
            this.setBlockState(world, Blocks.OAK_PRESSURE_PLATE.defaultState(), 6, 2, 3, structureBox);
            this.setBlockState(world, blockState7, 4, 1, 3, structureBox);
            this.setBlockState(world, Blocks.OAK_PRESSURE_PLATE.defaultState(), 4, 2, 3, structureBox);
            this.setBlockState(world, Blocks.CRAFTING_TABLE.defaultState(), 7, 1, 1, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 2, 0, structureBox);
            this.placeDoorIfNotZombie(world, structureBox, random, 1, 1, 0, Direction.NORTH);
            if (this.getBlockState(world, 1, 0, -1, structureBox).isAir() && !this.getBlockState(world, 1, -1, -1, structureBox).isAir()) {
                this.setBlockState(world, blockState6, 1, 0, -1, structureBox);
                if (this.getBlockState(world, 1, -1, -1, structureBox).getBlock() == Blocks.GRASS_PATH) {
                    this.setBlockState(world, Blocks.GRASS_BLOCK.defaultState(), 1, -1, -1, structureBox);
                }
            }

            for (int k = 0; k < 6; k++) {
                for (int l = 0; l < 9; l++) {
                    this.fillAirColumnUp(world, l, 9, k, structureBox);
                    this.fillColumnDown(world, blockState, l, -1, k, structureBox);
                }
            }

            this.spawnVillagers(world, structureBox, 2, 1, 2, 1);
            return true;
        }

        @Override
        protected int getVillagerProfession(int i, int j) {
            return 1;
        }
    }

    public static class PriestHouse extends VillagePieces.VillagePiece {
        public PriestHouse() {
        }

        public PriestHouse(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
        }

        public static VillagePieces.PriestHouse of(
            VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
        ) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 5, 12, 9, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new VillagePieces.PriestHouse(start, l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 12 - 1, 0);
            }

            BlockState blockState = Blocks.COBBLESTONE.defaultState();
            BlockState blockState2 = this.getBlockForVariant(Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH));
            BlockState blockState3 = this.getBlockForVariant(Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST));
            BlockState blockState4 = this.getBlockForVariant(Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.EAST));
            this.fillWithOutline(world, structureBox, 1, 1, 1, 3, 3, 7, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 5, 1, 3, 9, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 3, 0, 8, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 3, 10, 0, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 10, 3, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 4, 1, 1, 4, 10, 3, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 0, 4, 0, 4, 7, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 4, 0, 4, 4, 4, 7, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 1, 8, 3, 4, 8, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 5, 4, 3, 10, 4, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, 5, 5, 3, 5, 7, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 9, 0, 4, 9, 4, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 4, 0, 4, 4, 4, blockState, blockState, false);
            this.setBlockState(world, blockState, 0, 11, 2, structureBox);
            this.setBlockState(world, blockState, 4, 11, 2, structureBox);
            this.setBlockState(world, blockState, 2, 11, 0, structureBox);
            this.setBlockState(world, blockState, 2, 11, 4, structureBox);
            this.setBlockState(world, blockState, 1, 1, 6, structureBox);
            this.setBlockState(world, blockState, 1, 1, 7, structureBox);
            this.setBlockState(world, blockState, 2, 1, 7, structureBox);
            this.setBlockState(world, blockState, 3, 1, 6, structureBox);
            this.setBlockState(world, blockState, 3, 1, 7, structureBox);
            this.setBlockState(world, blockState2, 1, 1, 5, structureBox);
            this.setBlockState(world, blockState2, 2, 1, 6, structureBox);
            this.setBlockState(world, blockState2, 3, 1, 5, structureBox);
            this.setBlockState(world, blockState3, 1, 2, 7, structureBox);
            this.setBlockState(world, blockState4, 3, 2, 7, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 3, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 4, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 4, 3, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 6, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 7, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 4, 6, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 4, 7, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 2, 6, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 2, 7, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 2, 6, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 2, 7, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 3, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 4, 3, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 2, 3, 8, structureBox);
            this.placeTorchIfNotZombie(world, Direction.SOUTH, 2, 4, 7, structureBox);
            this.placeTorchIfNotZombie(world, Direction.EAST, 1, 4, 6, structureBox);
            this.placeTorchIfNotZombie(world, Direction.WEST, 3, 4, 6, structureBox);
            this.placeTorchIfNotZombie(world, Direction.NORTH, 2, 4, 5, structureBox);
            BlockState blockState5 = Blocks.LADDER.defaultState().set(LadderBlock.FACING, Direction.WEST);

            for (int i = 1; i <= 9; i++) {
                this.setBlockState(world, blockState5, 3, i, 3, structureBox);
            }

            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 2, 0, structureBox);
            this.placeDoorIfNotZombie(world, structureBox, random, 2, 1, 0, Direction.NORTH);
            if (this.getBlockState(world, 2, 0, -1, structureBox).isAir() && !this.getBlockState(world, 2, -1, -1, structureBox).isAir()) {
                this.setBlockState(world, blockState2, 2, 0, -1, structureBox);
                if (this.getBlockState(world, 2, -1, -1, structureBox).getBlock() == Blocks.GRASS_PATH) {
                    this.setBlockState(world, Blocks.GRASS_BLOCK.defaultState(), 2, -1, -1, structureBox);
                }
            }

            for (int j = 0; j < 9; j++) {
                for (int k = 0; k < 5; k++) {
                    this.fillAirColumnUp(world, k, 12, j, structureBox);
                    this.fillColumnDown(world, blockState, k, -1, j, structureBox);
                }
            }

            this.spawnVillagers(world, structureBox, 2, 1, 2, 1);
            return true;
        }

        @Override
        protected int getVillagerProfession(int i, int j) {
            return 2;
        }
    }

    public static class Road extends VillagePieces.RoadPiece {
        private int length;

        public Road() {
        }

        public Road(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
            this.length = Math.max(structureBox.getSpanX(), structureBox.getSpanZ());
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putInt("Length", this.length);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.length = nbtCompound.getInt("Length");
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            boolean bl = false;

            for (int i = random.nextInt(5); i < this.length - 8; i += 2 + random.nextInt(5)) {
                StructurePiece structurePiece2 = this.generatePieceLeft((VillagePieces.Start)structurePiece, list, random, 0, i);
                if (structurePiece2 != null) {
                    i += Math.max(structurePiece2.bounds.getSpanX(), structurePiece2.bounds.getSpanZ());
                    bl = true;
                }
            }

            for (int var7 = random.nextInt(5); var7 < this.length - 8; var7 += 2 + random.nextInt(5)) {
                StructurePiece structurePiece3 = this.generatePieceRight((VillagePieces.Start)structurePiece, list, random, 0, var7);
                if (structurePiece3 != null) {
                    var7 += Math.max(structurePiece3.bounds.getSpanX(), structurePiece3.bounds.getSpanZ());
                    bl = true;
                }
            }

            Direction direction = this.getFacing();
            if (bl && random.nextInt(3) > 0 && direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        VillagePieces.generateRoadPiece(
                            (VillagePieces.Start)structurePiece,
                            list,
                            random,
                            this.bounds.minX - 1,
                            this.bounds.minY,
                            this.bounds.minZ,
                            Direction.WEST,
                            this.getGenerationDepth()
                        );
                        break;
                    case SOUTH:
                        VillagePieces.generateRoadPiece(
                            (VillagePieces.Start)structurePiece,
                            list,
                            random,
                            this.bounds.minX - 1,
                            this.bounds.minY,
                            this.bounds.maxZ - 2,
                            Direction.WEST,
                            this.getGenerationDepth()
                        );
                        break;
                    case WEST:
                        VillagePieces.generateRoadPiece(
                            (VillagePieces.Start)structurePiece,
                            list,
                            random,
                            this.bounds.minX,
                            this.bounds.minY,
                            this.bounds.minZ - 1,
                            Direction.NORTH,
                            this.getGenerationDepth()
                        );
                        break;
                    case EAST:
                        VillagePieces.generateRoadPiece(
                            (VillagePieces.Start)structurePiece,
                            list,
                            random,
                            this.bounds.maxX - 2,
                            this.bounds.minY,
                            this.bounds.minZ - 1,
                            Direction.NORTH,
                            this.getGenerationDepth()
                        );
                }
            }

            if (bl && random.nextInt(3) > 0 && direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        VillagePieces.generateRoadPiece(
                            (VillagePieces.Start)structurePiece,
                            list,
                            random,
                            this.bounds.maxX + 1,
                            this.bounds.minY,
                            this.bounds.minZ,
                            Direction.EAST,
                            this.getGenerationDepth()
                        );
                        break;
                    case SOUTH:
                        VillagePieces.generateRoadPiece(
                            (VillagePieces.Start)structurePiece,
                            list,
                            random,
                            this.bounds.maxX + 1,
                            this.bounds.minY,
                            this.bounds.maxZ - 2,
                            Direction.EAST,
                            this.getGenerationDepth()
                        );
                        break;
                    case WEST:
                        VillagePieces.generateRoadPiece(
                            (VillagePieces.Start)structurePiece,
                            list,
                            random,
                            this.bounds.minX,
                            this.bounds.minY,
                            this.bounds.maxZ + 1,
                            Direction.SOUTH,
                            this.getGenerationDepth()
                        );
                        break;
                    case EAST:
                        VillagePieces.generateRoadPiece(
                            (VillagePieces.Start)structurePiece,
                            list,
                            random,
                            this.bounds.maxX - 2,
                            this.bounds.minY,
                            this.bounds.maxZ + 1,
                            Direction.SOUTH,
                            this.getGenerationDepth()
                        );
                }
            }
        }

        public static StructureBox findSize(VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            for (int l = 7 * MathHelper.nextInt(random, 3, 5); l >= 7; l -= 7) {
                StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 3, 3, l, direction);
                if (StructurePiece.getIntersectingPiece(list, structureBox) == null) {
                    return structureBox;
                }
            }

            return null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            BlockState blockState = this.getBlockForVariant(Blocks.GRASS_PATH.defaultState());
            BlockState blockState2 = this.getBlockForVariant(Blocks.OAK_PLANKS.defaultState());
            BlockState blockState3 = this.getBlockForVariant(Blocks.GRAVEL.defaultState());
            BlockState blockState4 = this.getBlockForVariant(Blocks.COBBLESTONE.defaultState());

            for (int i = this.bounds.minX; i <= this.bounds.maxX; i++) {
                for (int j = this.bounds.minZ; j <= this.bounds.maxZ; j++) {
                    BlockPos blockPos = new BlockPos(i, 64, j);
                    if (structureBox.contains(blockPos)) {
                        blockPos = world.getSurfaceHeight(blockPos).down();
                        if (blockPos.getY() < world.getSeaLevel()) {
                            blockPos = new BlockPos(blockPos.getX(), world.getSeaLevel() - 1, blockPos.getZ());
                        }

                        while (blockPos.getY() >= world.getSeaLevel() - 1) {
                            BlockState blockState5 = world.getBlockState(blockPos);
                            Block block = blockState5.getBlock();
                            if (block == Blocks.GRASS_BLOCK && world.isAir(blockPos.up())) {
                                world.setBlockState(blockPos, blockState, 2);
                                break;
                            }

                            if (blockState5.getMaterial().isLiquid()) {
                                world.setBlockState(blockPos, blockState2, 2);
                                break;
                            }

                            if (block == Blocks.SAND
                                || block == Blocks.RED_SAND
                                || block == Blocks.SANDSTONE
                                || block == Blocks.CHISELED_SANDSTONE
                                || block == Blocks.CUT_SANDSTONE
                                || block == Blocks.RED_SANDSTONE
                                || block == Blocks.CHISELED_SANDSTONE
                                || block == Blocks.CUT_SANDSTONE) {
                                world.setBlockState(blockPos, blockState3, 2);
                                world.setBlockState(blockPos.down(), blockState4, 2);
                                break;
                            }

                            blockPos = blockPos.down();
                        }
                    }
                }
            }

            return true;
        }
    }

    public abstract static class RoadPiece extends VillagePieces.VillagePiece {
        public RoadPiece() {
        }

        protected RoadPiece(VillagePieces.Start start, int i) {
            super(start, i);
        }
    }

    public static class SmallHouse extends VillagePieces.VillagePiece {
        private boolean terrace;

        public SmallHouse() {
        }

        public SmallHouse(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.setFacing(direction);
            this.bounds = structureBox;
            this.terrace = random.nextBoolean();
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Terrace", this.terrace);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.terrace = nbtCompound.getBoolean("Terrace");
        }

        public static VillagePieces.SmallHouse of(
            VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
        ) {
            StructureBox structureBox = StructureBox.orient(i, j, k, 0, 0, 0, 5, 6, 5, direction);
            return StructurePiece.getIntersectingPiece(list, structureBox) != null
                ? null
                : new VillagePieces.SmallHouse(start, l, random, structureBox, direction);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 6 - 1, 0);
            }

            BlockState blockState = this.getBlockForVariant(Blocks.COBBLESTONE.defaultState());
            BlockState blockState2 = this.getBlockForVariant(Blocks.OAK_PLANKS.defaultState());
            BlockState blockState3 = this.getBlockForVariant(Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH));
            BlockState blockState4 = this.getBlockForVariant(Blocks.OAK_LOG.defaultState());
            BlockState blockState5 = this.getBlockForVariant(Blocks.FENCE.defaultState());
            this.fillWithOutline(world, structureBox, 0, 0, 0, 4, 0, 4, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 0, 4, 0, 4, 4, 4, blockState4, blockState4, false);
            this.fillWithOutline(world, structureBox, 1, 4, 1, 3, 4, 3, blockState2, blockState2, false);
            this.setBlockState(world, blockState, 0, 1, 0, structureBox);
            this.setBlockState(world, blockState, 0, 2, 0, structureBox);
            this.setBlockState(world, blockState, 0, 3, 0, structureBox);
            this.setBlockState(world, blockState, 4, 1, 0, structureBox);
            this.setBlockState(world, blockState, 4, 2, 0, structureBox);
            this.setBlockState(world, blockState, 4, 3, 0, structureBox);
            this.setBlockState(world, blockState, 0, 1, 4, structureBox);
            this.setBlockState(world, blockState, 0, 2, 4, structureBox);
            this.setBlockState(world, blockState, 0, 3, 4, structureBox);
            this.setBlockState(world, blockState, 4, 1, 4, structureBox);
            this.setBlockState(world, blockState, 4, 2, 4, structureBox);
            this.setBlockState(world, blockState, 4, 3, 4, structureBox);
            this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 3, 3, blockState2, blockState2, false);
            this.fillWithOutline(world, structureBox, 4, 1, 1, 4, 3, 3, blockState2, blockState2, false);
            this.fillWithOutline(world, structureBox, 1, 1, 4, 3, 3, 4, blockState2, blockState2, false);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.EAST, true).set(GlassPaneBlock.WEST, true), 2, 2, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState().set(GlassPaneBlock.SOUTH, true).set(GlassPaneBlock.NORTH, true), 4, 2, 2, structureBox);
            this.setBlockState(world, blockState2, 1, 1, 0, structureBox);
            this.setBlockState(world, blockState2, 1, 2, 0, structureBox);
            this.setBlockState(world, blockState2, 1, 3, 0, structureBox);
            this.setBlockState(world, blockState2, 2, 3, 0, structureBox);
            this.setBlockState(world, blockState2, 3, 3, 0, structureBox);
            this.setBlockState(world, blockState2, 3, 2, 0, structureBox);
            this.setBlockState(world, blockState2, 3, 1, 0, structureBox);
            if (this.getBlockState(world, 2, 0, -1, structureBox).isAir() && !this.getBlockState(world, 2, -1, -1, structureBox).isAir()) {
                this.setBlockState(world, blockState3, 2, 0, -1, structureBox);
                if (this.getBlockState(world, 2, -1, -1, structureBox).getBlock() == Blocks.GRASS_PATH) {
                    this.setBlockState(world, Blocks.GRASS_BLOCK.defaultState(), 2, -1, -1, structureBox);
                }
            }

            this.fillWithOutline(world, structureBox, 1, 1, 1, 3, 3, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            if (this.terrace) {
                int i = 0;
                int j = 4;

                for (int k = 0; k <= 4; k++) {
                    for (int l = 0; l <= 4; l++) {
                        boolean bl = k == 0 || k == 4;
                        boolean bl2 = l == 0 || l == 4;
                        if (bl || bl2) {
                            boolean bl3 = k == 0 || k == 4;
                            boolean bl4 = l == 0 || l == 4;
                            BlockState blockState6 = blockState5.set(FenceBlock.SOUTH, bl3 && l != 0)
                                .set(FenceBlock.NORTH, bl3 && l != 4)
                                .set(FenceBlock.WEST, bl4 && k != 0)
                                .set(FenceBlock.EAST, bl4 && k != 4);
                            this.setBlockState(world, blockState6, k, 5, l, structureBox);
                        }
                    }
                }
            }

            if (this.terrace) {
                BlockState blockState7 = Blocks.LADDER.defaultState().set(LadderBlock.FACING, Direction.SOUTH);
                this.setBlockState(world, blockState7, 3, 1, 3, structureBox);
                this.setBlockState(world, blockState7, 3, 2, 3, structureBox);
                this.setBlockState(world, blockState7, 3, 3, 3, structureBox);
                this.setBlockState(world, blockState7, 3, 4, 3, structureBox);
            }

            this.placeTorchIfNotZombie(world, Direction.NORTH, 2, 3, 1, structureBox);

            for (int m = 0; m < 5; m++) {
                for (int n = 0; n < 5; n++) {
                    this.fillAirColumnUp(world, n, 6, m, structureBox);
                    this.fillColumnDown(world, blockState, n, -1, m, structureBox);
                }
            }

            this.spawnVillagers(world, structureBox, 1, 1, 2, 1);
            return true;
        }
    }

    public static class Start extends VillagePieces.Well {
        public BiomeSource biomeSource;
        public int size;
        public VillagePieces.VillagePieceWeight previous;
        public List<VillagePieces.VillagePieceWeight> weights;
        public List<StructurePiece> buildingPieces = Lists.newArrayList();
        public List<StructurePiece> roadPieces = Lists.newArrayList();

        public Start() {
        }

        public Start(BiomeSource biomeSource, int i, Random random, int j, int k, List<VillagePieces.VillagePieceWeight> list, int l) {
            super(null, 0, random, j, k);
            this.biomeSource = biomeSource;
            this.weights = list;
            this.size = l;
            Biome biome = biomeSource.getBiome(new BlockPos(j, 0, k), Biomes.DEFAULT);
            if (biome instanceof DesertBiome) {
                this.variant = 1;
            } else if (biome instanceof SavannaBiome) {
                this.variant = 2;
            } else if (biome instanceof TaigaBiome) {
                this.variant = 3;
            }

            this.setVariant(this.variant);
            this.zombie = random.nextInt(50) == 0;
        }
    }

    abstract static class VillagePiece extends StructurePiece {
        protected int hpos = -1;
        private int villageCount;
        protected int variant;
        protected boolean zombie;

        public VillagePiece() {
        }

        protected VillagePiece(VillagePieces.Start start, int i) {
            super(i);
            if (start != null) {
                this.variant = start.variant;
                this.zombie = start.zombie;
            }
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            nbtCompound.putInt("HPos", this.hpos);
            nbtCompound.putInt("VCount", this.villageCount);
            nbtCompound.putByte("Type", (byte)this.variant);
            nbtCompound.putBoolean("Zombie", this.zombie);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            this.hpos = nbtCompound.getInt("HPos");
            this.villageCount = nbtCompound.getInt("VCount");
            this.variant = nbtCompound.getByte("Type");
            if (nbtCompound.getBoolean("Desert")) {
                this.variant = 1;
            }

            this.zombie = nbtCompound.getBoolean("Zombie");
        }

        @Nullable
        protected StructurePiece generatePieceLeft(VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j) {
            Direction direction = this.getFacing();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        return VillagePieces.generateBuildingPiece(
                            start, list, random, this.bounds.minX - 1, this.bounds.minY + i, this.bounds.minZ + j, Direction.WEST, this.getGenerationDepth()
                        );
                    case SOUTH:
                        return VillagePieces.generateBuildingPiece(
                            start, list, random, this.bounds.minX - 1, this.bounds.minY + i, this.bounds.minZ + j, Direction.WEST, this.getGenerationDepth()
                        );
                    case WEST:
                        return VillagePieces.generateBuildingPiece(
                            start, list, random, this.bounds.minX + j, this.bounds.minY + i, this.bounds.minZ - 1, Direction.NORTH, this.getGenerationDepth()
                        );
                    case EAST:
                        return VillagePieces.generateBuildingPiece(
                            start, list, random, this.bounds.minX + j, this.bounds.minY + i, this.bounds.minZ - 1, Direction.NORTH, this.getGenerationDepth()
                        );
                }
            } else {
                return null;
            }
        }

        @Nullable
        protected StructurePiece generatePieceRight(VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j) {
            Direction direction = this.getFacing();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        return VillagePieces.generateBuildingPiece(
                            start, list, random, this.bounds.maxX + 1, this.bounds.minY + i, this.bounds.minZ + j, Direction.EAST, this.getGenerationDepth()
                        );
                    case SOUTH:
                        return VillagePieces.generateBuildingPiece(
                            start, list, random, this.bounds.maxX + 1, this.bounds.minY + i, this.bounds.minZ + j, Direction.EAST, this.getGenerationDepth()
                        );
                    case WEST:
                        return VillagePieces.generateBuildingPiece(
                            start, list, random, this.bounds.minX + j, this.bounds.minY + i, this.bounds.maxZ + 1, Direction.SOUTH, this.getGenerationDepth()
                        );
                    case EAST:
                        return VillagePieces.generateBuildingPiece(
                            start, list, random, this.bounds.minX + j, this.bounds.minY + i, this.bounds.maxZ + 1, Direction.SOUTH, this.getGenerationDepth()
                        );
                }
            } else {
                return null;
            }
        }

        protected int updateHeight(World world, StructureBox structureBox) {
            int i = 0;
            int j = 0;
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int k = this.bounds.minZ; k <= this.bounds.maxZ; k++) {
                for (int l = this.bounds.minX; l <= this.bounds.maxX; l++) {
                    mutable.set(l, 64, k);
                    if (structureBox.contains(mutable)) {
                        i += Math.max(world.getSurfaceHeight(mutable).getY(), world.dimension.getMinSpawnY() - 1);
                        j++;
                    }
                }
            }

            return j == 0 ? -1 : i / j;
        }

        protected static boolean isValidBounds(StructureBox structureBox) {
            return structureBox != null && structureBox.minY > 10;
        }

        protected void spawnVillagers(World world, StructureBox structureBox, int i, int j, int k, int l) {
            if (this.villageCount < l) {
                for (int m = this.villageCount; m < l; m++) {
                    int n = this.transformX(i + m, k);
                    int o = this.transformY(j);
                    int p = this.transformZ(i + m, k);
                    if (!structureBox.contains(new BlockPos(n, o, p))) {
                        break;
                    }

                    this.villageCount++;
                    if (this.zombie) {
                        ZombieVillagerEntity zombieVillagerEntity = new ZombieVillagerEntity(world);
                        zombieVillagerEntity.setPositionAndAngles(n + 0.5, o, p + 0.5, 0.0F, 0.0F);
                        zombieVillagerEntity.initialize(world.getLocalDifficulty(new BlockPos(zombieVillagerEntity)), null);
                        zombieVillagerEntity.setProfession(this.getVillagerProfession(m, 0));
                        zombieVillagerEntity.setPersistent();
                        world.addEntity(zombieVillagerEntity);
                    } else {
                        VillagerEntity villagerEntity = new VillagerEntity(world);
                        villagerEntity.setPositionAndAngles(n + 0.5, o, p + 0.5, 0.0F, 0.0F);
                        villagerEntity.setProfession(this.getVillagerProfession(m, world.random.nextInt(6)));
                        villagerEntity.initialize(world.getLocalDifficulty(new BlockPos(villagerEntity)), null, false);
                        world.addEntity(villagerEntity);
                    }
                }
            }
        }

        protected int getVillagerProfession(int i, int j) {
            return j;
        }

        protected BlockState getBlockForVariant(BlockState blockState) {
            Block block = blockState.getBlock();
            if (this.variant == 1) {
                if (block == Blocks.OAK_LOG
                    || block == Blocks.SPRUCE_LOG
                    || block == Blocks.BIRCH_LOG
                    || block == Blocks.JUNGLE_LOG
                    || block == Blocks.ACACIA_LOG
                    || block == Blocks.DARK_OAK_LOG
                    || block == Blocks.COBBLESTONE) {
                    return Blocks.SANDSTONE.defaultState();
                }

                if (block == Blocks.OAK_PLANKS
                    || block == Blocks.SPRUCE_PLANKS
                    || block == Blocks.BIRCH_PLANKS
                    || block == Blocks.JUNGLE_PLANKS
                    || block == Blocks.ACACIA_PLANKS
                    || block == Blocks.DARK_OAK_PLANKS) {
                    return Blocks.CUT_SANDSTONE.defaultState();
                }

                if (block == Blocks.OAK_STAIRS) {
                    return Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, blockState.get(StairsBlock.FACING));
                }

                if (block == Blocks.COBBLESTONE_STAIRS) {
                    return Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, blockState.get(StairsBlock.FACING));
                }

                if (block == Blocks.GRAVEL) {
                    return Blocks.SANDSTONE.defaultState();
                }
            } else if (this.variant == 3) {
                if (block == Blocks.OAK_LOG
                    || block == Blocks.SPRUCE_LOG
                    || block == Blocks.BIRCH_LOG
                    || block == Blocks.JUNGLE_LOG
                    || block == Blocks.ACACIA_LOG
                    || block == Blocks.DARK_OAK_LOG) {
                    return Blocks.SPRUCE_LOG.defaultState().set(AbstractLogBlock.AXIS, blockState.get(AbstractLogBlock.AXIS));
                }

                if (block == Blocks.OAK_PLANKS
                    || block == Blocks.SPRUCE_PLANKS
                    || block == Blocks.BIRCH_PLANKS
                    || block == Blocks.JUNGLE_PLANKS
                    || block == Blocks.ACACIA_PLANKS
                    || block == Blocks.DARK_OAK_PLANKS) {
                    return Blocks.SPRUCE_PLANKS.defaultState();
                }

                if (block == Blocks.OAK_STAIRS) {
                    return Blocks.SPRUCE_STAIRS.defaultState().set(StairsBlock.FACING, blockState.get(StairsBlock.FACING));
                }

                if (block == Blocks.FENCE) {
                    return Blocks.SPRUCE_FENCE.defaultState();
                }
            } else if (this.variant == 2) {
                if (block == Blocks.OAK_LOG
                    || block == Blocks.SPRUCE_LOG
                    || block == Blocks.BIRCH_LOG
                    || block == Blocks.JUNGLE_LOG
                    || block == Blocks.ACACIA_LOG
                    || block == Blocks.DARK_OAK_LOG) {
                    return Blocks.ACACIA_LOG.defaultState().set(AbstractLogBlock.AXIS, blockState.get(AbstractLogBlock.AXIS));
                }

                if (block == Blocks.OAK_PLANKS
                    || block == Blocks.SPRUCE_PLANKS
                    || block == Blocks.BIRCH_PLANKS
                    || block == Blocks.JUNGLE_PLANKS
                    || block == Blocks.ACACIA_PLANKS
                    || block == Blocks.DARK_OAK_PLANKS) {
                    return Blocks.ACACIA_PLANKS.defaultState();
                }

                if (block == Blocks.OAK_STAIRS) {
                    return Blocks.ACACIA_STAIRS.defaultState().set(StairsBlock.FACING, blockState.get(StairsBlock.FACING));
                }

                if (block == Blocks.COBBLESTONE) {
                    return Blocks.ACACIA_LOG.defaultState().set(AbstractLogBlock.AXIS, Direction.Axis.Y);
                }

                if (block == Blocks.FENCE) {
                    return Blocks.ACACIA_FENCE.defaultState();
                }
            }

            return blockState;
        }

        protected DoorBlock getDoorBlock() {
            switch (this.variant) {
                case 2:
                    return (DoorBlock)Blocks.ACACIA_DOOR;
                case 3:
                    return (DoorBlock)Blocks.SPRUCE_DOOR;
                default:
                    return (DoorBlock)Blocks.WOODEN_DOOR;
            }
        }

        protected void placeDoorIfNotZombie(World world, StructureBox structureBox, Random random, int i, int j, int k, Direction direction) {
            if (!this.zombie) {
                this.placeDoor(world, structureBox, random, i, j, k, Direction.NORTH, this.getDoorBlock());
            }
        }

        protected void placeTorchIfNotZombie(World world, Direction direction, int i, int j, int k, StructureBox structureBox) {
            if (!this.zombie) {
                this.setBlockState(world, Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, direction), i, j, k, structureBox);
            }
        }

        @Override
        protected void fillColumnDown(World world, BlockState blockState, int i, int j, int k, StructureBox structureBox) {
            BlockState blockState2 = this.getBlockForVariant(blockState);
            super.fillColumnDown(world, blockState2, i, j, k, structureBox);
        }

        protected void setVariant(int i) {
            this.variant = i;
        }
    }

    public static class VillagePieceWeight {
        public Class<? extends VillagePieces.VillagePiece> type;
        public final int weight;
        public int amountGenerated;
        public int maxAmount;

        public VillagePieceWeight(Class<? extends VillagePieces.VillagePiece> class_, int i, int j) {
            this.type = class_;
            this.weight = i;
            this.maxAmount = j;
        }

        public boolean isValid(int i) {
            return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
        }

        public boolean isValid() {
            return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
        }
    }

    public static class Well extends VillagePieces.VillagePiece {
        public Well() {
        }

        public Well(VillagePieces.Start start, int i, Random random, int j, int k) {
            super(start, i);
            this.setFacing(Direction.Plane.HORIZONTAL.pick(random));
            if (this.getFacing().getAxis() == Direction.Axis.Z) {
                this.bounds = new StructureBox(j, 64, k, j + 6 - 1, 78, k + 6 - 1);
            } else {
                this.bounds = new StructureBox(j, 64, k, j + 6 - 1, 78, k + 6 - 1);
            }
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            VillagePieces.generateRoadPiece(
                (VillagePieces.Start)structurePiece,
                list,
                random,
                this.bounds.minX - 1,
                this.bounds.maxY - 4,
                this.bounds.minZ + 1,
                Direction.WEST,
                this.getGenerationDepth()
            );
            VillagePieces.generateRoadPiece(
                (VillagePieces.Start)structurePiece,
                list,
                random,
                this.bounds.maxX + 1,
                this.bounds.maxY - 4,
                this.bounds.minZ + 1,
                Direction.EAST,
                this.getGenerationDepth()
            );
            VillagePieces.generateRoadPiece(
                (VillagePieces.Start)structurePiece,
                list,
                random,
                this.bounds.minX + 1,
                this.bounds.maxY - 4,
                this.bounds.minZ - 1,
                Direction.NORTH,
                this.getGenerationDepth()
            );
            VillagePieces.generateRoadPiece(
                (VillagePieces.Start)structurePiece,
                list,
                random,
                this.bounds.minX + 1,
                this.bounds.maxY - 4,
                this.bounds.maxZ + 1,
                Direction.SOUTH,
                this.getGenerationDepth()
            );
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.hpos < 0) {
                this.hpos = this.updateHeight(world, structureBox);
                if (this.hpos < 0) {
                    return true;
                }

                this.bounds.move(0, this.hpos - this.bounds.maxY + 3, 0);
            }

            BlockState blockState = this.getBlockForVariant(Blocks.COBBLESTONE.defaultState());
            BlockState blockState2 = this.getBlockForVariant(Blocks.FENCE.defaultState());
            this.fillWithOutline(world, structureBox, 1, 0, 1, 4, 12, 4, blockState, Blocks.FLOWING_WATER.defaultState(), false);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 12, 2, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 3, 12, 2, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 12, 3, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 3, 12, 3, structureBox);
            this.setBlockState(world, blockState2, 1, 13, 1, structureBox);
            this.setBlockState(world, blockState2, 1, 14, 1, structureBox);
            this.setBlockState(world, blockState2, 4, 13, 1, structureBox);
            this.setBlockState(world, blockState2, 4, 14, 1, structureBox);
            this.setBlockState(world, blockState2, 1, 13, 4, structureBox);
            this.setBlockState(world, blockState2, 1, 14, 4, structureBox);
            this.setBlockState(world, blockState2, 4, 13, 4, structureBox);
            this.setBlockState(world, blockState2, 4, 14, 4, structureBox);
            this.fillWithOutline(world, structureBox, 1, 15, 1, 4, 15, 4, blockState, blockState, false);

            for (int i = 0; i <= 5; i++) {
                for (int j = 0; j <= 5; j++) {
                    if (j == 0 || j == 5 || i == 0 || i == 5) {
                        this.setBlockState(world, blockState, j, 11, i, structureBox);
                        this.fillAirColumnUp(world, j, 12, i, structureBox);
                    }
                }
            }

            return true;
        }
    }
}

