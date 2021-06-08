package net.minecraft.world.level.levelgen.feature.structures;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JigsawPlacement {
    static final Logger LOGGER = LogManager.getLogger();

    public static void addPieces(
        RegistryAccess registry,
        JigsawConfiguration config,
        JigsawPlacement.PieceFactory factory,
        ChunkGenerator chunkGenerator,
        StructureManager structureManager,
        BlockPos pos,
        StructurePieceAccessor pieces,
        Random random,
        boolean bl,
        boolean bl2,
        LevelHeightAccessor level
    ) {
        StructureFeature.bootstrap();
        List<PoolElementStructurePiece> list = Lists.newArrayList();
        Registry<StructureTemplatePool> registry2 = registry.registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY);
        Rotation rotation = Rotation.getRandom(random);
        StructureTemplatePool structureTemplatePool = config.startPool().get();
        StructurePoolElement structurePoolElement = structureTemplatePool.getRandomTemplate(random);
        if (structurePoolElement != EmptyPoolElement.INSTANCE) {
            PoolElementStructurePiece poolElementStructurePiece = factory.create(
                structureManager,
                structurePoolElement,
                pos,
                structurePoolElement.getGroundLevelDelta(),
                rotation,
                structurePoolElement.getBoundingBox(structureManager, pos, rotation)
            );
            BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
            int i = (boundingBox.maxX() + boundingBox.minX()) / 2;
            int j = (boundingBox.maxZ() + boundingBox.minZ()) / 2;
            int k;
            if (bl2) {
                k = pos.getY() + chunkGenerator.getFirstFreeHeight(i, j, Heightmap.Types.WORLD_SURFACE_WG, level);
            } else {
                k = pos.getY();
            }

            int m = boundingBox.minY() + poolElementStructurePiece.getGroundLevelDelta();
            poolElementStructurePiece.move(0, k - m, 0);
            list.add(poolElementStructurePiece);
            if (config.maxDepth() > 0) {
                int n = 80;
                AABB aABB = new AABB(i - 80, k - 80, j - 80, i + 80 + 1, k + 80 + 1, j + 80 + 1);
                JigsawPlacement.Placer placer = new JigsawPlacement.Placer(
                    registry2, config.maxDepth(), factory, chunkGenerator, structureManager, list, random
                );
                placer.placing
                    .addLast(
                        new JigsawPlacement.PieceState(
                            poolElementStructurePiece,
                            new MutableObject<>(Shapes.join(Shapes.create(aABB), Shapes.create(AABB.of(boundingBox)), BooleanOp.ONLY_FIRST)),
                            k + 80,
                            0
                        )
                    );

                while (!placer.placing.isEmpty()) {
                    JigsawPlacement.PieceState pieceState = placer.placing.removeFirst();
                    placer.tryPlacingChildren(pieceState.piece, pieceState.free, pieceState.boundsTop, pieceState.depth, bl, level);
                }

                list.forEach(pieces::addPiece);
            }
        }
    }

    public static void addPieces(
        RegistryAccess registry,
        PoolElementStructurePiece piece,
        int maxDepth,
        JigsawPlacement.PieceFactory factory,
        ChunkGenerator chunkGenerator,
        StructureManager structureManager,
        List<? super PoolElementStructurePiece> pieces,
        Random random,
        LevelHeightAccessor level
    ) {
        Registry<StructureTemplatePool> registry2 = registry.registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY);
        JigsawPlacement.Placer placer = new JigsawPlacement.Placer(registry2, maxDepth, factory, chunkGenerator, structureManager, pieces, random);
        placer.placing.addLast(new JigsawPlacement.PieceState(piece, new MutableObject<>(Shapes.INFINITY), 0, 0));

        while (!placer.placing.isEmpty()) {
            JigsawPlacement.PieceState pieceState = placer.placing.removeFirst();
            placer.tryPlacingChildren(pieceState.piece, pieceState.free, pieceState.boundsTop, pieceState.depth, false, level);
        }
    }

    public interface PieceFactory {
        PoolElementStructurePiece create(
            StructureManager structureManager, StructurePoolElement structurePoolElement, BlockPos blockPos, int i, Rotation rotation, BoundingBox boundingBox
        );
    }

    static final class PieceState {
        final PoolElementStructurePiece piece;
        final MutableObject<VoxelShape> free;
        final int boundsTop;
        final int depth;

        PieceState(PoolElementStructurePiece piece, MutableObject<VoxelShape> free, int boundsTop, int depth) {
            this.piece = piece;
            this.free = free;
            this.boundsTop = boundsTop;
            this.depth = depth;
        }
    }

    static final class Placer {
        private final Registry<StructureTemplatePool> pools;
        private final int maxDepth;
        private final JigsawPlacement.PieceFactory factory;
        private final ChunkGenerator chunkGenerator;
        private final StructureManager structureManager;
        private final List<? super PoolElementStructurePiece> pieces;
        private final Random random;
        final Deque<JigsawPlacement.PieceState> placing = Queues.newArrayDeque();

        Placer(
            Registry<StructureTemplatePool> pools,
            int maxDepth,
            JigsawPlacement.PieceFactory factory,
            ChunkGenerator chunkGenerator,
            StructureManager structureManager,
            List<? super PoolElementStructurePiece> pieces,
            Random random
        ) {
            this.pools = pools;
            this.maxDepth = maxDepth;
            this.factory = factory;
            this.chunkGenerator = chunkGenerator;
            this.structureManager = structureManager;
            this.pieces = pieces;
            this.random = random;
        }

        void tryPlacingChildren(
            PoolElementStructurePiece piece, MutableObject<VoxelShape> free, int boundsTop, int depth, boolean bl, LevelHeightAccessor level
        ) {
            StructurePoolElement structurePoolElement = piece.getElement();
            BlockPos blockPos = piece.getPosition();
            Rotation rotation = piece.getRotation();
            StructureTemplatePool.Projection projection = structurePoolElement.getProjection();
            boolean bl2 = projection == StructureTemplatePool.Projection.RIGID;
            MutableObject<VoxelShape> mutableObject = new MutableObject<>();
            BoundingBox boundingBox = piece.getBoundingBox();
            int i = boundingBox.minY();

            label137:
            for (StructureTemplate.StructureBlockInfo structureBlockInfo : structurePoolElement.getShuffledJigsawBlocks(
                this.structureManager, blockPos, rotation, this.random
            )) {
                Direction direction = JigsawBlock.getFrontFacing(structureBlockInfo.state);
                BlockPos blockPos2 = structureBlockInfo.pos;
                BlockPos blockPos3 = blockPos2.relative(direction);
                int j = blockPos2.getY() - i;
                int k = -1;
                ResourceLocation resourceLocation = new ResourceLocation(structureBlockInfo.nbt.getString("pool"));
                Optional<StructureTemplatePool> optional = this.pools.getOptional(resourceLocation);
                if (optional.isPresent() && (optional.get().size() != 0 || Objects.equals(resourceLocation, Pools.EMPTY.location()))) {
                    ResourceLocation resourceLocation2 = optional.get().getFallback();
                    Optional<StructureTemplatePool> optional2 = this.pools.getOptional(resourceLocation2);
                    if (optional2.isPresent() && (optional2.get().size() != 0 || Objects.equals(resourceLocation2, Pools.EMPTY.location()))) {
                        boolean bl3 = boundingBox.isInside(blockPos3);
                        MutableObject<VoxelShape> mutableObject2;
                        int l;
                        if (bl3) {
                            mutableObject2 = mutableObject;
                            l = i;
                            if (mutableObject.getValue() == null) {
                                mutableObject.setValue(Shapes.create(AABB.of(boundingBox)));
                            }
                        } else {
                            mutableObject2 = free;
                            l = boundsTop;
                        }

                        List<StructurePoolElement> list = Lists.newArrayList();
                        if (depth != this.maxDepth) {
                            list.addAll(optional.get().getShuffledTemplates(this.random));
                        }

                        list.addAll(optional2.get().getShuffledTemplates(this.random));

                        for (StructurePoolElement structurePoolElement2 : list) {
                            if (structurePoolElement2 == EmptyPoolElement.INSTANCE) {
                                break;
                            }

                            for (Rotation rotation2 : Rotation.getShuffled(this.random)) {
                                List<StructureTemplate.StructureBlockInfo> list2 = structurePoolElement2.getShuffledJigsawBlocks(
                                    this.structureManager, BlockPos.ZERO, rotation2, this.random
                                );
                                BoundingBox boundingBox2 = structurePoolElement2.getBoundingBox(this.structureManager, BlockPos.ZERO, rotation2);
                                int o;
                                if (bl && boundingBox2.getYSpan() <= 16) {
                                    o = list2.stream()
                                        .mapToInt(
                                            structureBlockInfox -> {
                                                if (!boundingBox2.isInside(
                                                    structureBlockInfox.pos.relative(JigsawBlock.getFrontFacing(structureBlockInfox.state))
                                                )) {
                                                    return 0;
                                                }

                                                ResourceLocation resourceLocationx = new ResourceLocation(structureBlockInfox.nbt.getString("pool"));
                                                Optional<StructureTemplatePool> optionalx = this.pools.getOptional(resourceLocationx);
                                                Optional<StructureTemplatePool> optional2x = optionalx.flatMap(
                                                    structureTemplatePool -> this.pools.getOptional(structureTemplatePool.getFallback())
                                                );
                                                int ix = optionalx.<Integer>map(
                                                        structureTemplatePool -> structureTemplatePool.getMaxSize(this.structureManager)
                                                    )
                                                    .orElse(0);
                                                int jx = optional2x.<Integer>map(
                                                        structureTemplatePool -> structureTemplatePool.getMaxSize(this.structureManager)
                                                    )
                                                    .orElse(0);
                                                return Math.max(ix, jx);
                                            }
                                        )
                                        .max()
                                        .orElse(0);
                                } else {
                                    o = 0;
                                }

                                for (StructureTemplate.StructureBlockInfo structureBlockInfo2 : list2) {
                                    if (JigsawBlock.canAttach(structureBlockInfo, structureBlockInfo2)) {
                                        BlockPos blockPos4 = structureBlockInfo2.pos;
                                        BlockPos blockPos5 = blockPos3.subtract(blockPos4);
                                        BoundingBox boundingBox3 = structurePoolElement2.getBoundingBox(this.structureManager, blockPos5, rotation2);
                                        int p = boundingBox3.minY();
                                        StructureTemplatePool.Projection projection2 = structurePoolElement2.getProjection();
                                        boolean bl4 = projection2 == StructureTemplatePool.Projection.RIGID;
                                        int q = blockPos4.getY();
                                        int r = j - q + JigsawBlock.getFrontFacing(structureBlockInfo.state).getStepY();
                                        int s;
                                        if (bl2 && bl4) {
                                            s = i + r;
                                        } else {
                                            if (k == -1) {
                                                k = this.chunkGenerator
                                                    .getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level);
                                            }

                                            s = k - q;
                                        }

                                        int u = s - p;
                                        BoundingBox boundingBox4 = boundingBox3.moved(0, u, 0);
                                        BlockPos blockPos6 = blockPos5.offset(0, u, 0);
                                        if (o > 0) {
                                            int v = Math.max(o + 1, boundingBox4.maxY() - boundingBox4.minY());
                                            boundingBox4.encapsulate(new BlockPos(boundingBox4.minX(), boundingBox4.minY() + v, boundingBox4.minZ()));
                                        }

                                        if (!Shapes.joinIsNotEmpty(
                                            mutableObject2.getValue(), Shapes.create(AABB.of(boundingBox4).deflate(0.25)), BooleanOp.ONLY_SECOND
                                        )) {
                                            mutableObject2.setValue(
                                                Shapes.joinUnoptimized(mutableObject2.getValue(), Shapes.create(AABB.of(boundingBox4)), BooleanOp.ONLY_FIRST)
                                            );
                                            int w = piece.getGroundLevelDelta();
                                            int x;
                                            if (bl4) {
                                                x = w - r;
                                            } else {
                                                x = structurePoolElement2.getGroundLevelDelta();
                                            }

                                            PoolElementStructurePiece poolElementStructurePiece = this.factory
                                                .create(this.structureManager, structurePoolElement2, blockPos6, x, rotation2, boundingBox4);
                                            int z;
                                            if (bl2) {
                                                z = i + j;
                                            } else if (bl4) {
                                                z = s + q;
                                            } else {
                                                if (k == -1) {
                                                    k = this.chunkGenerator
                                                        .getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level);
                                                }

                                                z = k + r / 2;
                                            }

                                            piece.addJunction(new JigsawJunction(blockPos3.getX(), z - j + w, blockPos3.getZ(), r, projection2));
                                            poolElementStructurePiece.addJunction(
                                                new JigsawJunction(blockPos2.getX(), z - q + x, blockPos2.getZ(), -r, projection)
                                            );
                                            this.pieces.add(poolElementStructurePiece);
                                            if (depth + 1 <= this.maxDepth) {
                                                this.placing.addLast(new JigsawPlacement.PieceState(poolElementStructurePiece, mutableObject2, l, depth + 1));
                                            }
                                            continue label137;
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        JigsawPlacement.LOGGER.warn("Empty or non-existent fallback pool: {}", resourceLocation2);
                    }
                } else {
                    JigsawPlacement.LOGGER.warn("Empty or non-existent pool: {}", resourceLocation);
                }
            }
        }
    }
}

