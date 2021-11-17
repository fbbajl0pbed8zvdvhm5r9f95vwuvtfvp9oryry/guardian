package net.minecraft.structure.pool;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.class_6834;
import net.minecraft.block.JigsawBlock;
import net.minecraft.structure.JigsawJunction;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.Structure;
import net.minecraft.structure.StructureManager;
import net.minecraft.structure.StructurePiecesGenerator;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.feature.StructureFeature;
import net.minecraft.world.gen.feature.StructurePoolFeatureConfig;
import net.minecraft.world.gen.random.AtomicSimpleRandom;
import net.minecraft.world.gen.random.ChunkRandom;
import org.apache.commons.lang3.mutable.MutableObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructurePoolBasedGenerator {
    static final Logger LOGGER = LogManager.getLogger();

    public static Optional<StructurePiecesGenerator<StructurePoolFeatureConfig>> generate(
        class_6834.class_6835<StructurePoolFeatureConfig> record,
        StructurePoolBasedGenerator.PieceFactory pieceFactory,
        BlockPos blockPos,
        boolean bl,
        boolean bl2
    ) {
        ChunkRandom chunkRandom = new ChunkRandom(new AtomicSimpleRandom(0L));
        chunkRandom.setCarverSeed(record.seed(), record.chunkPos().x, record.chunkPos().z);
        DynamicRegistryManager dynamicRegistryManager = record.registryAccess();
        StructurePoolFeatureConfig structurePoolFeatureConfig = record.config();
        ChunkGenerator chunkGenerator = record.chunkGenerator();
        StructureManager structureManager = record.structureManager();
        HeightLimitView heightLimitView = record.heightAccessor();
        Predicate<Biome> predicate = record.validBiome();
        StructureFeature.init();
        Registry<StructurePool> registry = dynamicRegistryManager.get(Registry.STRUCTURE_POOL_KEY);
        BlockRotation blockRotation = BlockRotation.random(chunkRandom);
        StructurePool structurePool = structurePoolFeatureConfig.getStartPool().get();
        StructurePoolElement structurePoolElement = structurePool.getRandomElement(chunkRandom);
        if (structurePoolElement == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
        }

        PoolStructurePiece poolStructurePiece = pieceFactory.create(
            structureManager,
            structurePoolElement,
            blockPos,
            structurePoolElement.getGroundLevelDelta(),
            blockRotation,
            structurePoolElement.getBoundingBox(structureManager, blockPos, blockRotation)
        );
        BlockBox blockBox = poolStructurePiece.getBoundingBox();
        int i = (blockBox.getMaxX() + blockBox.getMinX()) / 2;
        int j = (blockBox.getMaxZ() + blockBox.getMinZ()) / 2;
        int k;
        if (bl2) {
            k = blockPos.getY() + chunkGenerator.getHeightOnGround(i, j, Heightmap.Type.WORLD_SURFACE_WG, heightLimitView);
        } else {
            k = blockPos.getY();
        }

        if (!predicate.test(chunkGenerator.getBiomeForNoiseGen(BiomeCoords.fromBlock(i), BiomeCoords.fromBlock(k), BiomeCoords.fromBlock(j)))) {
            return Optional.empty();
        }

        int m = blockBox.getMinY() + poolStructurePiece.getGroundLevelDelta();
        poolStructurePiece.translate(0, k - m, 0);
        return Optional.of(
            (structurePiecesCollector, context) -> {
                List<PoolStructurePiece> list = Lists.newArrayList();
                list.add(poolStructurePiece);
                if (structurePoolFeatureConfig.getSize() > 0) {
                    int lx = 80;
                    Box box = new Box(i - 80, k - 80, j - 80, i + 80 + 1, k + 80 + 1, j + 80 + 1);
                    StructurePoolBasedGenerator.StructurePoolGenerator structurePoolGenerator = new StructurePoolBasedGenerator.StructurePoolGenerator(
                        registry, structurePoolFeatureConfig.getSize(), pieceFactory, chunkGenerator, structureManager, list, chunkRandom
                    );
                    structurePoolGenerator.structurePieces
                        .addLast(
                            new StructurePoolBasedGenerator.ShapedPoolStructurePiece(
                                poolStructurePiece,
                                new MutableObject<>(
                                    VoxelShapes.combineAndSimplify(
                                        VoxelShapes.cuboid(box), VoxelShapes.cuboid(Box.from(blockBox)), BooleanBiFunction.ONLY_FIRST
                                    )
                                ),
                                0
                            )
                        );

                    while (!structurePoolGenerator.structurePieces.isEmpty()) {
                        StructurePoolBasedGenerator.ShapedPoolStructurePiece shapedPoolStructurePiece = structurePoolGenerator.structurePieces.removeFirst();
                        structurePoolGenerator.generatePiece(
                            shapedPoolStructurePiece.piece, shapedPoolStructurePiece.pieceShape, shapedPoolStructurePiece.currentSize, bl, heightLimitView
                        );
                    }

                    list.forEach(structurePiecesCollector::addPiece);
                }
            }
        );
    }

    public static void generate(
        DynamicRegistryManager registryManager,
        PoolStructurePiece piece,
        int maxDepth,
        StructurePoolBasedGenerator.PieceFactory pieceFactory,
        ChunkGenerator chunkGenerator,
        StructureManager structureManager,
        List<? super PoolStructurePiece> results,
        Random random,
        HeightLimitView world
    ) {
        Registry<StructurePool> registry = registryManager.get(Registry.STRUCTURE_POOL_KEY);
        StructurePoolBasedGenerator.StructurePoolGenerator structurePoolGenerator = new StructurePoolBasedGenerator.StructurePoolGenerator(
            registry, maxDepth, pieceFactory, chunkGenerator, structureManager, results, random
        );
        structurePoolGenerator.structurePieces
            .addLast(new StructurePoolBasedGenerator.ShapedPoolStructurePiece(piece, new MutableObject<>(VoxelShapes.UNBOUNDED), 0));

        while (!structurePoolGenerator.structurePieces.isEmpty()) {
            StructurePoolBasedGenerator.ShapedPoolStructurePiece shapedPoolStructurePiece = structurePoolGenerator.structurePieces.removeFirst();
            structurePoolGenerator.generatePiece(
                shapedPoolStructurePiece.piece, shapedPoolStructurePiece.pieceShape, shapedPoolStructurePiece.currentSize, false, world
            );
        }
    }

    public interface PieceFactory {
        PoolStructurePiece create(
            StructureManager structureManager,
            StructurePoolElement poolElement,
            BlockPos pos,
            int groundLevelDelta,
            BlockRotation rotation,
            BlockBox elementBounds
        );
    }

    static final class ShapedPoolStructurePiece {
        final PoolStructurePiece piece;
        final MutableObject<VoxelShape> pieceShape;
        final int currentSize;

        ShapedPoolStructurePiece(PoolStructurePiece piece, MutableObject<VoxelShape> pieceShape, int currentSize) {
            this.piece = piece;
            this.pieceShape = pieceShape;
            this.currentSize = currentSize;
        }
    }

    static final class StructurePoolGenerator {
        private final Registry<StructurePool> registry;
        private final int maxSize;
        private final StructurePoolBasedGenerator.PieceFactory pieceFactory;
        private final ChunkGenerator chunkGenerator;
        private final StructureManager structureManager;
        private final List<? super PoolStructurePiece> children;
        private final Random random;
        final Deque<StructurePoolBasedGenerator.ShapedPoolStructurePiece> structurePieces = Queues.newArrayDeque();

        StructurePoolGenerator(
            Registry<StructurePool> registry,
            int maxSize,
            StructurePoolBasedGenerator.PieceFactory pieceFactory,
            ChunkGenerator chunkGenerator,
            StructureManager structureManager,
            List<? super PoolStructurePiece> children,
            Random random
        ) {
            this.registry = registry;
            this.maxSize = maxSize;
            this.pieceFactory = pieceFactory;
            this.chunkGenerator = chunkGenerator;
            this.structureManager = structureManager;
            this.children = children;
            this.random = random;
        }

        void generatePiece(PoolStructurePiece piece, MutableObject<VoxelShape> pieceShape, int minY, boolean modifyBoundingBox, HeightLimitView world) {
            StructurePoolElement structurePoolElement = piece.getPoolElement();
            BlockPos blockPos = piece.getPos();
            BlockRotation blockRotation = piece.getRotation();
            StructurePool.Projection projection = structurePoolElement.getProjection();
            boolean bl = projection == StructurePool.Projection.RIGID;
            MutableObject<VoxelShape> mutableObject = new MutableObject<>();
            BlockBox blockBox = piece.getBoundingBox();
            int i = blockBox.getMinY();

            label137:
            for (Structure.StructureBlockInfo structureBlockInfo : structurePoolElement.getStructureBlockInfos(
                this.structureManager, blockPos, blockRotation, this.random
            )) {
                Direction direction = JigsawBlock.getFacing(structureBlockInfo.state);
                BlockPos blockPos2 = structureBlockInfo.pos;
                BlockPos blockPos3 = blockPos2.offset(direction);
                int j = blockPos2.getY() - i;
                int k = -1;
                Identifier identifier = new Identifier(structureBlockInfo.nbt.getString("pool"));
                Optional<StructurePool> optional = this.registry.getOrEmpty(identifier);
                if (optional.isPresent() && (optional.get().getElementCount() != 0 || Objects.equals(identifier, StructurePools.EMPTY.getValue()))) {
                    Identifier identifier2 = optional.get().getTerminatorsId();
                    Optional<StructurePool> optional2 = this.registry.getOrEmpty(identifier2);
                    if (optional2.isPresent() && (optional2.get().getElementCount() != 0 || Objects.equals(identifier2, StructurePools.EMPTY.getValue()))) {
                        boolean bl2 = blockBox.contains(blockPos3);
                        MutableObject<VoxelShape> mutableObject2;
                        if (bl2) {
                            mutableObject2 = mutableObject;
                            if (mutableObject.getValue() == null) {
                                mutableObject.setValue(VoxelShapes.cuboid(Box.from(blockBox)));
                            }
                        } else {
                            mutableObject2 = pieceShape;
                        }

                        List<StructurePoolElement> list = Lists.newArrayList();
                        if (minY != this.maxSize) {
                            list.addAll(optional.get().getElementIndicesInRandomOrder(this.random));
                        }

                        list.addAll(optional2.get().getElementIndicesInRandomOrder(this.random));

                        for (StructurePoolElement structurePoolElement2 : list) {
                            if (structurePoolElement2 == EmptyPoolElement.INSTANCE) {
                                break;
                            }

                            for (BlockRotation blockRotation2 : BlockRotation.randomRotationOrder(this.random)) {
                                List<Structure.StructureBlockInfo> list2 = structurePoolElement2.getStructureBlockInfos(
                                    this.structureManager, BlockPos.ORIGIN, blockRotation2, this.random
                                );
                                BlockBox blockBox2 = structurePoolElement2.getBoundingBox(this.structureManager, BlockPos.ORIGIN, blockRotation2);
                                int m;
                                if (modifyBoundingBox && blockBox2.getBlockCountY() <= 16) {
                                    m = list2.stream()
                                        .mapToInt(
                                            structureBlockInfox -> {
                                                if (!blockBox2.contains(structureBlockInfox.pos.offset(JigsawBlock.getFacing(structureBlockInfox.state)))) {
                                                    return 0;
                                                }

                                                Identifier identifierx = new Identifier(structureBlockInfox.nbt.getString("pool"));
                                                Optional<StructurePool> optionalx = this.registry.getOrEmpty(identifierx);
                                                Optional<StructurePool> optional2x = optionalx.flatMap(
                                                    structurePool -> this.registry.getOrEmpty(structurePool.getTerminatorsId())
                                                );
                                                int ix = optionalx.<Integer>map(structurePool -> structurePool.getHighestY(this.structureManager)).orElse(0);
                                                int jx = optional2x.<Integer>map(structurePool -> structurePool.getHighestY(this.structureManager)).orElse(0);
                                                return Math.max(ix, jx);
                                            }
                                        )
                                        .max()
                                        .orElse(0);
                                } else {
                                    m = 0;
                                }

                                for (Structure.StructureBlockInfo structureBlockInfo2 : list2) {
                                    if (JigsawBlock.attachmentMatches(structureBlockInfo, structureBlockInfo2)) {
                                        BlockPos blockPos4 = structureBlockInfo2.pos;
                                        BlockPos blockPos5 = blockPos3.subtract(blockPos4);
                                        BlockBox blockBox3 = structurePoolElement2.getBoundingBox(this.structureManager, blockPos5, blockRotation2);
                                        int n = blockBox3.getMinY();
                                        StructurePool.Projection projection2 = structurePoolElement2.getProjection();
                                        boolean bl3 = projection2 == StructurePool.Projection.RIGID;
                                        int o = blockPos4.getY();
                                        int p = j - o + JigsawBlock.getFacing(structureBlockInfo.state).getOffsetY();
                                        int q;
                                        if (bl && bl3) {
                                            q = i + p;
                                        } else {
                                            if (k == -1) {
                                                k = this.chunkGenerator
                                                    .getHeightOnGround(blockPos2.getX(), blockPos2.getZ(), Heightmap.Type.WORLD_SURFACE_WG, world);
                                            }

                                            q = k - o;
                                        }

                                        int s = q - n;
                                        BlockBox blockBox4 = blockBox3.offset(0, s, 0);
                                        BlockPos blockPos6 = blockPos5.add(0, s, 0);
                                        if (m > 0) {
                                            int t = Math.max(m + 1, blockBox4.getMaxY() - blockBox4.getMinY());
                                            blockBox4.encompass(new BlockPos(blockBox4.getMinX(), blockBox4.getMinY() + t, blockBox4.getMinZ()));
                                        }

                                        if (!VoxelShapes.matchesAnywhere(
                                            mutableObject2.getValue(), VoxelShapes.cuboid(Box.from(blockBox4).contract(0.25)), BooleanBiFunction.ONLY_SECOND
                                        )) {
                                            mutableObject2.setValue(
                                                VoxelShapes.combine(
                                                    mutableObject2.getValue(), VoxelShapes.cuboid(Box.from(blockBox4)), BooleanBiFunction.ONLY_FIRST
                                                )
                                            );
                                            int u = piece.getGroundLevelDelta();
                                            int v;
                                            if (bl3) {
                                                v = u - p;
                                            } else {
                                                v = structurePoolElement2.getGroundLevelDelta();
                                            }

                                            PoolStructurePiece poolStructurePiece = this.pieceFactory
                                                .create(this.structureManager, structurePoolElement2, blockPos6, v, blockRotation2, blockBox4);
                                            int x;
                                            if (bl) {
                                                x = i + j;
                                            } else if (bl3) {
                                                x = q + o;
                                            } else {
                                                if (k == -1) {
                                                    k = this.chunkGenerator
                                                        .getHeightOnGround(blockPos2.getX(), blockPos2.getZ(), Heightmap.Type.WORLD_SURFACE_WG, world);
                                                }

                                                x = k + p / 2;
                                            }

                                            piece.addJunction(new JigsawJunction(blockPos3.getX(), x - j + u, blockPos3.getZ(), p, projection2));
                                            poolStructurePiece.addJunction(new JigsawJunction(blockPos2.getX(), x - o + v, blockPos2.getZ(), -p, projection));
                                            this.children.add(poolStructurePiece);
                                            if (minY + 1 <= this.maxSize) {
                                                this.structurePieces
                                                    .addLast(
                                                        new StructurePoolBasedGenerator.ShapedPoolStructurePiece(poolStructurePiece, mutableObject2, minY + 1)
                                                    );
                                            }
                                            continue label137;
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        StructurePoolBasedGenerator.LOGGER.warn("Empty or non-existent fallback pool: {}", identifier2);
                    }
                } else {
                    StructurePoolBasedGenerator.LOGGER.warn("Empty or non-existent pool: {}", identifier);
                }
            }
        }
    }
}

