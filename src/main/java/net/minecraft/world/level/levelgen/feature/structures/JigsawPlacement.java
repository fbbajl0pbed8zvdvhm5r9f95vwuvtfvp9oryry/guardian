package net.minecraft.world.level.levelgen.feature.structures;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureFeatureIO;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JigsawPlacement {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final StructureTemplatePools POOLS = new StructureTemplatePools();

    public static void addPieces(ResourceLocation resourceLocation, int i, PieceFactory pieceFactory, ChunkGenerator<?> chunkGenerator, StructureManager structureManager, BlockPos blockPos, List<StructurePiece> list, Random random) {
        StructureFeatureIO.bootstrap();
        new Placer(resourceLocation, i, pieceFactory, chunkGenerator, structureManager, blockPos, list, random);
    }

    static {
        POOLS.register(StructureTemplatePool.EMPTY);
    }

    public interface PieceFactory {
        PoolElementStructurePiece create(StructureManager var1, StructurePoolElement var2, BlockPos var3, int var4, Rotation var5, BoundingBox var6);
    }

    static final class Placer {
        private final int maxDepth;
        private final PieceFactory factory;
        private final ChunkGenerator<?> chunkGenerator;
        private final StructureManager structureManager;
        private final List<StructurePiece> pieces;
        private final Random random;
        private final Deque<PieceState> placing = Queues.newArrayDeque();

        public Placer(ResourceLocation resourceLocation, int i, PieceFactory pieceFactory, ChunkGenerator<?> chunkGenerator, StructureManager structureManager, BlockPos blockPos, List<StructurePiece> list, Random random) {
            this.maxDepth = i;
            this.factory = pieceFactory;
            this.chunkGenerator = chunkGenerator;
            this.structureManager = structureManager;
            this.pieces = list;
            this.random = random;
            Rotation rotation = Rotation.getRandom(random);
            StructureTemplatePool structureTemplatePool = JigsawPlacement.POOLS.getPool(resourceLocation);
            StructurePoolElement structurePoolElement = structureTemplatePool.getRandomTemplate(random);
            PoolElementStructurePiece poolElementStructurePiece = pieceFactory.create(structureManager, structurePoolElement, blockPos, structurePoolElement.getGroundLevelDelta(), rotation, structurePoolElement.getBoundingBox(structureManager, blockPos, rotation));
            BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
            int j = (boundingBox.x1 + boundingBox.x0) / 2;
            int k = (boundingBox.z1 + boundingBox.z0) / 2;
            int l = chunkGenerator.getFirstFreeHeight(j, k, Heightmap.Types.WORLD_SURFACE_WG);
            poolElementStructurePiece.move(0, l - (boundingBox.y0 + poolElementStructurePiece.getGroundLevelDelta()), 0);
            list.add(poolElementStructurePiece);
            if (i > 0) {
                int m = true;
                AABB aABB = new AABB((double)(j - 80), (double)(l - 80), (double)(k - 80), (double)(j + 80 + 1), (double)(l + 80 + 1), (double)(k + 80 + 1));
                this.placing.addLast(new PieceState(poolElementStructurePiece, new AtomicReference(Shapes.join(Shapes.create(aABB), Shapes.create(AABB.of(boundingBox)), BooleanOp.ONLY_FIRST)), l + 80, 0));

                while(!this.placing.isEmpty()) {
                    PieceState pieceState = (PieceState)this.placing.removeFirst();
                    this.tryPlacingChildren(pieceState.piece, pieceState.free, pieceState.boundsTop, pieceState.depth);
                }

            }
        }

        private void tryPlacingChildren(PoolElementStructurePiece poolElementStructurePiece, AtomicReference<VoxelShape> atomicReference, int i, int j) {
            StructurePoolElement structurePoolElement = poolElementStructurePiece.getElement();
            BlockPos blockPos = poolElementStructurePiece.getPosition();
            Rotation rotation = poolElementStructurePiece.getRotation();
            StructureTemplatePool.Projection projection = structurePoolElement.getProjection();
            boolean bl = projection == StructureTemplatePool.Projection.RIGID;
            AtomicReference<VoxelShape> atomicReference2 = new AtomicReference();
            BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
            int k = boundingBox.y0;
            Iterator var13 = structurePoolElement.getShuffledJigsawBlocks(this.structureManager, blockPos, rotation, this.random).iterator();

            while(true) {
                while(true) {
                    label90:
                    while(var13.hasNext()) {
                        StructureTemplate.StructureBlockInfo structureBlockInfo = (StructureTemplate.StructureBlockInfo)var13.next();
                        Direction direction = (Direction)structureBlockInfo.state.getValue(JigsawBlock.FACING);
                        BlockPos blockPos2 = structureBlockInfo.pos;
                        BlockPos blockPos3 = blockPos2.relative(direction);
                        int l = blockPos2.getY() - k;
                        int m = -1;
                        StructureTemplatePool structureTemplatePool = JigsawPlacement.POOLS.getPool(new ResourceLocation(structureBlockInfo.nbt.getString("target_pool")));
                        StructureTemplatePool structureTemplatePool2 = JigsawPlacement.POOLS.getPool(structureTemplatePool.getFallback());
                        if (structureTemplatePool != StructureTemplatePool.INVALID && (structureTemplatePool.size() != 0 || structureTemplatePool == StructureTemplatePool.EMPTY)) {
                            boolean bl2 = boundingBox.isInside(blockPos3);
                            AtomicReference atomicReference4;
                            int o;
                            if (bl2) {
                                atomicReference4 = atomicReference2;
                                o = k;
                                if (atomicReference2.get() == null) {
                                    atomicReference2.set(Shapes.create(AABB.of(boundingBox)));
                                }
                            } else {
                                atomicReference4 = atomicReference;
                                o = i;
                            }

                            List<StructurePoolElement> list = Lists.newArrayList();
                            if (j != this.maxDepth) {
                                list.addAll(structureTemplatePool.getShuffledTemplates(this.random));
                            }

                            list.addAll(structureTemplatePool2.getShuffledTemplates(this.random));
                            Iterator var26 = list.iterator();

                            while(var26.hasNext()) {
                                StructurePoolElement structurePoolElement2 = (StructurePoolElement)var26.next();
                                if (structurePoolElement2 == EmptyPoolElement.INSTANCE) {
                                    break;
                                }

                                Iterator var28 = Rotation.getShuffled(this.random).iterator();

                                label117:
                                while(var28.hasNext()) {
                                    Rotation rotation2 = (Rotation)var28.next();
                                    List<StructureTemplate.StructureBlockInfo> list2 = structurePoolElement2.getShuffledJigsawBlocks(this.structureManager, BlockPos.ZERO, rotation2, this.random);
                                    BoundingBox boundingBox2 = structurePoolElement2.getBoundingBox(this.structureManager, BlockPos.ZERO, rotation2);
                                    int q;
                                    if (boundingBox2.getYSpan() > 16) {
                                        q = 0;
                                    } else {
                                        q = list2.stream().mapToInt((structureBlockInfox) -> {
                                            if (!boundingBox2.isInside(structureBlockInfox.pos.relative((Direction)structureBlockInfox.state.getValue(JigsawBlock.FACING)))) {
                                                return 0;
                                            } else {
                                                ResourceLocation resourceLocation = new ResourceLocation(structureBlockInfox.nbt.getString("target_pool"));
                                                StructureTemplatePool structureTemplatePool = JigsawPlacement.POOLS.getPool(resourceLocation);
                                                StructureTemplatePool structureTemplatePool2 = JigsawPlacement.POOLS.getPool(structureTemplatePool.getFallback());
                                                return Math.max(structureTemplatePool.getMaxSize(this.structureManager), structureTemplatePool2.getMaxSize(this.structureManager));
                                            }
                                        }).max().orElse(0);
                                    }

                                    Iterator var33 = list2.iterator();

                                    StructureTemplatePool.Projection projection2;
                                    boolean bl3;
                                    int s;
                                    int t;
                                    int v;
                                    BoundingBox boundingBox4;
                                    BlockPos blockPos6;
                                    int y;
                                    do {
                                        StructureTemplate.StructureBlockInfo structureBlockInfo2;
                                        do {
                                            if (!var33.hasNext()) {
                                                continue label117;
                                            }

                                            structureBlockInfo2 = (StructureTemplate.StructureBlockInfo)var33.next();
                                        } while(!JigsawBlock.canAttach(structureBlockInfo, structureBlockInfo2));

                                        BlockPos blockPos4 = structureBlockInfo2.pos;
                                        BlockPos blockPos5 = new BlockPos(blockPos3.getX() - blockPos4.getX(), blockPos3.getY() - blockPos4.getY(), blockPos3.getZ() - blockPos4.getZ());
                                        BoundingBox boundingBox3 = structurePoolElement2.getBoundingBox(this.structureManager, blockPos5, rotation2);
                                        int r = boundingBox3.y0;
                                        projection2 = structurePoolElement2.getProjection();
                                        bl3 = projection2 == StructureTemplatePool.Projection.RIGID;
                                        s = blockPos4.getY();
                                        t = l - s + ((Direction)structureBlockInfo.state.getValue(JigsawBlock.FACING)).getStepY();
                                        if (bl && bl3) {
                                            v = k + t;
                                        } else {
                                            if (m == -1) {
                                                m = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG);
                                            }

                                            v = m - s;
                                        }

                                        int w = v - r;
                                        boundingBox4 = boundingBox3.moved(0, w, 0);
                                        blockPos6 = blockPos5.offset(0, w, 0);
                                        if (q > 0) {
                                            y = Math.max(q + 1, boundingBox4.y1 - boundingBox4.y0);
                                            boundingBox4.y1 = boundingBox4.y0 + y;
                                        }
                                    } while(Shapes.joinIsNotEmpty((VoxelShape)atomicReference4.get(), Shapes.create(AABB.of(boundingBox4).deflate(0.25)), BooleanOp.ONLY_SECOND));

                                    atomicReference4.set(Shapes.joinUnoptimized((VoxelShape)atomicReference4.get(), Shapes.create(AABB.of(boundingBox4)), BooleanOp.ONLY_FIRST));
                                    y = poolElementStructurePiece.getGroundLevelDelta();
                                    int ab;
                                    if (bl3) {
                                        ab = y - t;
                                    } else {
                                        ab = structurePoolElement2.getGroundLevelDelta();
                                    }

                                    PoolElementStructurePiece poolElementStructurePiece2 = this.factory.create(this.structureManager, structurePoolElement2, blockPos6, ab, rotation2, boundingBox4);
                                    int db;
                                    if (bl) {
                                        db = k + l;
                                    } else if (bl3) {
                                        db = v + s;
                                    } else {
                                        if (m == -1) {
                                            m = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG);
                                        }

                                        db = m + t / 2;
                                    }

                                    poolElementStructurePiece.addJunction(new JigsawJunction(blockPos3.getX(), db - l + y, blockPos3.getZ(), t, projection2));
                                    poolElementStructurePiece2.addJunction(new JigsawJunction(blockPos2.getX(), db - s + ab, blockPos2.getZ(), -t, projection));
                                    this.pieces.add(poolElementStructurePiece2);
                                    if (j + 1 <= this.maxDepth) {
                                        this.placing.addLast(new PieceState(poolElementStructurePiece2, atomicReference4, o, j + 1));
                                    }
                                    continue label90;
                                }
                            }
                        } else {
                            JigsawPlacement.LOGGER.warn((String)"Empty or none existent pool: {}", (Object)structureBlockInfo.nbt.getString("target_pool"));
                        }
                    }

                    return;
                }
            }
        }
    }

    static final class PieceState {
        private final PoolElementStructurePiece piece;
        private final AtomicReference<VoxelShape> free;
        private final int boundsTop;
        private final int depth;

        private PieceState(PoolElementStructurePiece poolElementStructurePiece, AtomicReference<VoxelShape> atomicReference, int i, int j) {
            this.piece = poolElementStructurePiece;
            this.free = atomicReference;
            this.boundsTop = i;
            this.depth = j;
        }
    }
}

