package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import net.minecraft.world.gen.structure.template.TemplateStructurePiece;

public class EndCityPieces {
    public static final StructureManager STRUCTURE_MANAGER = new StructureManager();
    private static final StructurePlaceSettings OVERWRITE = new StructurePlaceSettings().setIgnoreEntities(true);
    private static final StructurePlaceSettings INSERT = new StructurePlaceSettings().setIgnoreEntities(true).setIgnoredBlock(Blocks.AIR);
    private static final List<LootEntry> f_45123961 = Lists.newArrayList(
        new LootEntry(Items.DIAMOND, 0, 2, 7, 5),
        new LootEntry(Items.IRON_INGOT, 0, 4, 8, 10),
        new LootEntry(Items.GOLD_INGOT, 0, 2, 7, 15),
        new LootEntry(Items.EMERALD, 0, 2, 6, 2),
        new LootEntry(Items.BEETROOT_SEEDS, 0, 1, 10, 5),
        new LootEntry(Items.SADDLE, 0, 1, 1, 3),
        new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1),
        new LootEntry(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 1),
        new LootEntry(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    );
    private static final List<Item> f_24747491 = Lists.newArrayList(
        Items.DIAMOND_SWORD,
        Items.DIAMOND_BOOTS,
        Items.DIAMOND_CHESTPLATE,
        Items.DIAMOND_LEGGINGS,
        Items.DIAMOND_HELMET,
        Items.DIAMOND_PICKAXE,
        Items.DIAMOND_SHOVEL,
        Items.IRON_SWORD,
        Items.IRON_BOOTS,
        Items.IRON_CHESTPLATE,
        Items.IRON_LEGGINGS,
        Items.IRON_HELMET,
        Items.IRON_PICKAXE,
        Items.IRON_SHOVEL
    );
    private static final EndCityPieces.SectionGenerator HOUSE_TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
        @Override
        public void init() {
        }

        @Override
        public boolean generate(int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random) {
            if (i > 8) {
                return false;
            }

            BlockRotation blockRotation = endCityPiece.settings.getRotation();
            EndCityPieces.EndCityPiece endCityPiece2;
            list.add(endCityPiece2 = EndCityPieces.createPiece(endCityPiece, blockPos, "base_floor", blockRotation, true));
            int j = random.nextInt(3);
            if (j == 0) {
                list.add(EndCityPieces.createPiece(endCityPiece2, new BlockPos(-1, 4, -1), "base_roof", blockRotation, true));
            } else if (j == 1) {
                EndCityPieces.EndCityPiece var9;
                list.add(var9 = EndCityPieces.createPiece(endCityPiece2, new BlockPos(-1, 0, -1), "second_floor_2", blockRotation, false));
                list.add(endCityPiece2 = EndCityPieces.createPiece(var9, new BlockPos(-1, 8, -1), "second_roof", blockRotation, false));
                EndCityPieces.addChildren(EndCityPieces.TOWER_GENERATOR, i + 1, endCityPiece2, null, list, random);
            } else if (j == 2) {
                EndCityPieces.EndCityPiece var11;
                list.add(var11 = EndCityPieces.createPiece(endCityPiece2, new BlockPos(-1, 0, -1), "second_floor_2", blockRotation, false));
                list.add(endCityPiece2 = EndCityPieces.createPiece(var11, new BlockPos(-1, 4, -1), "third_floor_c", blockRotation, false));
                EndCityPieces.EndCityPiece var13;
                list.add(var13 = EndCityPieces.createPiece(endCityPiece2, new BlockPos(-1, 8, -1), "third_roof", blockRotation, true));
                EndCityPieces.addChildren(EndCityPieces.TOWER_GENERATOR, i + 1, var13, null, list, random);
            }

            return true;
        }
    };
    private static final List<Pair<BlockRotation, BlockPos>> TOWER_BRIDGES = Lists.newArrayList(
        new Pair<>(BlockRotation.NONE, new BlockPos(1, -1, 0)),
        new Pair<>(BlockRotation.CLOCKWISE_90, new BlockPos(6, -1, 1)),
        new Pair<>(BlockRotation.COUNTERCLOCKWISE_90, new BlockPos(0, -1, 5)),
        new Pair<>(BlockRotation.CLOCKWISE_180, new BlockPos(5, -1, 6))
    );
    private static final EndCityPieces.SectionGenerator TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
        @Override
        public void init() {
        }

        @Override
        public boolean generate(int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random) {
            BlockRotation blockRotation = endCityPiece.settings.getRotation();
            EndCityPieces.EndCityPiece endCityPiece2 = endCityPiece;
            EndCityPieces.EndCityPiece var13;
            list.add(
                var13 = EndCityPieces.createPiece(
                    endCityPiece2, new BlockPos(3 + random.nextInt(2), -3, 3 + random.nextInt(2)), "tower_base", blockRotation, true
                )
            );
            list.add(endCityPiece2 = EndCityPieces.createPiece(var13, new BlockPos(0, 7, 0), "tower_piece", blockRotation, true));
            EndCityPieces.EndCityPiece endCityPiece3 = random.nextInt(3) == 0 ? endCityPiece2 : null;
            int j = 1 + random.nextInt(3);

            for (int k = 0; k < j; k++) {
                list.add(endCityPiece2 = EndCityPieces.createPiece(endCityPiece2, new BlockPos(0, 4, 0), "tower_piece", blockRotation, true));
                if (k < j - 1 && random.nextBoolean()) {
                    endCityPiece3 = endCityPiece2;
                }
            }

            if (endCityPiece3 != null) {
                for (Pair<BlockRotation, BlockPos> pair : EndCityPieces.TOWER_BRIDGES) {
                    if (random.nextBoolean()) {
                        EndCityPieces.EndCityPiece endCityPiece4;
                        list.add(
                            endCityPiece4 = EndCityPieces.createPiece(endCityPiece3, pair.getRight(), "bridge_end", blockRotation.apply(pair.getLeft()), true)
                        );
                        EndCityPieces.addChildren(EndCityPieces.TOWER_BRIDGE_GENERATOR, i + 1, endCityPiece4, null, list, random);
                    }
                }

                list.add(EndCityPieces.createPiece(endCityPiece2, new BlockPos(-1, 4, -1), "tower_top", blockRotation, true));
            } else {
                if (i != 7) {
                    return EndCityPieces.addChildren(EndCityPieces.FAT_TOWER_GENERATOR, i + 1, endCityPiece2, null, list, random);
                }

                list.add(EndCityPieces.createPiece(endCityPiece2, new BlockPos(-1, 4, -1), "tower_top", blockRotation, true));
            }

            return true;
        }
    };
    private static final EndCityPieces.SectionGenerator TOWER_BRIDGE_GENERATOR = new EndCityPieces.SectionGenerator() {
        public boolean hasShip;

        @Override
        public void init() {
            this.hasShip = false;
        }

        @Override
        public boolean generate(int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random) {
            BlockRotation blockRotation = endCityPiece.settings.getRotation();
            int j = random.nextInt(4) + 1;
            EndCityPieces.EndCityPiece endCityPiece2;
            list.add(endCityPiece2 = EndCityPieces.createPiece(endCityPiece, new BlockPos(0, 0, -4), "bridge_piece", blockRotation, true));
            endCityPiece2.generationDepth = -1;
            int k = 0;

            for (int l = 0; l < j; l++) {
                if (random.nextBoolean()) {
                    list.add(endCityPiece2 = EndCityPieces.createPiece(endCityPiece2, new BlockPos(0, k, -4), "bridge_piece", blockRotation, true));
                    k = 0;
                } else {
                    if (random.nextBoolean()) {
                        list.add(endCityPiece2 = EndCityPieces.createPiece(endCityPiece2, new BlockPos(0, k, -4), "bridge_steep_stairs", blockRotation, true));
                    } else {
                        list.add(endCityPiece2 = EndCityPieces.createPiece(endCityPiece2, new BlockPos(0, k, -8), "bridge_gentle_stairs", blockRotation, true));
                    }

                    k = 4;
                }
            }

            if (!this.hasShip && random.nextInt(10 - i) == 0) {
                list.add(
                    EndCityPieces.createPiece(endCityPiece2, new BlockPos(-8 + random.nextInt(8), k, -70 + random.nextInt(10)), "ship", blockRotation, true)
                );
                this.hasShip = true;
            } else if (!EndCityPieces.addChildren(EndCityPieces.HOUSE_TOWER_GENERATOR, i + 1, endCityPiece2, new BlockPos(-3, k + 1, -11), list, random)) {
                return false;
            }

            EndCityPieces.EndCityPiece var11;
            list.add(
                var11 = EndCityPieces.createPiece(endCityPiece2, new BlockPos(4, k, 0), "bridge_end", blockRotation.apply(BlockRotation.CLOCKWISE_180), true)
            );
            var11.generationDepth = -1;
            return true;
        }
    };
    private static final List<Pair<BlockRotation, BlockPos>> FAT_TOWER_BRIDGES = Lists.newArrayList(
        new Pair<>(BlockRotation.NONE, new BlockPos(4, -1, 0)),
        new Pair<>(BlockRotation.CLOCKWISE_90, new BlockPos(12, -1, 4)),
        new Pair<>(BlockRotation.COUNTERCLOCKWISE_90, new BlockPos(0, -1, 8)),
        new Pair<>(BlockRotation.CLOCKWISE_180, new BlockPos(8, -1, 12))
    );
    private static final EndCityPieces.SectionGenerator FAT_TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
        @Override
        public void init() {
        }

        @Override
        public boolean generate(int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random) {
            BlockRotation blockRotation = endCityPiece.settings.getRotation();
            EndCityPieces.EndCityPiece endCityPiece2;
            list.add(endCityPiece2 = EndCityPieces.createPiece(endCityPiece, new BlockPos(-3, 4, -3), "fat_tower_base", blockRotation, true));
            EndCityPieces.EndCityPiece var12;
            list.add(var12 = EndCityPieces.createPiece(endCityPiece2, new BlockPos(0, 4, 0), "fat_tower_middle", blockRotation, true));

            for (int j = 0; j < 2 && random.nextInt(3) != 0; j++) {
                list.add(var12 = EndCityPieces.createPiece(var12, new BlockPos(0, 8, 0), "fat_tower_middle", blockRotation, true));

                for (Pair<BlockRotation, BlockPos> pair : EndCityPieces.FAT_TOWER_BRIDGES) {
                    if (random.nextBoolean()) {
                        EndCityPieces.EndCityPiece endCityPiece3;
                        list.add(endCityPiece3 = EndCityPieces.createPiece(var12, pair.getRight(), "bridge_end", blockRotation.apply(pair.getLeft()), true));
                        EndCityPieces.addChildren(EndCityPieces.TOWER_BRIDGE_GENERATOR, i + 1, endCityPiece3, null, list, random);
                    }
                }
            }

            list.add(EndCityPieces.createPiece(var12, new BlockPos(-2, 8, -2), "fat_tower_top", blockRotation, true));
            return true;
        }
    };

    public static void register() {
        StructureRegistry.registerPiece(EndCityPieces.EndCityPiece.class, "ECP");
    }

    private static EndCityPieces.EndCityPiece createPiece(
        EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, String string, BlockRotation blockRotation, boolean bl
    ) {
        EndCityPieces.EndCityPiece endCityPiece2 = new EndCityPieces.EndCityPiece(string, endCityPiece.pos, blockRotation, bl);
        BlockPos blockPos2 = endCityPiece.template.findConnectionPos(endCityPiece.settings, blockPos, endCityPiece2.settings, BlockPos.ORIGIN);
        endCityPiece2.move(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
        return endCityPiece2;
    }

    public static void startHouseTower(BlockPos blockPos, BlockRotation blockRotation, List<StructurePiece> list, Random random) {
        FAT_TOWER_GENERATOR.init();
        HOUSE_TOWER_GENERATOR.init();
        TOWER_BRIDGE_GENERATOR.init();
        TOWER_GENERATOR.init();
        EndCityPieces.EndCityPiece endCityPiece = new EndCityPieces.EndCityPiece("base_floor", blockPos, blockRotation, true);
        list.add(endCityPiece);
        EndCityPieces.EndCityPiece endCityPiece2;
        list.add(endCityPiece2 = createPiece(endCityPiece, new BlockPos(-1, 0, -1), "second_floor", blockRotation, false));
        EndCityPieces.EndCityPiece var6;
        list.add(var6 = createPiece(endCityPiece2, new BlockPos(-1, 4, -1), "third_floor", blockRotation, false));
        list.add(endCityPiece2 = createPiece(var6, new BlockPos(-1, 8, -1), "third_roof", blockRotation, true));
        addChildren(TOWER_GENERATOR, 1, endCityPiece2, null, list, random);
    }

    private static boolean addChildren(
        EndCityPieces.SectionGenerator sectionGenerator,
        int i,
        EndCityPieces.EndCityPiece endCityPiece,
        BlockPos blockPos,
        List<StructurePiece> list,
        Random random
    ) {
        if (i > 8) {
            return false;
        }

        List<StructurePiece> list2 = Lists.newArrayList();
        if (sectionGenerator.generate(i, endCityPiece, blockPos, list2, random)) {
            boolean bl = false;
            int j = random.nextInt();

            for (StructurePiece structurePiece : list2) {
                structurePiece.generationDepth = j;
                StructurePiece structurePiece2 = StructurePiece.getIntersectingPiece(list, structurePiece.getBounds());
                if (structurePiece2 != null && structurePiece2.generationDepth != endCityPiece.generationDepth) {
                    bl = true;
                    break;
                }
            }

            if (!bl) {
                list.addAll(list2);
                return true;
            }
        }

        return false;
    }

    public static class EndCityPiece extends TemplateStructurePiece {
        private String name;
        private BlockRotation rotation;
        private boolean overwrite;

        public EndCityPiece() {
        }

        public EndCityPiece(String string, BlockPos blockPos, BlockRotation blockRotation, boolean bl) {
            super(0);
            this.name = string;
            this.rotation = blockRotation;
            this.overwrite = bl;
            this.load(blockPos);
        }

        private void load(BlockPos blockPos) {
            StructureTemplate structureTemplate = EndCityPieces.STRUCTURE_MANAGER.getStructure(null, new Identifier("endcity/" + this.name));
            StructurePlaceSettings structurePlaceSettings;
            if (this.overwrite) {
                structurePlaceSettings = EndCityPieces.OVERWRITE.copy().setRotation(this.rotation);
            } else {
                structurePlaceSettings = EndCityPieces.INSERT.copy().setRotation(this.rotation);
            }

            this.setup(structureTemplate, blockPos, structurePlaceSettings);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putString("Template", this.name);
            nbtCompound.putString("Rot", this.rotation.name());
            nbtCompound.putBoolean("OW", this.overwrite);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
            this.name = nbtCompound.getString("Template");
            this.rotation = BlockRotation.valueOf(nbtCompound.getString("Rot"));
            this.overwrite = nbtCompound.getBoolean("OW");
            this.load(this.pos);
        }

        @Override
        protected void handleDataMarker(String string, BlockPos blockPos, World world, Random random, StructureBox structureBox) {
            if (string.startsWith("Chest")) {
                BlockPos blockPos2 = blockPos.down();
                if (structureBox.contains(blockPos2)) {
                    BlockEntity blockEntity = world.getBlockEntity(blockPos2);
                    if (blockEntity instanceof ChestBlockEntity) {
                        List<LootEntry> list = Lists.newArrayList(EndCityPieces.f_45123961);

                        for (Item item : EndCityPieces.f_24747491) {
                            list.add(new LootEntry(EnchantmentHelper.addRandomEnchantment(random, new ItemStack(item), 20 + random.nextInt(20), true), 1, 1, 3));
                        }

                        LootEntry.addLoot(random, list, (ChestBlockEntity)blockEntity, 2 + random.nextInt(5));
                    }
                }
            } else if (string.startsWith("Sentry")) {
                ShulkerEntity shulkerEntity = new ShulkerEntity(world);
                shulkerEntity.setPosition(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
                shulkerEntity.setShulkerPos(blockPos);
                world.addEntity(shulkerEntity);
            } else if (string.startsWith("Elytra")) {
                ItemFrameEntity itemFrameEntity = new ItemFrameEntity(world, blockPos, this.rotation.apply(Direction.SOUTH));
                itemFrameEntity.setDisplayItem(new ItemStack(Items.ELYTRA));
                world.addEntity(itemFrameEntity);
            }
        }
    }

    interface SectionGenerator {
        void init();

        boolean generate(int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random);
    }
}

