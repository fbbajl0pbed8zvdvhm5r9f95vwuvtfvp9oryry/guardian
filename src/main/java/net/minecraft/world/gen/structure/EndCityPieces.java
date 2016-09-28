package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import net.minecraft.world.gen.structure.template.TemplateStructurePiece;

public class EndCityPieces {
    private static final StructurePlaceSettings OVERWRITE = new StructurePlaceSettings().setIgnoreEntities(true);
    private static final StructurePlaceSettings INSERT = new StructurePlaceSettings().setIgnoreEntities(true).setIgnoredBlock(Blocks.AIR);
    private static final EndCityPieces.SectionGenerator HOUSE_TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
        @Override
        public void init() {
        }

        @Override
        public boolean generate(
            StructureManager structureManager, int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random
        ) {
            if (i > 8) {
                return false;
            }

            BlockRotation blockRotation = endCityPiece.settings.getRotation();
            EndCityPieces.EndCityPiece endCityPiece2 = EndCityPieces.add(
                list, EndCityPieces.createPiece(structureManager, endCityPiece, blockPos, "base_floor", blockRotation, true)
            );
            int j = random.nextInt(3);
            if (j == 0) {
                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(-1, 4, -1), "base_roof", blockRotation, true)
                );
            } else if (j == 1) {
                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(-1, 0, -1), "second_floor_2", blockRotation, false)
                );
                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(-1, 8, -1), "second_roof", blockRotation, false)
                );
                EndCityPieces.addChildren(structureManager, EndCityPieces.TOWER_GENERATOR, i + 1, endCityPiece2, null, list, random);
            } else if (j == 2) {
                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(-1, 0, -1), "second_floor_2", blockRotation, false)
                );
                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(-1, 4, -1), "third_floor_c", blockRotation, false)
                );
                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(-1, 8, -1), "third_roof", blockRotation, true)
                );
                EndCityPieces.addChildren(structureManager, EndCityPieces.TOWER_GENERATOR, i + 1, endCityPiece2, null, list, random);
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
        public boolean generate(
            StructureManager structureManager, int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random
        ) {
            BlockRotation blockRotation = endCityPiece.settings.getRotation();
            EndCityPieces.EndCityPiece endCityPiece2 = endCityPiece;
            endCityPiece2 = EndCityPieces.add(
                list,
                EndCityPieces.createPiece(
                    structureManager, endCityPiece2, new BlockPos(3 + random.nextInt(2), -3, 3 + random.nextInt(2)), "tower_base", blockRotation, true
                )
            );
            endCityPiece2 = EndCityPieces.add(
                list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(0, 7, 0), "tower_piece", blockRotation, true)
            );
            EndCityPieces.EndCityPiece endCityPiece3 = random.nextInt(3) == 0 ? endCityPiece2 : null;
            int j = 1 + random.nextInt(3);

            for (int k = 0; k < j; k++) {
                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(0, 4, 0), "tower_piece", blockRotation, true)
                );
                if (k < j - 1 && random.nextBoolean()) {
                    endCityPiece3 = endCityPiece2;
                }
            }

            if (endCityPiece3 != null) {
                for (Pair<BlockRotation, BlockPos> pair : EndCityPieces.TOWER_BRIDGES) {
                    if (random.nextBoolean()) {
                        EndCityPieces.EndCityPiece endCityPiece4 = EndCityPieces.add(
                            list,
                            EndCityPieces.createPiece(structureManager, endCityPiece3, pair.getRight(), "bridge_end", blockRotation.apply(pair.getLeft()), true)
                        );
                        EndCityPieces.addChildren(structureManager, EndCityPieces.TOWER_BRIDGE_GENERATOR, i + 1, endCityPiece4, null, list, random);
                    }
                }

                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(-1, 4, -1), "tower_top", blockRotation, true)
                );
            } else {
                if (i != 7) {
                    return EndCityPieces.addChildren(structureManager, EndCityPieces.FAT_TOWER_GENERATOR, i + 1, endCityPiece2, null, list, random);
                }

                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(-1, 4, -1), "tower_top", blockRotation, true)
                );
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
        public boolean generate(
            StructureManager structureManager, int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random
        ) {
            BlockRotation blockRotation = endCityPiece.settings.getRotation();
            int j = random.nextInt(4) + 1;
            EndCityPieces.EndCityPiece endCityPiece2 = EndCityPieces.add(
                list, EndCityPieces.createPiece(structureManager, endCityPiece, new BlockPos(0, 0, -4), "bridge_piece", blockRotation, true)
            );
            endCityPiece2.generationDepth = -1;
            int k = 0;

            for (int l = 0; l < j; l++) {
                if (random.nextBoolean()) {
                    endCityPiece2 = EndCityPieces.add(
                        list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(0, k, -4), "bridge_piece", blockRotation, true)
                    );
                    k = 0;
                } else {
                    if (random.nextBoolean()) {
                        endCityPiece2 = EndCityPieces.add(
                            list,
                            EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(0, k, -4), "bridge_steep_stairs", blockRotation, true)
                        );
                    } else {
                        endCityPiece2 = EndCityPieces.add(
                            list,
                            EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(0, k, -8), "bridge_gentle_stairs", blockRotation, true)
                        );
                    }

                    k = 4;
                }
            }

            if (!this.hasShip && random.nextInt(10 - i) == 0) {
                EndCityPieces.add(
                    list,
                    EndCityPieces.createPiece(
                        structureManager, endCityPiece2, new BlockPos(-8 + random.nextInt(8), k, -70 + random.nextInt(10)), "ship", blockRotation, true
                    )
                );
                this.hasShip = true;
            } else if (!EndCityPieces.addChildren(
                structureManager, EndCityPieces.HOUSE_TOWER_GENERATOR, i + 1, endCityPiece2, new BlockPos(-3, k + 1, -11), list, random
            )) {
                return false;
            }

            endCityPiece2 = EndCityPieces.add(
                list,
                EndCityPieces.createPiece(
                    structureManager, endCityPiece2, new BlockPos(4, k, 0), "bridge_end", blockRotation.apply(BlockRotation.CLOCKWISE_180), true
                )
            );
            endCityPiece2.generationDepth = -1;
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
        public boolean generate(
            StructureManager structureManager, int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random
        ) {
            BlockRotation blockRotation = endCityPiece.settings.getRotation();
            EndCityPieces.EndCityPiece endCityPiece2 = EndCityPieces.add(
                list, EndCityPieces.createPiece(structureManager, endCityPiece, new BlockPos(-3, 4, -3), "fat_tower_base", blockRotation, true)
            );
            endCityPiece2 = EndCityPieces.add(
                list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(0, 4, 0), "fat_tower_middle", blockRotation, true)
            );

            for (int j = 0; j < 2 && random.nextInt(3) != 0; j++) {
                endCityPiece2 = EndCityPieces.add(
                    list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(0, 8, 0), "fat_tower_middle", blockRotation, true)
                );

                for (Pair<BlockRotation, BlockPos> pair : EndCityPieces.FAT_TOWER_BRIDGES) {
                    if (random.nextBoolean()) {
                        EndCityPieces.EndCityPiece endCityPiece3 = EndCityPieces.add(
                            list,
                            EndCityPieces.createPiece(structureManager, endCityPiece2, pair.getRight(), "bridge_end", blockRotation.apply(pair.getLeft()), true)
                        );
                        EndCityPieces.addChildren(structureManager, EndCityPieces.TOWER_BRIDGE_GENERATOR, i + 1, endCityPiece3, null, list, random);
                    }
                }
            }

            endCityPiece2 = EndCityPieces.add(
                list, EndCityPieces.createPiece(structureManager, endCityPiece2, new BlockPos(-2, 8, -2), "fat_tower_top", blockRotation, true)
            );
            return true;
        }
    };

    public static void register() {
        StructureRegistry.registerPiece(EndCityPieces.EndCityPiece.class, "ECP");
    }

    private static EndCityPieces.EndCityPiece createPiece(
        StructureManager structureManager, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, String string, BlockRotation blockRotation, boolean bl
    ) {
        EndCityPieces.EndCityPiece endCityPiece2 = new EndCityPieces.EndCityPiece(structureManager, string, endCityPiece.pos, blockRotation, bl);
        BlockPos blockPos2 = endCityPiece.template.findConnectionPos(endCityPiece.settings, blockPos, endCityPiece2.settings, BlockPos.ORIGIN);
        endCityPiece2.move(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
        return endCityPiece2;
    }

    public static void startHouseTower(
        StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, List<StructurePiece> list, Random random
    ) {
        FAT_TOWER_GENERATOR.init();
        HOUSE_TOWER_GENERATOR.init();
        TOWER_BRIDGE_GENERATOR.init();
        TOWER_GENERATOR.init();
        EndCityPieces.EndCityPiece endCityPiece = add(list, new EndCityPieces.EndCityPiece(structureManager, "base_floor", blockPos, blockRotation, true));
        endCityPiece = add(list, createPiece(structureManager, endCityPiece, new BlockPos(-1, 0, -1), "second_floor", blockRotation, false));
        endCityPiece = add(list, createPiece(structureManager, endCityPiece, new BlockPos(-1, 4, -1), "third_floor", blockRotation, false));
        endCityPiece = add(list, createPiece(structureManager, endCityPiece, new BlockPos(-1, 8, -1), "third_roof", blockRotation, true));
        addChildren(structureManager, TOWER_GENERATOR, 1, endCityPiece, null, list, random);
    }

    private static EndCityPieces.EndCityPiece add(List<StructurePiece> list, EndCityPieces.EndCityPiece endCityPiece) {
        list.add(endCityPiece);
        return endCityPiece;
    }

    private static boolean addChildren(
        StructureManager structureManager,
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
        if (sectionGenerator.generate(structureManager, i, endCityPiece, blockPos, list2, random)) {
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

        public EndCityPiece(StructureManager structureManager, String string, BlockPos blockPos, BlockRotation blockRotation, boolean bl) {
            super(0);
            this.name = string;
            this.pos = blockPos;
            this.rotation = blockRotation;
            this.overwrite = bl;
            this.load(structureManager);
        }

        private void load(StructureManager structureManager) {
            StructureTemplate structureTemplate = structureManager.getOrCreate(null, new Identifier("endcity/" + this.name));
            StructurePlaceSettings structurePlaceSettings = (this.overwrite ? EndCityPieces.OVERWRITE : EndCityPieces.INSERT).copy().setRotation(this.rotation);
            this.setup(structureTemplate, this.pos, structurePlaceSettings);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putString("Template", this.name);
            nbtCompound.putString("Rot", this.rotation.name());
            nbtCompound.putBoolean("OW", this.overwrite);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.name = nbtCompound.getString("Template");
            this.rotation = BlockRotation.valueOf(nbtCompound.getString("Rot"));
            this.overwrite = nbtCompound.getBoolean("OW");
            this.load(structureManager);
        }

        @Override
        protected void handleDataMarker(String string, BlockPos blockPos, World world, Random random, StructureBox structureBox) {
            if (string.startsWith("Chest")) {
                BlockPos blockPos2 = blockPos.down();
                if (structureBox.contains(blockPos2)) {
                    BlockEntity blockEntity = world.getBlockEntity(blockPos2);
                    if (blockEntity instanceof ChestBlockEntity) {
                        ((ChestBlockEntity)blockEntity).setLootTable(BuiltInLootTables.END_CITY_TREASURE, random.nextLong());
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

        boolean generate(
            StructureManager structureManager, int i, EndCityPieces.EndCityPiece endCityPiece, BlockPos blockPos, List<StructurePiece> list, Random random
        );
    }
}

