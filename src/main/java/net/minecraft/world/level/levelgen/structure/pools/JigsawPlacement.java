package net.minecraft.world.level.levelgen.structure.pools;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.logging.LogUtils;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

public class JigsawPlacement {
    static final Logger LOGGER = LogUtils.getLogger();

    public static Optional<Structure.GenerationStub> addPieces(Structure.GenerationContext generationContext, Holder<StructureTemplatePool> holder, Optional<ResourceLocation> optional, int i, BlockPos blockPos, boolean bl, Optional<Heightmap.Types> optional2, int j, PoolAliasLookup poolAliasLookup) {
        RegistryAccess registryAccess = generationContext.registryAccess();
        ChunkGenerator chunkGenerator = generationContext.chunkGenerator();
        StructureTemplateManager structureTemplateManager = generationContext.structureTemplateManager();
        LevelHeightAccessor levelHeightAccessor = generationContext.heightAccessor();
        WorldgenRandom worldgenRandom = generationContext.random();
        Registry<StructureTemplatePool> registry = registryAccess.registryOrThrow(Registries.TEMPLATE_POOL);
        Rotation rotation = Rotation.getRandom(worldgenRandom);
        StructureTemplatePool structureTemplatePool = (StructureTemplatePool)holder.value();
        StructurePoolElement structurePoolElement = structureTemplatePool.getRandomTemplate(worldgenRandom);
        if (structurePoolElement == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
        } else {
            BlockPos blockPos3;
            if (optional.isPresent()) {
                ResourceLocation resourceLocation = (ResourceLocation)optional.get();
                Optional<BlockPos> optional3 = getRandomNamedJigsaw(structurePoolElement, resourceLocation, blockPos, rotation, structureTemplateManager, worldgenRandom);
                if (optional3.isEmpty()) {
                    LOGGER.error((String)"No starting jigsaw {} found in start pool {}", (Object)resourceLocation, (Object)holder.unwrapKey().map((resourceKey) -> {
                        return resourceKey.location().toString();
                    }).orElse("<unregistered>"));
                    return Optional.empty();
                }

                blockPos3 = (BlockPos)optional3.get();
            } else {
                blockPos3 = blockPos;
            }

            Vec3i vec3i = blockPos3.subtract(blockPos);
            BlockPos blockPos4 = blockPos.subtract(vec3i);
            PoolElementStructurePiece poolElementStructurePiece = new PoolElementStructurePiece(structureTemplateManager, structurePoolElement, blockPos4, structurePoolElement.getGroundLevelDelta(), rotation, structurePoolElement.getBoundingBox(structureTemplateManager, blockPos4, rotation));
            BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
            int k = (boundingBox.maxX() + boundingBox.minX()) / 2;
            int l = (boundingBox.maxZ() + boundingBox.minZ()) / 2;
            int n;
            if (optional2.isPresent()) {
                n = blockPos.getY() + chunkGenerator.getFirstFreeHeight(k, l, (Heightmap.Types)optional2.get(), levelHeightAccessor, generationContext.randomState());
            } else {
                n = blockPos4.getY();
            }

            int o = boundingBox.minY() + poolElementStructurePiece.getGroundLevelDelta();
            poolElementStructurePiece.move(0, n - o, 0);
            int p = n + vec3i.getY();
            return Optional.of(new Structure.GenerationStub(new BlockPos(k, p, l), (structurePiecesBuilder) -> {
                List<PoolElementStructurePiece> list = Lists.newArrayList();
                list.add(poolElementStructurePiece);
                if (i > 0) {
                    AABB aABB = new AABB((double)(k - j), (double)(p - j), (double)(l - j), (double)(k + j + 1), (double)(p + j + 1), (double)(l + j + 1));
                    VoxelShape voxelShape = Shapes.join(Shapes.create(aABB), Shapes.create(AABB.of(boundingBox)), BooleanOp.ONLY_FIRST);
                    addPieces(generationContext.randomState(), i, bl, chunkGenerator, structureTemplateManager, levelHeightAccessor, worldgenRandom, registry, poolElementStructurePiece, list, voxelShape, poolAliasLookup);
                    Objects.requireNonNull(structurePiecesBuilder);
                    list.forEach(structurePiecesBuilder::addPiece);
                }
            }));
        }
    }

    private static Optional<BlockPos> getRandomNamedJigsaw(StructurePoolElement structurePoolElement, ResourceLocation resourceLocation, BlockPos blockPos, Rotation rotation, StructureTemplateManager structureTemplateManager, WorldgenRandom worldgenRandom) {
        List<StructureTemplate.StructureBlockInfo> list = structurePoolElement.getShuffledJigsawBlocks(structureTemplateManager, blockPos, rotation, worldgenRandom);
        Optional<BlockPos> optional = Optional.empty();
        Iterator var8 = list.iterator();

        while(var8.hasNext()) {
            StructureTemplate.StructureBlockInfo structureBlockInfo = (StructureTemplate.StructureBlockInfo)var8.next();
            ResourceLocation resourceLocation2 = ResourceLocation.tryParse(((CompoundTag)Objects.requireNonNull(structureBlockInfo.nbt(), () -> {
                return "" + structureBlockInfo + " nbt was null";
            })).getString("name"));
            if (resourceLocation.equals(resourceLocation2)) {
                optional = Optional.of(structureBlockInfo.pos());
                break;
            }
        }

        return optional;
    }

    private static void addPieces(RandomState randomState, int i, boolean bl, ChunkGenerator chunkGenerator, StructureTemplateManager structureTemplateManager, LevelHeightAccessor levelHeightAccessor, RandomSource randomSource, Registry<StructureTemplatePool> registry, PoolElementStructurePiece poolElementStructurePiece, List<PoolElementStructurePiece> list, VoxelShape voxelShape, PoolAliasLookup poolAliasLookup) {
        Placer placer = new Placer(registry, i, chunkGenerator, structureTemplateManager, list, randomSource);
        placer.placing.addLast(new PieceState(poolElementStructurePiece, new MutableObject(voxelShape), 0));

        while(!placer.placing.isEmpty()) {
            PieceState pieceState = (PieceState)placer.placing.removeFirst();
            placer.tryPlacingChildren(pieceState.piece, pieceState.free, pieceState.depth, bl, levelHeightAccessor, randomState, poolAliasLookup);
        }

    }

    public static boolean generateJigsaw(ServerLevel serverLevel, Holder<StructureTemplatePool> holder, ResourceLocation resourceLocation, int i, BlockPos blockPos, boolean bl) {
        ChunkGenerator chunkGenerator = serverLevel.getChunkSource().getGenerator();
        StructureTemplateManager structureTemplateManager = serverLevel.getStructureManager();
        StructureManager structureManager = serverLevel.structureManager();
        RandomSource randomSource = serverLevel.getRandom();
        Structure.GenerationContext generationContext = new Structure.GenerationContext(serverLevel.registryAccess(), chunkGenerator, chunkGenerator.getBiomeSource(), serverLevel.getChunkSource().randomState(), structureTemplateManager, serverLevel.getSeed(), new ChunkPos(blockPos), serverLevel, (holderx) -> {
            return true;
        });
        Optional<Structure.GenerationStub> optional = addPieces(generationContext, holder, Optional.of(resourceLocation), i, blockPos, false, Optional.empty(), 128, PoolAliasLookup.EMPTY);
        if (optional.isPresent()) {
            StructurePiecesBuilder structurePiecesBuilder = ((Structure.GenerationStub)optional.get()).getPiecesBuilder();
            Iterator var13 = structurePiecesBuilder.build().pieces().iterator();

            while(var13.hasNext()) {
                StructurePiece structurePiece = (StructurePiece)var13.next();
                if (structurePiece instanceof PoolElementStructurePiece) {
                    PoolElementStructurePiece poolElementStructurePiece = (PoolElementStructurePiece)structurePiece;
                    poolElementStructurePiece.place(serverLevel, structureManager, chunkGenerator, randomSource, BoundingBox.infinite(), blockPos, bl);
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static final class Placer {
        private final Registry<StructureTemplatePool> pools;
        private final int maxDepth;
        private final ChunkGenerator chunkGenerator;
        private final StructureTemplateManager structureTemplateManager;
        private final List<? super PoolElementStructurePiece> pieces;
        private final RandomSource random;
        final Deque<PieceState> placing = Queues.newArrayDeque();

        Placer(Registry<StructureTemplatePool> registry, int i, ChunkGenerator chunkGenerator, StructureTemplateManager structureTemplateManager, List<? super PoolElementStructurePiece> list, RandomSource randomSource) {
            this.pools = registry;
            this.maxDepth = i;
            this.chunkGenerator = chunkGenerator;
            this.structureTemplateManager = structureTemplateManager;
            this.pieces = list;
            this.random = randomSource;
        }

        void tryPlacingChildren(PoolElementStructurePiece poolElementStructurePiece, MutableObject<VoxelShape> mutableObject, int i, boolean bl, LevelHeightAccessor levelHeightAccessor, RandomState randomState, PoolAliasLookup poolAliasLookup) {
            StructurePoolElement structurePoolElement = poolElementStructurePiece.getElement();
            BlockPos blockPos = poolElementStructurePiece.getPosition();
            Rotation rotation = poolElementStructurePiece.getRotation();
            StructureTemplatePool.Projection projection = structurePoolElement.getProjection();
            boolean bl2 = projection == StructureTemplatePool.Projection.RIGID;
            MutableObject<VoxelShape> mutableObject2 = new MutableObject();
            BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
            int j = boundingBox.minY();
            Iterator var16 = structurePoolElement.getShuffledJigsawBlocks(this.structureTemplateManager, blockPos, rotation, this.random).iterator();

            while(true) {
                label129:
                while(var16.hasNext()) {
                    StructureTemplate.StructureBlockInfo structureBlockInfo = (StructureTemplate.StructureBlockInfo)var16.next();
                    Direction direction = JigsawBlock.getFrontFacing(structureBlockInfo.state());
                    BlockPos blockPos2 = structureBlockInfo.pos();
                    BlockPos blockPos3 = blockPos2.relative(direction);
                    int k = blockPos2.getY() - j;
                    int l = -1;
                    ResourceKey<StructureTemplatePool> resourceKey = readPoolKey(structureBlockInfo, poolAliasLookup);
                    Optional<? extends Holder<StructureTemplatePool>> optional = this.pools.getHolder(resourceKey);
                    if (optional.isEmpty()) {
                        JigsawPlacement.LOGGER.warn((String)"Empty or non-existent pool: {}", (Object)resourceKey.location());
                    } else {
                        Holder<StructureTemplatePool> holder = (Holder)optional.get();
                        if (((StructureTemplatePool)holder.value()).size() == 0 && !holder.is(Pools.EMPTY)) {
                            JigsawPlacement.LOGGER.warn((String)"Empty or non-existent pool: {}", (Object)resourceKey.location());
                        } else {
                            Holder<StructureTemplatePool> holder2 = ((StructureTemplatePool)holder.value()).getFallback();
                            if (((StructureTemplatePool)holder2.value()).size() == 0 && !holder2.is(Pools.EMPTY)) {
                                JigsawPlacement.LOGGER.warn("Empty or non-existent fallback pool: {}", holder2.unwrapKey().map((resourceKeyx) -> {
                                    return resourceKeyx.location().toString();
                                }).orElse("<unregistered>"));
                            } else {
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
                                    list.addAll(((StructureTemplatePool)holder.value()).getShuffledTemplates(this.random));
                                }

                                list.addAll(((StructureTemplatePool)holder2.value()).getShuffledTemplates(this.random));
                                Iterator var30 = list.iterator();

                                while(var30.hasNext()) {
                                    StructurePoolElement structurePoolElement2 = (StructurePoolElement)var30.next();
                                    if (structurePoolElement2 == EmptyPoolElement.INSTANCE) {
                                        break;
                                    }

                                    Iterator var32 = Rotation.getShuffled(this.random).iterator();

                                    label125:
                                    while(var32.hasNext()) {
                                        Rotation rotation2 = (Rotation)var32.next();
                                        List<StructureTemplate.StructureBlockInfo> list2 = structurePoolElement2.getShuffledJigsawBlocks(this.structureTemplateManager, BlockPos.ZERO, rotation2, this.random);
                                        BoundingBox boundingBox2 = structurePoolElement2.getBoundingBox(this.structureTemplateManager, BlockPos.ZERO, rotation2);
                                        int n;
                                        if (bl && boundingBox2.getYSpan() <= 16) {
                                            n = list2.stream().mapToInt((structureBlockInfox) -> {
                                                if (!boundingBox2.isInside(structureBlockInfox.pos().relative(JigsawBlock.getFrontFacing(structureBlockInfox.state())))) {
                                                    return 0;
                                                } else {
                                                    ResourceKey<StructureTemplatePool> resourceKey = readPoolKey(structureBlockInfox, poolAliasLookup);
                                                    Optional<? extends Holder<StructureTemplatePool>> optional = this.pools.getHolder(resourceKey);
                                                    Optional<Holder<StructureTemplatePool>> optional2 = optional.map((holder) -> {
                                                        return ((StructureTemplatePool)holder.value()).getFallback();
                                                    });
                                                    int i = (Integer)optional.map((holder) -> {
                                                        return ((StructureTemplatePool)holder.value()).getMaxSize(this.structureTemplateManager);
                                                    }).orElse(0);
                                                    int j = (Integer)optional2.map((holder) -> {
                                                        return ((StructureTemplatePool)holder.value()).getMaxSize(this.structureTemplateManager);
                                                    }).orElse(0);
                                                    return Math.max(i, j);
                                                }
                                            }).max().orElse(0);
                                        } else {
                                            n = 0;
                                        }

                                        Iterator var37 = list2.iterator();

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
                                                if (!var37.hasNext()) {
                                                    continue label125;
                                                }

                                                structureBlockInfo2 = (StructureTemplate.StructureBlockInfo)var37.next();
                                            } while(!JigsawBlock.canAttach(structureBlockInfo, structureBlockInfo2));

                                            BlockPos blockPos4 = structureBlockInfo2.pos();
                                            BlockPos blockPos5 = blockPos3.subtract(blockPos4);
                                            BoundingBox boundingBox3 = structurePoolElement2.getBoundingBox(this.structureTemplateManager, blockPos5, rotation2);
                                            int o = boundingBox3.minY();
                                            projection2 = structurePoolElement2.getProjection();
                                            bl4 = projection2 == StructureTemplatePool.Projection.RIGID;
                                            p = blockPos4.getY();
                                            q = k - p + JigsawBlock.getFrontFacing(structureBlockInfo.state()).getStepY();
                                            if (bl2 && bl4) {
                                                s = j + q;
                                            } else {
                                                if (l == -1) {
                                                    l = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor, randomState);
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

                                        PoolElementStructurePiece poolElementStructurePiece2 = new PoolElementStructurePiece(this.structureTemplateManager, structurePoolElement2, blockPos6, x, rotation2, boundingBox4);
                                        int ab;
                                        if (bl2) {
                                            ab = j + k;
                                        } else if (bl4) {
                                            ab = s + p;
                                        } else {
                                            if (l == -1) {
                                                l = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor, randomState);
                                            }

                                            ab = l + q / 2;
                                        }

                                        poolElementStructurePiece.addJunction(new JigsawJunction(blockPos3.getX(), ab - k + v, blockPos3.getZ(), q, projection2));
                                        poolElementStructurePiece2.addJunction(new JigsawJunction(blockPos2.getX(), ab - p + x, blockPos2.getZ(), -q, projection));
                                        this.pieces.add(poolElementStructurePiece2);
                                        if (i + 1 <= this.maxDepth) {
                                            this.placing.addLast(new PieceState(poolElementStructurePiece2, mutableObject4, i + 1));
                                        }
                                        continue label129;
                                    }
                                }
                            }
                        }
                    }
                }

                return;
            }
        }

        private static ResourceKey<StructureTemplatePool> readPoolKey(StructureTemplate.StructureBlockInfo structureBlockInfo, PoolAliasLookup poolAliasLookup) {
            CompoundTag compoundTag = (CompoundTag)Objects.requireNonNull(structureBlockInfo.nbt(), () -> {
                return "" + structureBlockInfo + " nbt was null";
            });
            ResourceKey<StructureTemplatePool> resourceKey = Pools.createKey(compoundTag.getString("pool"));
            return poolAliasLookup.lookup(resourceKey);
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

