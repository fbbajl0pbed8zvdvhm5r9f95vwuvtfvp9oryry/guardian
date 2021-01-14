package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class EndCityPieces {
    private static final StructurePlaceSettings OVERWRITE = new StructurePlaceSettings()
        .setIgnoreEntities(true)
        .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
    private static final StructurePlaceSettings INSERT = new StructurePlaceSettings()
        .setIgnoreEntities(true)
        .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
    private static final EndCityPieces.SectionGenerator HOUSE_TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
        @Override
        public void init() {
        }

        @Override
        public boolean generate(
            StructureManager structureManager, int counter, EndCityPieces.EndCityPiece piece, BlockPos startPos, List<StructurePiece> pieces, Random random
        ) {
            if (counter > 8) {
                return false;
            }

            Rotation rotation = piece.placeSettings.getRotation();
            EndCityPieces.EndCityPiece endCityPiece = EndCityPieces.addHelper(
                pieces, EndCityPieces.addPiece(structureManager, piece, startPos, "base_floor", rotation, true)
            );
            int i = random.nextInt(3);
            if (i == 0) {
                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(-1, 4, -1), "base_roof", rotation, true)
                );
            } else if (i == 1) {
                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(-1, 0, -1), "second_floor_2", rotation, false)
                );
                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(-1, 8, -1), "second_roof", rotation, false)
                );
                EndCityPieces.recursiveChildren(structureManager, EndCityPieces.TOWER_GENERATOR, counter + 1, endCityPiece, null, pieces, random);
            } else if (i == 2) {
                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(-1, 0, -1), "second_floor_2", rotation, false)
                );
                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(-1, 4, -1), "third_floor_2", rotation, false)
                );
                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(-1, 8, -1), "third_roof", rotation, true)
                );
                EndCityPieces.recursiveChildren(structureManager, EndCityPieces.TOWER_GENERATOR, counter + 1, endCityPiece, null, pieces, random);
            }

            return true;
        }
    };
    private static final List<Tuple<Rotation, BlockPos>> TOWER_BRIDGES = Lists.newArrayList(
        new Tuple<>(Rotation.NONE, new BlockPos(1, -1, 0)),
        new Tuple<>(Rotation.CLOCKWISE_90, new BlockPos(6, -1, 1)),
        new Tuple<>(Rotation.COUNTERCLOCKWISE_90, new BlockPos(0, -1, 5)),
        new Tuple<>(Rotation.CLOCKWISE_180, new BlockPos(5, -1, 6))
    );
    private static final EndCityPieces.SectionGenerator TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
        @Override
        public void init() {
        }

        @Override
        public boolean generate(
            StructureManager structureManager, int counter, EndCityPieces.EndCityPiece piece, BlockPos startPos, List<StructurePiece> pieces, Random random
        ) {
            Rotation rotation = piece.placeSettings.getRotation();
            EndCityPieces.EndCityPiece endCityPiece = piece;
            endCityPiece = EndCityPieces.addHelper(
                pieces,
                EndCityPieces.addPiece(
                    structureManager, endCityPiece, new BlockPos(3 + random.nextInt(2), -3, 3 + random.nextInt(2)), "tower_base", rotation, true
                )
            );
            endCityPiece = EndCityPieces.addHelper(
                pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(0, 7, 0), "tower_piece", rotation, true)
            );
            EndCityPieces.EndCityPiece endCityPiece2 = random.nextInt(3) == 0 ? endCityPiece : null;
            int i = 1 + random.nextInt(3);

            for (int j = 0; j < i; j++) {
                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(0, 4, 0), "tower_piece", rotation, true)
                );
                if (j < i - 1 && random.nextBoolean()) {
                    endCityPiece2 = endCityPiece;
                }
            }

            if (endCityPiece2 != null) {
                for (Tuple<Rotation, BlockPos> tuple : EndCityPieces.TOWER_BRIDGES) {
                    if (random.nextBoolean()) {
                        EndCityPieces.EndCityPiece endCityPiece3 = EndCityPieces.addHelper(
                            pieces,
                            EndCityPieces.addPiece(structureManager, endCityPiece2, tuple.getB(), "bridge_end", rotation.getRotated(tuple.getA()), true)
                        );
                        EndCityPieces.recursiveChildren(
                            structureManager, EndCityPieces.TOWER_BRIDGE_GENERATOR, counter + 1, endCityPiece3, null, pieces, random
                        );
                    }
                }

                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(-1, 4, -1), "tower_top", rotation, true)
                );
            } else {
                if (counter != 7) {
                    return EndCityPieces.recursiveChildren(structureManager, EndCityPieces.FAT_TOWER_GENERATOR, counter + 1, endCityPiece, null, pieces, random);
                }

                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(-1, 4, -1), "tower_top", rotation, true)
                );
            }

            return true;
        }
    };
    private static final EndCityPieces.SectionGenerator TOWER_BRIDGE_GENERATOR = new EndCityPieces.SectionGenerator() {
        public boolean shipCreated;

        @Override
        public void init() {
            this.shipCreated = false;
        }

        @Override
        public boolean generate(
            StructureManager structureManager, int counter, EndCityPieces.EndCityPiece piece, BlockPos startPos, List<StructurePiece> pieces, Random random
        ) {
            Rotation rotation = piece.placeSettings.getRotation();
            int i = random.nextInt(4) + 1;
            EndCityPieces.EndCityPiece endCityPiece = EndCityPieces.addHelper(
                pieces, EndCityPieces.addPiece(structureManager, piece, new BlockPos(0, 0, -4), "bridge_piece", rotation, true)
            );
            endCityPiece.genDepth = -1;
            int j = 0;

            for (int k = 0; k < i; k++) {
                if (random.nextBoolean()) {
                    endCityPiece = EndCityPieces.addHelper(
                        pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(0, j, -4), "bridge_piece", rotation, true)
                    );
                    j = 0;
                } else {
                    if (random.nextBoolean()) {
                        endCityPiece = EndCityPieces.addHelper(
                            pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(0, j, -4), "bridge_steep_stairs", rotation, true)
                        );
                    } else {
                        endCityPiece = EndCityPieces.addHelper(
                            pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(0, j, -8), "bridge_gentle_stairs", rotation, true)
                        );
                    }

                    j = 4;
                }
            }

            if (!this.shipCreated && random.nextInt(10 - counter) == 0) {
                EndCityPieces.addHelper(
                    pieces,
                    EndCityPieces.addPiece(
                        structureManager, endCityPiece, new BlockPos(-8 + random.nextInt(8), j, -70 + random.nextInt(10)), "ship", rotation, true
                    )
                );
                this.shipCreated = true;
            } else if (!EndCityPieces.recursiveChildren(
                structureManager, EndCityPieces.HOUSE_TOWER_GENERATOR, counter + 1, endCityPiece, new BlockPos(-3, j + 1, -11), pieces, random
            )) {
                return false;
            }

            endCityPiece = EndCityPieces.addHelper(
                pieces,
                EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(4, j, 0), "bridge_end", rotation.getRotated(Rotation.CLOCKWISE_180), true)
            );
            endCityPiece.genDepth = -1;
            return true;
        }
    };
    private static final List<Tuple<Rotation, BlockPos>> FAT_TOWER_BRIDGES = Lists.newArrayList(
        new Tuple<>(Rotation.NONE, new BlockPos(4, -1, 0)),
        new Tuple<>(Rotation.CLOCKWISE_90, new BlockPos(12, -1, 4)),
        new Tuple<>(Rotation.COUNTERCLOCKWISE_90, new BlockPos(0, -1, 8)),
        new Tuple<>(Rotation.CLOCKWISE_180, new BlockPos(8, -1, 12))
    );
    private static final EndCityPieces.SectionGenerator FAT_TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
        @Override
        public void init() {
        }

        @Override
        public boolean generate(
            StructureManager structureManager, int counter, EndCityPieces.EndCityPiece piece, BlockPos startPos, List<StructurePiece> pieces, Random random
        ) {
            Rotation rotation = piece.placeSettings.getRotation();
            EndCityPieces.EndCityPiece endCityPiece = EndCityPieces.addHelper(
                pieces, EndCityPieces.addPiece(structureManager, piece, new BlockPos(-3, 4, -3), "fat_tower_base", rotation, true)
            );
            endCityPiece = EndCityPieces.addHelper(
                pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(0, 4, 0), "fat_tower_middle", rotation, true)
            );

            for (int i = 0; i < 2 && random.nextInt(3) != 0; i++) {
                endCityPiece = EndCityPieces.addHelper(
                    pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(0, 8, 0), "fat_tower_middle", rotation, true)
                );

                for (Tuple<Rotation, BlockPos> tuple : EndCityPieces.FAT_TOWER_BRIDGES) {
                    if (random.nextBoolean()) {
                        EndCityPieces.EndCityPiece endCityPiece2 = EndCityPieces.addHelper(
                            pieces, EndCityPieces.addPiece(structureManager, endCityPiece, tuple.getB(), "bridge_end", rotation.getRotated(tuple.getA()), true)
                        );
                        EndCityPieces.recursiveChildren(
                            structureManager, EndCityPieces.TOWER_BRIDGE_GENERATOR, counter + 1, endCityPiece2, null, pieces, random
                        );
                    }
                }
            }

            endCityPiece = EndCityPieces.addHelper(
                pieces, EndCityPieces.addPiece(structureManager, endCityPiece, new BlockPos(-2, 8, -2), "fat_tower_top", rotation, true)
            );
            return true;
        }
    };

    private static EndCityPieces.EndCityPiece addPiece(
        StructureManager structureManager, EndCityPieces.EndCityPiece piece, BlockPos pos, String name, Rotation rotation, boolean overwrite
    ) {
        EndCityPieces.EndCityPiece endCityPiece = new EndCityPieces.EndCityPiece(structureManager, name, piece.templatePosition, rotation, overwrite);
        BlockPos blockPos = piece.template.calculateConnectedPosition(piece.placeSettings, pos, endCityPiece.placeSettings, BlockPos.ZERO);
        endCityPiece.move(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        return endCityPiece;
    }

    public static void startHouseTower(StructureManager structureManager, BlockPos pos, Rotation rotation, List<StructurePiece> pieces, Random random) {
        FAT_TOWER_GENERATOR.init();
        HOUSE_TOWER_GENERATOR.init();
        TOWER_BRIDGE_GENERATOR.init();
        TOWER_GENERATOR.init();
        EndCityPieces.EndCityPiece endCityPiece = addHelper(pieces, new EndCityPieces.EndCityPiece(structureManager, "base_floor", pos, rotation, true));
        endCityPiece = addHelper(pieces, addPiece(structureManager, endCityPiece, new BlockPos(-1, 0, -1), "second_floor_1", rotation, false));
        endCityPiece = addHelper(pieces, addPiece(structureManager, endCityPiece, new BlockPos(-1, 4, -1), "third_floor_1", rotation, false));
        endCityPiece = addHelper(pieces, addPiece(structureManager, endCityPiece, new BlockPos(-1, 8, -1), "third_roof", rotation, true));
        recursiveChildren(structureManager, TOWER_GENERATOR, 1, endCityPiece, null, pieces, random);
    }

    private static EndCityPieces.EndCityPiece addHelper(List<StructurePiece> pieces, EndCityPieces.EndCityPiece piece) {
        pieces.add(piece);
        return piece;
    }

    private static boolean recursiveChildren(
        StructureManager structureManager,
        EndCityPieces.SectionGenerator sectionGenerator,
        int counter,
        EndCityPieces.EndCityPiece piece,
        BlockPos startPos,
        List<StructurePiece> pieces,
        Random random
    ) {
        if (counter > 8) {
            return false;
        }

        List<StructurePiece> list = Lists.newArrayList();
        if (sectionGenerator.generate(structureManager, counter, piece, startPos, list, random)) {
            boolean bl = false;
            int i = random.nextInt();

            for (StructurePiece structurePiece : list) {
                structurePiece.genDepth = i;
                StructurePiece structurePiece2 = StructurePiece.findCollisionPiece(pieces, structurePiece.getBoundingBox());
                if (structurePiece2 != null && structurePiece2.genDepth != piece.genDepth) {
                    bl = true;
                    break;
                }
            }

            if (!bl) {
                pieces.addAll(list);
                return true;
            }
        }

        return false;
    }

    public static class EndCityPiece extends TemplateStructurePiece {
        private final String templateName;
        private final Rotation rotation;
        private final boolean overwrite;

        public EndCityPiece(StructureManager structureManager, String name, BlockPos pos, Rotation rotation, boolean bl) {
            super(StructurePieceType.END_CITY_PIECE, 0);
            this.templateName = name;
            this.templatePosition = pos;
            this.rotation = rotation;
            this.overwrite = bl;
            this.loadTemplate(structureManager);
        }

        public EndCityPiece(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.END_CITY_PIECE, compoundTag);
            this.templateName = compoundTag.getString("Template");
            this.rotation = Rotation.valueOf(compoundTag.getString("Rot"));
            this.overwrite = compoundTag.getBoolean("OW");
            this.loadTemplate(structureManager);
        }

        private void loadTemplate(StructureManager structureManager) {
            StructureTemplate structureTemplate = structureManager.getOrCreate(new ResourceLocation("end_city/" + this.templateName));
            StructurePlaceSettings structurePlaceSettings = (this.overwrite ? EndCityPieces.OVERWRITE : EndCityPieces.INSERT).copy().setRotation(this.rotation);
            this.setup(structureTemplate, this.templatePosition, structurePlaceSettings);
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            compoundTag.putString("Template", this.templateName);
            compoundTag.putString("Rot", this.rotation.name());
            compoundTag.putBoolean("OW", this.overwrite);
        }

        @Override
        protected void handleDataMarker(String function, BlockPos pos, ServerLevelAccessor level, Random random, BoundingBox sbb) {
            if (function.startsWith("Chest")) {
                BlockPos blockPos = pos.below();
                if (sbb.isInside(blockPos)) {
                    RandomizableContainerBlockEntity.setLootTable(level, random, blockPos, BuiltInLootTables.END_CITY_TREASURE);
                }
            } else if (function.startsWith("Sentry")) {
                Shulker shulker = EntityType.SHULKER.create(level.getLevel());
                shulker.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                shulker.setAttachPosition(pos);
                level.addFreshEntity(shulker);
            } else if (function.startsWith("Elytra")) {
                ItemFrame itemFrame = new ItemFrame(level.getLevel(), pos, this.rotation.rotate(Direction.SOUTH));
                itemFrame.setItem(new ItemStack(Items.ELYTRA), false);
                level.addFreshEntity(itemFrame);
            }
        }
    }

    interface SectionGenerator {
        void init();

        boolean generate(
            StructureManager structureManager, int counter, EndCityPieces.EndCityPiece piece, BlockPos startPos, List<StructurePiece> pieces, Random random
        );
    }
}

