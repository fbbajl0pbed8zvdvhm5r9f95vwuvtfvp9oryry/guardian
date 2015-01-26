package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandstoneBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;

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
                int m = (structurePiece.bounds.minX + structurePiece.bounds.maxX) / 2;
                int n = (structurePiece.bounds.minZ + structurePiece.bounds.maxZ) / 2;
                int o = structurePiece.bounds.maxX - structurePiece.bounds.minX;
                int p = structurePiece.bounds.maxZ - structurePiece.bounds.minZ;
                int q = o > p ? o : p;
                if (start.getBiomeSource().isBiomeWithin(m, n, q / 2 + 4, VillageStructure.VALID_BIOMES)) {
                    list.add(structurePiece);
                    start.buildingPieces.add(structurePiece);
                    return structurePiece;
                }
            }

            return null;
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
                int m = (structurePiece.bounds.minX + structurePiece.bounds.maxX) / 2;
                int n = (structurePiece.bounds.minZ + structurePiece.bounds.maxZ) / 2;
                int o = structurePiece.bounds.maxX - structurePiece.bounds.minX;
                int p = structurePiece.bounds.maxZ - structurePiece.bounds.minZ;
                int q = o > p ? o : p;
                if (start.getBiomeSource().isBiomeWithin(m, n, q / 2 + 4, VillageStructure.VALID_BIOMES)) {
                    list.add(structurePiece);
                    start.roadPieces.add(structurePiece);
                    return structurePiece;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public static class BlacksmithHouse extends VillagePieces.VillagePiece {
        private static final List<LootEntry> LOOT_ENTRIES = Lists.newArrayList(
            new LootEntry(Items.DIAMOND, 0, 1, 3, 3),
            new LootEntry(Items.IRON_INGOT, 0, 1, 5, 10),
            new LootEntry(Items.GOLD_INGOT, 0, 1, 3, 5),
            new LootEntry(Items.BREAD, 0, 1, 3, 15),
            new LootEntry(Items.APPLE, 0, 1, 3, 15),
            new LootEntry(Items.IRON_PICKAXE, 0, 1, 1, 5),
            new LootEntry(Items.IRON_SWORD, 0, 1, 1, 5),
            new LootEntry(Items.IRON_CHESTPLATE, 0, 1, 1, 5),
            new LootEntry(Items.IRON_HELMET, 0, 1, 1, 5),
            new LootEntry(Items.IRON_LEGGINGS, 0, 1, 1, 5),
            new LootEntry(Items.IRON_BOOTS, 0, 1, 1, 5),
            new LootEntry(Item.byBlock(Blocks.OBSIDIAN), 0, 3, 7, 5),
            new LootEntry(Item.byBlock(Blocks.SAPLING), 0, 3, 7, 5),
            new LootEntry(Items.SADDLE, 0, 1, 1, 3),
            new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1),
            new LootEntry(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 1),
            new LootEntry(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
        );
        private boolean hasChest;

        public BlacksmithHouse() {
        }

        public BlacksmithHouse(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.facing = direction;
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
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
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

            this.fillWithOutline(world, structureBox, 0, 1, 0, 9, 4, 6, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 9, 0, 6, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 4, 0, 9, 4, 6, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 9, 5, 6, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 5, 1, 8, 5, 5, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 2, 3, 0, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 4, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 1, 0, 3, 4, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 1, 6, 0, 4, 6, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 3, 3, 1, structureBox);
            this.fillWithOutline(world, structureBox, 3, 1, 2, 3, 3, 2, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 1, 3, 5, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 3, 5, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 6, 5, 3, 6, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 1, 0, 5, 3, 0, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 9, 1, 0, 9, 3, 0, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 1, 4, 9, 4, 6, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.setBlockState(world, Blocks.FLOWING_LAVA.defaultState(), 7, 1, 5, structureBox);
            this.setBlockState(world, Blocks.FLOWING_LAVA.defaultState(), 8, 1, 5, structureBox);
            this.setBlockState(world, Blocks.IRON_BARS.defaultState(), 9, 2, 5, structureBox);
            this.setBlockState(world, Blocks.IRON_BARS.defaultState(), 9, 2, 4, structureBox);
            this.fillWithOutline(world, structureBox, 7, 2, 4, 8, 2, 5, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 6, 1, 3, structureBox);
            this.setBlockState(world, Blocks.FURNACE.defaultState(), 6, 2, 3, structureBox);
            this.setBlockState(world, Blocks.FURNACE.defaultState(), 6, 3, 3, structureBox);
            this.setBlockState(world, Blocks.DOUBLE_STONE_SLAB.defaultState(), 8, 1, 1, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 2, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 4, 2, 6, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 2, 1, 4, structureBox);
            this.setBlockState(world, Blocks.WOODEN_PRESSURE_PLATE.defaultState(), 2, 2, 4, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 1, 1, 5, structureBox);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3)), 2, 1, 5, structureBox);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 1)), 1, 1, 4, structureBox);
            if (!this.hasChest && structureBox.contains(new BlockPos(this.transformX(5, 5), this.transformY(1), this.transformZ(5, 5)))) {
                this.hasChest = true;
                this.placeChestWithLoot(world, structureBox, random, 5, 1, 5, LOOT_ENTRIES, 3 + random.nextInt(6));
            }

            for (int i = 6; i <= 8; i++) {
                if (this.getBlockState(world, i, 0, -1, structureBox).getBlock().getMaterial() == Material.AIR
                    && this.getBlockState(world, i, -1, -1, structureBox).getBlock().getMaterial() != Material.AIR) {
                    this.setBlockState(
                        world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), i, 0, -1, structureBox
                    );
                }
            }

            for (int j = 0; j < 7; j++) {
                for (int k = 0; k < 10; k++) {
                    this.fillAirColumnUp(world, k, 6, j, structureBox);
                    this.fillColumnDown(world, Blocks.COBBLESTONE.defaultState(), k, -1, j, structureBox);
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
            this.facing = direction;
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

            this.fillWithOutline(world, structureBox, 1, 1, 1, 7, 4, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 1, 6, 8, 4, 10, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 0, 6, 8, 0, 10, Blocks.DIRT.defaultState(), Blocks.DIRT.defaultState(), false);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 6, 0, 6, structureBox);
            this.fillWithOutline(world, structureBox, 2, 1, 6, 2, 1, 10, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 1, 6, 8, 1, 10, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 1, 10, 7, 1, 10, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 7, 0, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 0, 3, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 0, 0, 8, 3, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 7, 1, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 5, 7, 1, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 7, 3, 0, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 5, 7, 3, 5, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 4, 1, 8, 4, 1, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 4, 4, 8, 4, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 2, 8, 5, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 0, 4, 2, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 0, 4, 3, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 8, 4, 2, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 8, 4, 3, structureBox);
            int i = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3);
            int j = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 2);

            for (int k = -1; k <= 2; k++) {
                for (int l = 0; l <= 8; l++) {
                    this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(i), l, 4 + k, k, structureBox);
                    this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(j), l, 4 + k, 5 - k, structureBox);
                }
            }

            this.setBlockState(world, Blocks.LOG.defaultState(), 0, 2, 1, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 0, 2, 4, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 8, 2, 1, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 8, 2, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 2, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 3, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 5, 2, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 6, 2, 5, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 2, 1, 3, structureBox);
            this.setBlockState(world, Blocks.WOODEN_PRESSURE_PLATE.defaultState(), 2, 2, 3, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 1, 1, 4, structureBox);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3)), 2, 1, 4, structureBox);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 1)), 1, 1, 3, structureBox);
            this.fillWithOutline(world, structureBox, 5, 0, 1, 7, 0, 3, Blocks.DOUBLE_STONE_SLAB.defaultState(), Blocks.DOUBLE_STONE_SLAB.defaultState(), false);
            this.setBlockState(world, Blocks.DOUBLE_STONE_SLAB.defaultState(), 6, 1, 1, structureBox);
            this.setBlockState(world, Blocks.DOUBLE_STONE_SLAB.defaultState(), 6, 1, 2, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 2, 0, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing), 2, 3, 1, structureBox);
            this.placeWoodenDoor(world, structureBox, random, 2, 1, 0, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));
            if (this.getBlockState(world, 2, 0, -1, structureBox).getBlock().getMaterial() == Material.AIR
                && this.getBlockState(world, 2, -1, -1, structureBox).getBlock().getMaterial() != Material.AIR) {
                this.setBlockState(
                    world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 2, 0, -1, structureBox
                );
            }

            this.setBlockState(world, Blocks.AIR.defaultState(), 6, 1, 5, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 6, 2, 5, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.getOpposite()), 6, 3, 4, structureBox);
            this.placeWoodenDoor(world, structureBox, random, 6, 1, 5, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));

            for (int m = 0; m < 5; m++) {
                for (int n = 0; n < 9; n++) {
                    this.fillAirColumnUp(world, n, 7, m, structureBox);
                    this.fillColumnDown(world, Blocks.COBBLESTONE.defaultState(), n, -1, m, structureBox);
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
        private Block crop1;
        private Block crop2;
        private Block crop3;
        private Block crop4;

        public DoubleFarm() {
        }

        public DoubleFarm(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.facing = direction;
            this.bounds = structureBox;
            this.crop1 = this.pickCrop(random);
            this.crop2 = this.pickCrop(random);
            this.crop3 = this.pickCrop(random);
            this.crop4 = this.pickCrop(random);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putInt("CA", Block.REGISTRY.getId(this.crop1));
            nbtCompound.putInt("CB", Block.REGISTRY.getId(this.crop2));
            nbtCompound.putInt("CC", Block.REGISTRY.getId(this.crop3));
            nbtCompound.putInt("CD", Block.REGISTRY.getId(this.crop4));
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
            this.crop1 = Block.byId(nbtCompound.getInt("CA"));
            this.crop2 = Block.byId(nbtCompound.getInt("CB"));
            this.crop3 = Block.byId(nbtCompound.getInt("CC"));
            this.crop4 = Block.byId(nbtCompound.getInt("CD"));
        }

        private Block pickCrop(Random random) {
            switch (random.nextInt(5)) {
                case 0:
                    return Blocks.CARROTS;
                case 1:
                    return Blocks.POTATOES;
                default:
                    return Blocks.WHEAT;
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

            this.fillWithOutline(world, structureBox, 0, 1, 0, 12, 4, 8, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 2, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 0, 1, 5, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 7, 0, 1, 8, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 10, 0, 1, 11, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 0, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 0, 0, 6, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 12, 0, 0, 12, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 11, 0, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 8, 11, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 0, 1, 3, 0, 7, Blocks.WATER.defaultState(), Blocks.WATER.defaultState(), false);
            this.fillWithOutline(world, structureBox, 9, 0, 1, 9, 0, 7, Blocks.WATER.defaultState(), Blocks.WATER.defaultState(), false);

            for (int i = 1; i <= 7; i++) {
                this.setBlockState(world, this.crop1.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 1, 1, i, structureBox);
                this.setBlockState(world, this.crop1.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 2, 1, i, structureBox);
                this.setBlockState(world, this.crop2.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 4, 1, i, structureBox);
                this.setBlockState(world, this.crop2.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 5, 1, i, structureBox);
                this.setBlockState(world, this.crop3.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 7, 1, i, structureBox);
                this.setBlockState(world, this.crop3.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 8, 1, i, structureBox);
                this.setBlockState(world, this.crop4.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 10, 1, i, structureBox);
                this.setBlockState(world, this.crop4.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 11, 1, i, structureBox);
            }

            for (int j = 0; j < 9; j++) {
                for (int k = 0; k < 13; k++) {
                    this.fillAirColumnUp(world, k, 4, j, structureBox);
                    this.fillColumnDown(world, Blocks.DIRT.defaultState(), k, -1, j, structureBox);
                }
            }

            return true;
        }
    }

    public static class Farm extends VillagePieces.VillagePiece {
        private Block crop1;
        private Block crop2;

        public Farm() {
        }

        public Farm(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.facing = direction;
            this.bounds = structureBox;
            this.crop1 = this.pickCrop(random);
            this.crop2 = this.pickCrop(random);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putInt("CA", Block.REGISTRY.getId(this.crop1));
            nbtCompound.putInt("CB", Block.REGISTRY.getId(this.crop2));
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
            this.crop1 = Block.byId(nbtCompound.getInt("CA"));
            this.crop2 = Block.byId(nbtCompound.getInt("CB"));
        }

        private Block pickCrop(Random random) {
            switch (random.nextInt(5)) {
                case 0:
                    return Blocks.CARROTS;
                case 1:
                    return Blocks.POTATOES;
                default:
                    return Blocks.WHEAT;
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

            this.fillWithOutline(world, structureBox, 0, 1, 0, 6, 4, 8, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 2, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 0, 1, 5, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 0, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 0, 0, 6, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 5, 0, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 8, 5, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 0, 1, 3, 0, 7, Blocks.WATER.defaultState(), Blocks.WATER.defaultState(), false);

            for (int i = 1; i <= 7; i++) {
                this.setBlockState(world, this.crop1.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 1, 1, i, structureBox);
                this.setBlockState(world, this.crop1.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 2, 1, i, structureBox);
                this.setBlockState(world, this.crop2.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 4, 1, i, structureBox);
                this.setBlockState(world, this.crop2.getStateFromMetadata(MathHelper.nextInt(random, 2, 7)), 5, 1, i, structureBox);
            }

            for (int j = 0; j < 9; j++) {
                for (int k = 0; k < 7; k++) {
                    this.fillAirColumnUp(world, k, 4, j, structureBox);
                    this.fillColumnDown(world, Blocks.DIRT.defaultState(), k, -1, j, structureBox);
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
            this.facing = direction;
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
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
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

            this.fillWithOutline(world, structureBox, 1, 1, 1, 3, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 3, 0, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 2, 0, 3, Blocks.DIRT.defaultState(), Blocks.DIRT.defaultState(), false);
            if (this.lowCeiling) {
                this.fillWithOutline(world, structureBox, 1, 4, 1, 2, 4, 3, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            } else {
                this.fillWithOutline(world, structureBox, 1, 5, 1, 2, 5, 3, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            }

            this.setBlockState(world, Blocks.LOG.defaultState(), 1, 4, 0, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 2, 4, 0, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 1, 4, 4, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 2, 4, 4, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 0, 4, 1, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 0, 4, 2, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 0, 4, 3, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 3, 4, 1, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 3, 4, 2, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 3, 4, 3, structureBox);
            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 3, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 1, 0, 3, 3, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 1, 4, 0, 3, 4, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 1, 4, 3, 3, 4, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 1, 1, 3, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 2, 3, 0, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 4, 2, 3, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 3, 2, 2, structureBox);
            if (this.tablePosition > 0) {
                this.setBlockState(world, Blocks.FENCE.defaultState(), this.tablePosition, 1, 3, structureBox);
                this.setBlockState(world, Blocks.WOODEN_PRESSURE_PLATE.defaultState(), this.tablePosition, 2, 3, structureBox);
            }

            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 2, 0, structureBox);
            this.placeWoodenDoor(world, structureBox, random, 1, 1, 0, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));
            if (this.getBlockState(world, 1, 0, -1, structureBox).getBlock().getMaterial() == Material.AIR
                && this.getBlockState(world, 1, -1, -1, structureBox).getBlock().getMaterial() != Material.AIR) {
                this.setBlockState(
                    world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 1, 0, -1, structureBox
                );
            }

            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 4; j++) {
                    this.fillAirColumnUp(world, j, 6, i, structureBox);
                    this.fillColumnDown(world, Blocks.COBBLESTONE.defaultState(), j, -1, i, structureBox);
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
            this.facing = direction;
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

            this.fillWithOutline(world, structureBox, 0, 0, 0, 2, 3, 1, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 0, 0, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 1, 0, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 2, 0, structureBox);
            this.setBlockState(world, Blocks.WOOL.getStateFromMetadata(DyeColor.WHITE.getMetadata()), 1, 3, 0, structureBox);
            boolean bl = this.facing == Direction.EAST || this.facing == Direction.NORTH;
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.clockwiseY()), bl ? 2 : 0, 3, 0, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing), 1, 3, 1, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.counterClockwiseY()), bl ? 0 : 2, 3, 0, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.getOpposite()), 1, 3, -1, structureBox);
            return true;
        }
    }

    public static class LargeHouse extends VillagePieces.VillagePiece {
        public LargeHouse() {
        }

        public LargeHouse(VillagePieces.Start start, int i, Random random, StructureBox structureBox, Direction direction) {
            super(start, i);
            this.facing = direction;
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

            this.fillWithOutline(world, structureBox, 1, 1, 1, 7, 4, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 1, 6, 8, 4, 10, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 0, 5, 8, 0, 10, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 1, 7, 0, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 0, 3, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 0, 0, 8, 3, 10, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 7, 2, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 5, 2, 1, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 0, 6, 2, 3, 10, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 0, 10, 7, 3, 10, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 7, 3, 0, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 5, 2, 3, 5, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 4, 1, 8, 4, 1, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 4, 4, 3, 4, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 2, 8, 5, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 0, 4, 2, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 0, 4, 3, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 8, 4, 2, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 8, 4, 3, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 8, 4, 4, structureBox);
            int i = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3);
            int j = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 2);

            for (int k = -1; k <= 2; k++) {
                for (int l = 0; l <= 8; l++) {
                    this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(i), l, 4 + k, k, structureBox);
                    if ((k > -1 || l <= 1) && (k > 0 || l <= 3) && (k > 1 || l <= 4 || l >= 6)) {
                        this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(j), l, 4 + k, 5 - k, structureBox);
                    }
                }
            }

            this.fillWithOutline(world, structureBox, 3, 4, 5, 3, 4, 10, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 7, 4, 2, 7, 4, 10, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 5, 4, 4, 5, 10, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 5, 4, 6, 5, 10, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 6, 3, 5, 6, 10, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            int m = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 0);

            for (int n = 4; n >= 1; n--) {
                this.setBlockState(world, Blocks.PLANKS.defaultState(), n, 2 + n, 7 - n, structureBox);

                for (int o = 8 - n; o <= 10; o++) {
                    this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(m), n, 2 + n, o, structureBox);
                }
            }

            int p = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 1);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 6, 6, 3, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 7, 5, 4, structureBox);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(p), 6, 6, 4, structureBox);

            for (int q = 6; q <= 8; q++) {
                for (int r = 5; r <= 10; r++) {
                    this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(p), q, 12 - q, r, structureBox);
                }
            }

            this.setBlockState(world, Blocks.LOG.defaultState(), 0, 2, 1, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 0, 2, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 3, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 4, 2, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 5, 2, 0, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 6, 2, 0, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 8, 2, 1, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 2, 3, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 8, 2, 4, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 8, 2, 5, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 8, 2, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 2, 7, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 2, 8, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 8, 2, 9, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 2, 2, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 2, 7, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 2, 8, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 2, 2, 9, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 4, 4, 10, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 5, 4, 10, structureBox);
            this.setBlockState(world, Blocks.LOG.defaultState(), 6, 4, 10, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 5, 5, 10, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 2, 0, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing), 2, 3, 1, structureBox);
            this.placeWoodenDoor(world, structureBox, random, 2, 1, 0, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));
            this.fillWithOutline(world, structureBox, 1, 0, -1, 3, 2, -1, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            if (this.getBlockState(world, 2, 0, -1, structureBox).getBlock().getMaterial() == Material.AIR
                && this.getBlockState(world, 2, -1, -1, structureBox).getBlock().getMaterial() != Material.AIR) {
                this.setBlockState(
                    world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 2, 0, -1, structureBox
                );
            }

            for (int s = 0; s < 5; s++) {
                for (int t = 0; t < 9; t++) {
                    this.fillAirColumnUp(world, t, 7, s, structureBox);
                    this.fillColumnDown(world, Blocks.COBBLESTONE.defaultState(), t, -1, s, structureBox);
                }
            }

            for (int u = 5; u < 11; u++) {
                for (int v = 2; v < 9; v++) {
                    this.fillAirColumnUp(world, v, 7, u, structureBox);
                    this.fillColumnDown(world, Blocks.COBBLESTONE.defaultState(), v, -1, u, structureBox);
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
            this.facing = direction;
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

            this.fillWithOutline(world, structureBox, 1, 1, 1, 7, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 8, 0, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 8, 5, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 6, 1, 8, 6, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 7, 2, 8, 7, 3, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            int i = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3);
            int j = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 2);

            for (int k = -1; k <= 2; k++) {
                for (int l = 0; l <= 8; l++) {
                    this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(i), l, 6 + k, k, structureBox);
                    this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(j), l, 6 + k, 5 - k, structureBox);
                }
            }

            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 1, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 5, 8, 1, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 1, 0, 8, 1, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 1, 0, 7, 1, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 4, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 5, 0, 4, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 2, 5, 8, 4, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 2, 0, 8, 4, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 1, 0, 4, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 5, 7, 4, 5, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 2, 1, 8, 4, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 7, 4, 0, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 4, 2, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 5, 2, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 6, 2, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 4, 3, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 5, 3, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 6, 3, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 3, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 3, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 2, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 3, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 8, 3, 3, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 3, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 5, 2, 5, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 6, 2, 5, structureBox);
            this.fillWithOutline(world, structureBox, 1, 4, 1, 7, 4, 1, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 4, 4, 7, 4, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 3, 4, 7, 3, 4, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 7, 1, 4, structureBox);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 0)), 7, 1, 3, structureBox);
            int m = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(m), 6, 1, 4, structureBox);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(m), 5, 1, 4, structureBox);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(m), 4, 1, 4, structureBox);
            this.setBlockState(world, Blocks.OAK_STAIRS.getStateFromMetadata(m), 3, 1, 4, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 6, 1, 3, structureBox);
            this.setBlockState(world, Blocks.WOODEN_PRESSURE_PLATE.defaultState(), 6, 2, 3, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 1, 3, structureBox);
            this.setBlockState(world, Blocks.WOODEN_PRESSURE_PLATE.defaultState(), 4, 2, 3, structureBox);
            this.setBlockState(world, Blocks.CRAFTING_TABLE.defaultState(), 7, 1, 1, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 1, 2, 0, structureBox);
            this.placeWoodenDoor(world, structureBox, random, 1, 1, 0, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));
            if (this.getBlockState(world, 1, 0, -1, structureBox).getBlock().getMaterial() == Material.AIR
                && this.getBlockState(world, 1, -1, -1, structureBox).getBlock().getMaterial() != Material.AIR) {
                this.setBlockState(
                    world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 1, 0, -1, structureBox
                );
            }

            for (int n = 0; n < 6; n++) {
                for (int o = 0; o < 9; o++) {
                    this.fillAirColumnUp(world, o, 9, n, structureBox);
                    this.fillColumnDown(world, Blocks.COBBLESTONE.defaultState(), o, -1, n, structureBox);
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
            this.facing = direction;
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

            this.fillWithOutline(world, structureBox, 1, 1, 1, 3, 3, 7, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 5, 1, 3, 9, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 3, 0, 8, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 3, 10, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 10, 3, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 1, 1, 4, 10, 3, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 4, 0, 4, 7, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 0, 4, 4, 4, 7, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 8, 3, 4, 8, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 5, 4, 3, 10, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 5, 5, 3, 5, 7, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 9, 0, 4, 9, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 4, 0, 4, 4, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 0, 11, 2, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 4, 11, 2, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 2, 11, 0, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 2, 11, 4, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 1, 1, 6, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 1, 1, 7, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 2, 1, 7, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 3, 1, 6, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 3, 1, 7, structureBox);
            this.setBlockState(world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 1, 1, 5, structureBox);
            this.setBlockState(world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 2, 1, 6, structureBox);
            this.setBlockState(world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 3, 1, 5, structureBox);
            this.setBlockState(world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 1)), 1, 2, 7, structureBox);
            this.setBlockState(world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 0)), 3, 2, 7, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 3, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 4, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 4, 3, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 6, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 7, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 4, 6, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 4, 7, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 6, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 7, 0, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 6, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 7, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 3, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 4, 3, 6, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 3, 8, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.getOpposite()), 2, 4, 7, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.clockwiseY()), 1, 4, 6, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.counterClockwiseY()), 3, 4, 6, structureBox);
            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing), 2, 4, 5, structureBox);
            int i = this.postProcessBlockMetadata(Blocks.LADDER, 4);

            for (int j = 1; j <= 9; j++) {
                this.setBlockState(world, Blocks.LADDER.getStateFromMetadata(i), 3, j, 3, structureBox);
            }

            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 1, 0, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 2, 0, structureBox);
            this.placeWoodenDoor(world, structureBox, random, 2, 1, 0, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));
            if (this.getBlockState(world, 2, 0, -1, structureBox).getBlock().getMaterial() == Material.AIR
                && this.getBlockState(world, 2, -1, -1, structureBox).getBlock().getMaterial() != Material.AIR) {
                this.setBlockState(
                    world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 2, 0, -1, structureBox
                );
            }

            for (int k = 0; k < 9; k++) {
                for (int l = 0; l < 5; l++) {
                    this.fillAirColumnUp(world, l, 12, k, structureBox);
                    this.fillColumnDown(world, Blocks.COBBLESTONE.defaultState(), l, -1, k, structureBox);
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
            this.facing = direction;
            this.bounds = structureBox;
            this.length = Math.max(structureBox.getSpanX(), structureBox.getSpanZ());
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putInt("Length", this.length);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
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

            if (bl && random.nextInt(3) > 0 && this.facing != null) {
                switch (this.facing) {
                    case NORTH:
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

            if (bl && random.nextInt(3) > 0 && this.facing != null) {
                switch (this.facing) {
                    case NORTH:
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
            BlockState blockState = this.getBlockForVariant(Blocks.GRAVEL.defaultState());
            BlockState blockState2 = this.getBlockForVariant(Blocks.COBBLESTONE.defaultState());

            for (int i = this.bounds.minX; i <= this.bounds.maxX; i++) {
                for (int j = this.bounds.minZ; j <= this.bounds.maxZ; j++) {
                    BlockPos blockPos = new BlockPos(i, 64, j);
                    if (structureBox.contains(blockPos)) {
                        blockPos = world.getSurfaceHeight(blockPos).down();
                        world.setBlockState(blockPos, blockState, 2);
                        world.setBlockState(blockPos.down(), blockState2, 2);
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
            this.facing = direction;
            this.bounds = structureBox;
            this.terrace = random.nextBoolean();
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Terrace", this.terrace);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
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

            this.fillWithOutline(world, structureBox, 0, 0, 0, 4, 0, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 4, 0, 4, 4, 4, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 4, 1, 3, 4, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 0, 1, 0, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 0, 2, 0, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 0, 3, 0, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 4, 1, 0, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 4, 2, 0, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 4, 3, 0, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 0, 1, 4, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 0, 2, 4, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 0, 3, 4, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 4, 1, 4, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 4, 2, 4, structureBox);
            this.setBlockState(world, Blocks.COBBLESTONE.defaultState(), 4, 3, 4, structureBox);
            this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 1, 1, 4, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 4, 3, 3, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 2, 2, 4, structureBox);
            this.setBlockState(world, Blocks.GLASS_PANE.defaultState(), 4, 2, 2, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 1, 1, 0, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 1, 2, 0, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 1, 3, 0, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 2, 3, 0, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 3, 3, 0, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 3, 2, 0, structureBox);
            this.setBlockState(world, Blocks.PLANKS.defaultState(), 3, 1, 0, structureBox);
            if (this.getBlockState(world, 2, 0, -1, structureBox).getBlock().getMaterial() == Material.AIR
                && this.getBlockState(world, 2, -1, -1, structureBox).getBlock().getMaterial() != Material.AIR) {
                this.setBlockState(
                    world, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 2, 0, -1, structureBox
                );
            }

            this.fillWithOutline(world, structureBox, 1, 1, 1, 3, 3, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            if (this.terrace) {
                this.setBlockState(world, Blocks.FENCE.defaultState(), 0, 5, 0, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 5, 0, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 2, 5, 0, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 3, 5, 0, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 5, 0, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 0, 5, 4, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 5, 4, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 2, 5, 4, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 3, 5, 4, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 5, 4, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 5, 1, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 5, 2, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 5, 3, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 0, 5, 1, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 0, 5, 2, structureBox);
                this.setBlockState(world, Blocks.FENCE.defaultState(), 0, 5, 3, structureBox);
            }

            if (this.terrace) {
                int i = this.postProcessBlockMetadata(Blocks.LADDER, 3);
                this.setBlockState(world, Blocks.LADDER.getStateFromMetadata(i), 3, 1, 3, structureBox);
                this.setBlockState(world, Blocks.LADDER.getStateFromMetadata(i), 3, 2, 3, structureBox);
                this.setBlockState(world, Blocks.LADDER.getStateFromMetadata(i), 3, 3, 3, structureBox);
                this.setBlockState(world, Blocks.LADDER.getStateFromMetadata(i), 3, 4, 3, structureBox);
            }

            this.setBlockState(world, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing), 2, 3, 1, structureBox);

            for (int j = 0; j < 5; j++) {
                for (int k = 0; k < 5; k++) {
                    this.fillAirColumnUp(world, k, 6, j, structureBox);
                    this.fillColumnDown(world, Blocks.COBBLESTONE.defaultState(), k, -1, j, structureBox);
                }
            }

            this.spawnVillagers(world, structureBox, 1, 1, 2, 1);
            return true;
        }
    }

    public static class Start extends VillagePieces.Well {
        public BiomeSource biomeSource;
        public boolean isDesertVillage;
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
            Biome biome = biomeSource.getBiome(new BlockPos(j, 0, k), Biome.DEFAULT);
            this.isDesertVillage = biome == Biome.DESERT || biome == Biome.DESERT_HILLS;
            this.setDesert(this.isDesertVillage);
        }

        public BiomeSource getBiomeSource() {
            return this.biomeSource;
        }
    }

    abstract static class VillagePiece extends StructurePiece {
        protected int hpos = -1;
        private int villageCount;
        private boolean desert;

        public VillagePiece() {
        }

        protected VillagePiece(VillagePieces.Start start, int i) {
            super(i);
            if (start != null) {
                this.desert = start.isDesertVillage;
            }
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            nbtCompound.putInt("HPos", this.hpos);
            nbtCompound.putInt("VCount", this.villageCount);
            nbtCompound.putBoolean("Desert", this.desert);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            this.hpos = nbtCompound.getInt("HPos");
            this.villageCount = nbtCompound.getInt("VCount");
            this.desert = nbtCompound.getBoolean("Desert");
        }

        protected StructurePiece generatePieceLeft(VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j) {
            if (this.facing != null) {
                switch (this.facing) {
                    case NORTH:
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
            }

            return null;
        }

        protected StructurePiece generatePieceRight(VillagePieces.Start start, List<StructurePiece> list, Random random, int i, int j) {
            if (this.facing != null) {
                switch (this.facing) {
                    case NORTH:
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
            }

            return null;
        }

        protected int updateHeight(World world, StructureBox structureBox) {
            int i = 0;
            int j = 0;
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int k = this.bounds.minZ; k <= this.bounds.maxZ; k++) {
                for (int l = this.bounds.minX; l <= this.bounds.maxX; l++) {
                    mutable.set(l, 64, k);
                    if (structureBox.contains(mutable)) {
                        i += Math.max(world.getSurfaceHeight(mutable).getY(), world.dimension.getMinSpawnY());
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
                    VillagerEntity villagerEntity = new VillagerEntity(world);
                    villagerEntity.setPositionAndAngles(n + 0.5, o, p + 0.5, 0.0F, 0.0F);
                    villagerEntity.initialize(world.getLocalDifficulty(new BlockPos(villagerEntity)), null);
                    villagerEntity.setProfession(this.getVillagerProfession(m, villagerEntity.getProfession()));
                    world.addEntity(villagerEntity);
                }
            }
        }

        protected int getVillagerProfession(int i, int j) {
            return j;
        }

        protected BlockState getBlockForVariant(BlockState blockState) {
            if (this.desert) {
                if (blockState.getBlock() == Blocks.LOG || blockState.getBlock() == Blocks.LOG2) {
                    return Blocks.SANDSTONE.defaultState();
                }

                if (blockState.getBlock() == Blocks.COBBLESTONE) {
                    return Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.DEFAULT.getId());
                }

                if (blockState.getBlock() == Blocks.PLANKS) {
                    return Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock.Type.SMOOTH.getId());
                }

                if (blockState.getBlock() == Blocks.OAK_STAIRS) {
                    return Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, blockState.get(StairsBlock.FACING));
                }

                if (blockState.getBlock() == Blocks.STONE_STAIRS) {
                    return Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, blockState.get(StairsBlock.FACING));
                }

                if (blockState.getBlock() == Blocks.GRAVEL) {
                    return Blocks.SANDSTONE.defaultState();
                }
            }

            return blockState;
        }

        @Override
        protected void setBlockState(World world, BlockState blockState, int i, int j, int k, StructureBox structureBox) {
            BlockState blockState2 = this.getBlockForVariant(blockState);
            super.setBlockState(world, blockState2, i, j, k, structureBox);
        }

        @Override
        protected void fillWithOutline(
            World world, StructureBox structureBox, int i, int j, int k, int l, int m, int n, BlockState blockState, BlockState blockState2, boolean bl
        ) {
            BlockState blockState3 = this.getBlockForVariant(blockState);
            BlockState blockState4 = this.getBlockForVariant(blockState2);
            super.fillWithOutline(world, structureBox, i, j, k, l, m, n, blockState3, blockState4, bl);
        }

        @Override
        protected void fillColumnDown(World world, BlockState blockState, int i, int j, int k, StructureBox structureBox) {
            BlockState blockState2 = this.getBlockForVariant(blockState);
            super.fillColumnDown(world, blockState2, i, j, k, structureBox);
        }

        protected void setDesert(boolean bl) {
            this.desert = bl;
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
            this.facing = Direction.Plane.HORIZONTAL.pick(random);
            switch (this.facing) {
                case NORTH:
                case SOUTH:
                    this.bounds = new StructureBox(j, 64, k, j + 6 - 1, 78, k + 6 - 1);
                    break;
                default:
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

            this.fillWithOutline(world, structureBox, 1, 0, 1, 4, 12, 4, Blocks.COBBLESTONE.defaultState(), Blocks.FLOWING_WATER.defaultState(), false);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 12, 2, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 3, 12, 2, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 2, 12, 3, structureBox);
            this.setBlockState(world, Blocks.AIR.defaultState(), 3, 12, 3, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 13, 1, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 14, 1, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 13, 1, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 14, 1, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 13, 4, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 1, 14, 4, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 13, 4, structureBox);
            this.setBlockState(world, Blocks.FENCE.defaultState(), 4, 14, 4, structureBox);
            this.fillWithOutline(world, structureBox, 1, 15, 1, 4, 15, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);

            for (int i = 0; i <= 5; i++) {
                for (int j = 0; j <= 5; j++) {
                    if (j == 0 || j == 5 || i == 0 || i == 5) {
                        this.setBlockState(world, Blocks.GRAVEL.defaultState(), j, 11, i, structureBox);
                        this.fillAirColumnUp(world, j, 12, i, structureBox);
                    }
                }
            }

            return true;
        }
    }
}

