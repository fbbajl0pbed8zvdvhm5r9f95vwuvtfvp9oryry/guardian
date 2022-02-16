package net.minecraft.world.level.levelgen.structure.pools;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.logging.LogUtils;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

public class JigsawPlacement {
    static final Logger LOGGER = LogUtils.getLogger();

    public static Optional<PieceGenerator<JigsawConfiguration>> addPieces(PieceGeneratorSupplier.Context<JigsawConfiguration> context, PieceFactory pieceFactory, BlockPos blockPos, boolean bl, boolean bl2) {
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
        worldgenRandom.setLargeFeatureSeed(context.seed(), context.chunkPos().x, context.chunkPos().z);
        RegistryAccess registryAccess = context.registryAccess();
        JigsawConfiguration jigsawConfiguration = (JigsawConfiguration)context.config();
        ChunkGenerator chunkGenerator = context.chunkGenerator();
        StructureManager structureManager = context.structureManager();
        LevelHeightAccessor levelHeightAccessor = context.heightAccessor();
        Predicate<Holder<Biome>> predicate = context.validBiome();
        StructureFeature.bootstrap();
        Registry<StructureTemplatePool> registry = registryAccess.registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY);
        Rotation rotation = Rotation.getRandom(worldgenRandom);
        StructureTemplatePool structureTemplatePool = (StructureTemplatePool)jigsawConfiguration.startPool().value();
        StructurePoolElement structurePoolElement = structureTemplatePool.getRandomTemplate(worldgenRandom);
        if (structurePoolElement == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
        } else {
            PoolElementStructurePiece poolElementStructurePiece = pieceFactory.create(structureManager, structurePoolElement, blockPos, structurePoolElement.getGroundLevelDelta(), rotation, structurePoolElement.getBoundingBox(structureManager, blockPos, rotation));
            BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
            int i = (boundingBox.maxX() + boundingBox.minX()) / 2;
            int j = (boundingBox.maxZ() + boundingBox.minZ()) / 2;
            int l;
            if (bl2) {
                l = blockPos.getY() + chunkGenerator.getFirstFreeHeight(i, j, Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor);
            } else {
                l = blockPos.getY();
            }

            if (!predicate.test(chunkGenerator.getNoiseBiome(QuartPos.fromBlock(i), QuartPos.fromBlock(l), QuartPos.fromBlock(j)))) {
                return Optional.empty();
            } else {
                int m = boundingBox.minY() + poolElementStructurePiece.getGroundLevelDelta();
                poolElementStructurePiece.move(0, l - m, 0);
                return Optional.of((structurePiecesBuilder, contextx) -> {
                    List<PoolElementStructurePiece> list = Lists.newArrayList();
                    list.add(poolElementStructurePiece);
                    if (jigsawConfiguration.maxDepth() > 0) {
                        int lx = true;
                        AABB aABB = new AABB((double)(i - 80), (double)(l - 80), (double)(j - 80), (double)(i + 80 + 1), (double)(l + 80 + 1), (double)(j + 80 + 1));
                        Placer placer = new Placer(registry, jigsawConfiguration.maxDepth(), pieceFactory, chunkGenerator, structureManager, list, worldgenRandom);
                        placer.placing.addLast(new PieceState(poolElementStructurePiece, new MutableObject(Shapes.join(Shapes.create(aABB), Shapes.create(AABB.of(boundingBox)), BooleanOp.ONLY_FIRST)), 0));

                        while(!placer.placing.isEmpty()) {
                            PieceState pieceState = (PieceState)placer.placing.removeFirst();
                            placer.tryPlacingChildren(pieceState.piece, pieceState.free, pieceState.depth, bl, levelHeightAccessor);
                        }

                        Objects.requireNonNull(structurePiecesBuilder);
                        list.forEach(structurePiecesBuilder::addPiece);
                    }
                });
            }
        }
    }

    public static void addPieces(RegistryAccess registryAccess, PoolElementStructurePiece poolElementStructurePiece, int i, PieceFactory pieceFactory, ChunkGenerator chunkGenerator, StructureManager structureManager, List<? super PoolElementStructurePiece> list, Random random, LevelHeightAccessor levelHeightAccessor) {
        Registry<StructureTemplatePool> registry = registryAccess.registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY);
        Placer placer = new Placer(registry, i, pieceFactory, chunkGenerator, structureManager, list, random);
        placer.placing.addLast(new PieceState(poolElementStructurePiece, new MutableObject(Shapes.INFINITY), 0));

        while(!placer.placing.isEmpty()) {
            PieceState pieceState = (PieceState)placer.placing.removeFirst();
            placer.tryPlacingChildren(pieceState.piece, pieceState.free, pieceState.depth, false, levelHeightAccessor);
        }

    }

    public interface PieceFactory {
        PoolElementStructurePiece create(StructureManager var1, StructurePoolElement var2, BlockPos var3, int var4, Rotation var5, BoundingBox var6);
    }

    private static final class Placer {
        private final Registry<StructureTemplatePool> pools;
        private final int maxDepth;
        private final PieceFactory factory;
        private final ChunkGenerator chunkGenerator;
        private final StructureManager structureManager;
        private final List<? super PoolElementStructurePiece> pieces;
        private final Random random;
        final Deque<PieceState> placing = Queues.newArrayDeque();

        Placer(Registry<StructureTemplatePool> registry, int i, PieceFactory pieceFactory, ChunkGenerator chunkGenerator, StructureManager structureManager, List<? super PoolElementStructurePiece> list, Random random) {
            this.pools = registry;
            this.maxDepth = i;
            this.factory = pieceFactory;
            this.chunkGenerator = chunkGenerator;
            this.structureManager = structureManager;
            this.pieces = list;
            this.random = random;
        }

        void tryPlacingChildren(PoolElementStructurePiece poolElementStructurePiece, MutableObject<VoxelShape> mutableObject, int i, boolean bl, LevelHeightAccessor levelHeightAccessor) {
            StructurePoolElement structurePoolElement = poolElementStructurePiece.getElement();
            BlockPos blockPos = poolElementStructurePiece.getPosition();
            Rotation rotation = poolElementStructurePiece.getRotation();
            StructureTemplatePool.Projection projection = structurePoolElement.getProjection();
            boolean bl2 = projection == StructureTemplatePool.Projection.RIGID;
            MutableObject<VoxelShape> mutableObject2 = new MutableObject();
            BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
            int j = boundingBox.minY();
            Iterator var14 = structurePoolElement.getShuffledJigsawBlocks(this.structureManager, blockPos, rotation, this.random).iterator();

            while(true) {
                while(true) {
                    while(true) {
                        label93:
                        while(var14.hasNext()) {
                            StructureTemplate.StructureBlockInfo structureBlockInfo = (StructureTemplate.StructureBlockInfo)var14.next();
                            Direction direction = JigsawBlock.getFrontFacing(structureBlockInfo.state);
                            BlockPos blockPos2 = structureBlockInfo.pos;
                            BlockPos blockPos3 = blockPos2.relative(direction);
                            int k = blockPos2.getY() - j;
                            int l = -1;
                            ResourceLocation resourceLocation = new ResourceLocation(structureBlockInfo.nbt.getString("pool"));
                            Optional<StructureTemplatePool> optional = this.pools.getOptional(resourceLocation);
                            if (optional.isPresent() && (((StructureTemplatePool)optional.get()).size() != 0 || Objects.equals(resourceLocation, Pools.EMPTY.location()))) {
                                ResourceLocation resourceLocation2 = ((StructureTemplatePool)optional.get()).getFallback();
                                Optional<StructureTemplatePool> optional2 = this.pools.getOptional(resourceLocation2);
                                if (optional2.isPresent() && (((StructureTemplatePool)optional2.get()).size() != 0 || Objects.equals(resourceLocation2, Pools.EMPTY.location()))) {
                                    boolean bl3 = boundingBox.isInside(blockPos3);
                                    MutableObject mutableObject4;
                                    if (bl3) {
                                        mutableObject4 = mutableObject2;
                                        if (mutableObject2.getValue() == null) {
                                            mutableObject2.setValue(Shapes.create(AABB.of(boundingBox)));
                                        }
                                    } else {
                                        mutableObject4 = mutableObject;
                                    }

                                    List<StructurePoolElement> list = Lists.newArrayList();
                                    if (i != this.maxDepth) {
                                        list.addAll(((StructureTemplatePool)optional.get()).getShuffledTemplates(this.random));
                                    }

                                    list.addAll(((StructureTemplatePool)optional2.get()).getShuffledTemplates(this.random));
                                    Iterator var28 = list.iterator();

                                    while(var28.hasNext()) {
                                        StructurePoolElement structurePoolElement2 = (StructurePoolElement)var28.next();
                                        if (structurePoolElement2 == EmptyPoolElement.INSTANCE) {
                                            break;
                                        }

                                        Iterator var30 = Rotation.getShuffled(this.random).iterator();

                                        label133:
                                        while(var30.hasNext()) {
                                            Rotation rotation2 = (Rotation)var30.next();
                                            List<StructureTemplate.StructureBlockInfo> list2 = structurePoolElement2.getShuffledJigsawBlocks(this.structureManager, BlockPos.ZERO, rotation2, this.random);
                                            BoundingBox boundingBox2 = structurePoolElement2.getBoundingBox(this.structureManager, BlockPos.ZERO, rotation2);
                                            int n;
                                            if (bl && boundingBox2.getYSpan() <= 16) {
                                                n = list2.stream().mapToInt((structureBlockInfox) -> {
                                                    if (!boundingBox2.isInside(structureBlockInfox.pos.relative(JigsawBlock.getFrontFacing(structureBlockInfox.state)))) {
                                                        return 0;
                                                    } else {
                                                        ResourceLocation resourceLocation = new ResourceLocation(structureBlockInfox.nbt.getString("pool"));
                                                        Optional<StructureTemplatePool> optional = this.pools.getOptional(resourceLocation);
                                                        Optional<StructureTemplatePool> optional2 = optional.flatMap((structureTemplatePool) -> {
                                                            return this.pools.getOptional(structureTemplatePool.getFallback());
                                                        });
                                                        int i = (Integer)optional.map((structureTemplatePool) -> {
                                                            return structureTemplatePool.getMaxSize(this.structureManager);
                                                        }).orElse(0);
                                                        int j = (Integer)optional2.map((structureTemplatePool) -> {
                                                            return structureTemplatePool.getMaxSize(this.structureManager);
                                                        }).orElse(0);
                                                        return Math.max(i, j);
                                                    }
                                                }).max().orElse(0);
                                            } else {
                                                n = 0;
                                            }

                                            Iterator var35 = list2.iterator();

                                            StructureTemplatePool.Projection projection2;
                                            boolean bl4;
                                            int p;
                                            int q;
                                            int s;
                                            BoundingBox boundingBox4;
                                            BlockPos blockPos6;
                                            int v;
                                            do {
                                                StructureTemplate.StructureBlockInfo structureBlockInfo2;
                                                do {
                                                    if (!var35.hasNext()) {
                                                        continue label133;
                                                    }

                                                    structureBlockInfo2 = (StructureTemplate.StructureBlockInfo)var35.next();
                                                } while(!JigsawBlock.canAttach(structureBlockInfo, structureBlockInfo2));

                                                BlockPos blockPos4 = structureBlockInfo2.pos;
                                                BlockPos blockPos5 = blockPos3.subtract(blockPos4);
                                                BoundingBox boundingBox3 = structurePoolElement2.getBoundingBox(this.structureManager, blockPos5, rotation2);
                                                int o = boundingBox3.minY();
                                                projection2 = structurePoolElement2.getProjection();
                                                bl4 = projection2 == StructureTemplatePool.Projection.RIGID;
                                                p = blockPos4.getY();
                                                q = k - p + JigsawBlock.getFrontFacing(structureBlockInfo.state).getStepY();
                                                if (bl2 && bl4) {
                                                    s = j + q;
                                                } else {
                                                    if (l == -1) {
                                                        l = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor);
                                                    }

                                                    s = l - p;
                                                }

                                                int t = s - o;
                                                boundingBox4 = boundingBox3.moved(0, t, 0);
                                                blockPos6 = blockPos5.offset(0, t, 0);
                                                if (n > 0) {
                                                    v = Math.max(n + 1, boundingBox4.maxY() - boundingBox4.minY());
                                                    boundingBox4.encapsulate(new BlockPos(boundingBox4.minX(), boundingBox4.minY() + v, boundingBox4.minZ()));
                                                }
                                            } while(Shapes.joinIsNotEmpty((VoxelShape)mutableObject4.getValue(), Shapes.create(AABB.of(boundingBox4).deflate(0.25)), BooleanOp.ONLY_SECOND));

                                            mutableObject4.setValue(Shapes.joinUnoptimized((VoxelShape)mutableObject4.getValue(), Shapes.create(AABB.of(boundingBox4)), BooleanOp.ONLY_FIRST));
                                            v = poolElementStructurePiece.getGroundLevelDelta();
                                            int x;
                                            if (bl4) {
                                                x = v - q;
                                            } else {
                                                x = structurePoolElement2.getGroundLevelDelta();
                                            }

                                            PoolElementStructurePiece poolElementStructurePiece2 = this.factory.create(this.structureManager, structurePoolElement2, blockPos6, x, rotation2, boundingBox4);
                                            int ab;
                                            if (bl2) {
                                                ab = j + k;
                                            } else if (bl4) {
                                                ab = s + p;
                                            } else {
                                                if (l == -1) {
                                                    l = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor);
                                                }

                                                ab = l + q / 2;
                                            }

                                            poolElementStructurePiece.addJunction(new JigsawJunction(blockPos3.getX(), ab - k + v, blockPos3.getZ(), q, projection2));
                                            poolElementStructurePiece2.addJunction(new JigsawJunction(blockPos2.getX(), ab - p + x, blockPos2.getZ(), -q, projection));
                                            this.pieces.add(poolElementStructurePiece2);
                                            if (i + 1 <= this.maxDepth) {
                                                this.placing.addLast(new PieceState(poolElementStructurePiece2, mutableObject4, i + 1));
                                            }
                                            continue label93;
                                        }
                                    }
                                } else {
                                    JigsawPlacement.LOGGER.warn((String)"Empty or non-existent fallback pool: {}", (Object)resourceLocation2);
                                }
                            } else {
                                JigsawPlacement.LOGGER.warn((String)"Empty or non-existent pool: {}", (Object)resourceLocation);
                            }
                        }

                        return;
                    }
                }
            }
        }
    }

    private static final class PieceState {
        final PoolElementStructurePiece piece;
        final MutableObject<VoxelShape> free;
        final int depth;

        PieceState(PoolElementStructurePiece poolElementStructurePiece, MutableObject<VoxelShape> mutableObject, int i) {
            this.piece = poolElementStructurePiece;
            this.free = mutableObject;
            this.depth = i;
        }
    }
}

