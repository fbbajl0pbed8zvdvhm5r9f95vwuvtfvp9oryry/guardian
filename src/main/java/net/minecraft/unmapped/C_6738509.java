package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.JigsawBlock;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructurePiece;
import net.minecraft.world.gen.structure.StructureRegistry;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_6738509 {
    private static final Logger f_4962498 = LogManager.getLogger();
    public static final C_6570014 f_9326759 = new C_6570014();

    public static void m_2964124(
        Identifier identifier,
        int i,
        C_6738509.C_5146946 c_5146946,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        BlockPos blockPos,
        List<StructurePiece> list,
        Random random
    ) {
        StructureRegistry.m_5700793();
        new C_6738509.C_1261984(identifier, i, c_5146946, abstractChunkGenerator, structureManager, blockPos, list, random);
    }

    static {
        f_9326759.m_6346789(C_6553606.f_1431785);
    }

    static final class C_0126640 {
        private final C_5110042 f_7277489;
        private final AtomicReference<VoxelShape> f_8387215;
        private final int f_8522559;
        private final int f_0184322;

        private C_0126640(C_5110042 c_5110042, AtomicReference<VoxelShape> atomicReference, int i, int j) {
            this.f_7277489 = c_5110042;
            this.f_8387215 = atomicReference;
            this.f_8522559 = i;
            this.f_0184322 = j;
        }
    }

    static final class C_1261984 {
        private final int f_0121921;
        private final C_6738509.C_5146946 f_4021179;
        private final AbstractChunkGenerator<?> f_6745506;
        private final StructureManager f_0938264;
        private final List<StructurePiece> f_3618361;
        private final Random f_0070492;
        private final Deque<C_6738509.C_0126640> f_6329621 = Queues.newArrayDeque();

        public C_1261984(
            Identifier identifier,
            int i,
            C_6738509.C_5146946 c_5146946,
            AbstractChunkGenerator<?> abstractChunkGenerator,
            StructureManager structureManager,
            BlockPos blockPos,
            List<StructurePiece> list,
            Random random
        ) {
            this.f_0121921 = i;
            this.f_4021179 = c_5146946;
            this.f_6745506 = abstractChunkGenerator;
            this.f_0938264 = structureManager;
            this.f_3618361 = list;
            this.f_0070492 = random;
            BlockRotation blockRotation = BlockRotation.m_3125837(random);
            C_6553606 c_6553606 = C_6738509.f_9326759.m_4360110(identifier);
            C_3694724 c_3694724 = c_6553606.m_3101958(random);
            C_5110042 c_5110042 = c_5146946.create(
                structureManager, c_3694724, blockPos, c_3694724.m_8537191(), blockRotation, c_3694724.m_6175559(structureManager, blockPos, blockRotation)
            );
            StructureBox structureBox = c_5110042.getBounds();
            int j = (structureBox.maxX + structureBox.minX) / 2;
            int k = (structureBox.maxZ + structureBox.minZ) / 2;
            int l = abstractChunkGenerator.m_0951323(j, k, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
            c_5110042.move(0, l - (structureBox.minY + c_5110042.m_1922508()), 0);
            list.add(c_5110042);
            if (i > 0) {
                int m = 80;
                Box box = new Box(j - 80, l - 80, k - 80, j + 80 + 1, l + 80 + 1, k + 80 + 1);
                this.f_6329621
                    .addLast(
                        new C_6738509.C_0126640(
                            c_5110042,
                            new AtomicReference<>(
                                VoxelShapes.join(VoxelShapes.block(box), VoxelShapes.block(Box.m_3699390(structureBox)), BooleanOp.ONLY_FIRST)
                            ),
                            l + 80,
                            0
                        )
                    );

                while (!this.f_6329621.isEmpty()) {
                    C_6738509.C_0126640 c_0126640 = this.f_6329621.removeFirst();
                    this.m_8023537(c_0126640.f_7277489, c_0126640.f_8387215, c_0126640.f_8522559, c_0126640.f_0184322);
                }
            }
        }

        private void m_8023537(C_5110042 c_5110042, AtomicReference<VoxelShape> atomicReference, int i, int j) {
            C_3694724 c_3694724 = c_5110042.m_8508731();
            BlockPos blockPos = c_5110042.m_5958703();
            BlockRotation blockRotation = c_5110042.m_1599826();
            C_6553606.C_2272876 c_2272876 = c_3694724.m_9779435();
            boolean bl = c_2272876 == C_6553606.C_2272876.f_0822411;
            AtomicReference<VoxelShape> atomicReference2 = new AtomicReference<>();
            StructureBox structureBox = c_5110042.getBounds();
            int k = structureBox.minY;

            label121:
            for (StructureTemplate.StructureBlock structureBlock : c_3694724.m_3037341(this.f_0938264, blockPos, blockRotation, this.f_0070492)) {
                Direction direction = structureBlock.state.get(JigsawBlock.FACING);
                BlockPos blockPos2 = structureBlock.pos;
                BlockPos blockPos3 = blockPos2.offset(direction);
                int l = blockPos2.getY() - k;
                int m = -1;
                C_6553606 c_6553606 = C_6738509.f_9326759.m_4360110(new Identifier(structureBlock.nbt.getString("target_pool")));
                C_6553606 c_65536062 = C_6738509.f_9326759.m_4360110(c_6553606.m_5622318());
                if (c_6553606 != C_6553606.f_0028916 && (c_6553606.m_7741893() != 0 || c_6553606 == C_6553606.f_1431785)) {
                    boolean bl2 = structureBox.contains(blockPos3);
                    AtomicReference<VoxelShape> atomicReference3;
                    int n;
                    if (bl2) {
                        atomicReference3 = atomicReference2;
                        n = k;
                        if (atomicReference2.get() == null) {
                            atomicReference2.set(VoxelShapes.block(Box.m_3699390(structureBox)));
                        }
                    } else {
                        atomicReference3 = atomicReference;
                        n = i;
                    }

                    List<C_3694724> list = Lists.newArrayList();
                    if (j != this.f_0121921) {
                        list.addAll(c_6553606.m_2532171(this.f_0070492));
                    }

                    list.addAll(c_65536062.m_2532171(this.f_0070492));

                    for (C_3694724 c_36947242 : list) {
                        if (c_36947242 == C_2181907.f_7456984) {
                            break;
                        }

                        for (BlockRotation blockRotation2 : BlockRotation.m_4336834(this.f_0070492)) {
                            List<StructureTemplate.StructureBlock> list2 = c_36947242.m_3037341(this.f_0938264, BlockPos.ORIGIN, blockRotation2, this.f_0070492);
                            StructureBox structureBox2 = c_36947242.m_6175559(this.f_0938264, BlockPos.ORIGIN, blockRotation2);
                            int p;
                            if (structureBox2.getSpanY() > 16) {
                                p = 0;
                            } else {
                                p = list2.stream().mapToInt(structureBlockx -> {
                                    if (!structureBox2.contains(structureBlockx.pos.offset(structureBlockx.state.get(JigsawBlock.FACING)))) {
                                        return 0;
                                    }

                                    Identifier identifier = new Identifier(structureBlockx.nbt.getString("target_pool"));
                                    C_6553606 c_6553606x = C_6738509.f_9326759.m_4360110(identifier);
                                    C_6553606 c_65536062x = C_6738509.f_9326759.m_4360110(c_6553606x.m_5622318());
                                    return Math.max(c_6553606x.m_6581648(this.f_0938264), c_65536062x.m_6581648(this.f_0938264));
                                }).max().orElse(0);
                            }

                            for (StructureTemplate.StructureBlock structureBlock2 : list2) {
                                if (JigsawBlock.m_2075320(structureBlock, structureBlock2)) {
                                    BlockPos blockPos4 = structureBlock2.pos;
                                    BlockPos blockPos5 = new BlockPos(
                                        blockPos3.getX() - blockPos4.getX(), blockPos3.getY() - blockPos4.getY(), blockPos3.getZ() - blockPos4.getZ()
                                    );
                                    StructureBox structureBox3 = c_36947242.m_6175559(this.f_0938264, blockPos5, blockRotation2);
                                    int r = structureBox3.minY;
                                    C_6553606.C_2272876 c_22728762 = c_36947242.m_9779435();
                                    boolean bl3 = c_22728762 == C_6553606.C_2272876.f_0822411;
                                    int s = blockPos4.getY();
                                    int t = l - s + structureBlock.state.get(JigsawBlock.FACING).getOffsetY();
                                    int u;
                                    if (bl && bl3) {
                                        u = k + t;
                                    } else {
                                        if (m == -1) {
                                            m = this.f_6745506.m_0951323(blockPos2.getX(), blockPos2.getZ(), HeightMap.Type.WORLD_SURFACE_WORLDGEN);
                                        }

                                        u = m - s;
                                    }

                                    int w = u - r;
                                    StructureBox structureBox4 = structureBox3.m_6861541(0, w, 0);
                                    BlockPos blockPos6 = blockPos5.add(0, w, 0);
                                    if (p > 0) {
                                        int x = Math.max(p + 1, structureBox4.maxY - structureBox4.minY);
                                        structureBox4.maxY = structureBox4.minY + x;
                                    }

                                    if (!VoxelShapes.overlap(
                                        atomicReference3.get(), VoxelShapes.block(Box.m_3699390(structureBox4).contract(0.25)), BooleanOp.ONLY_SECOND
                                    )) {
                                        atomicReference3.set(
                                            VoxelShapes.joinUnoptimized(
                                                atomicReference3.get(), VoxelShapes.block(Box.m_3699390(structureBox4)), BooleanOp.ONLY_FIRST
                                            )
                                        );
                                        int y = c_5110042.m_1922508();
                                        int z;
                                        if (bl3) {
                                            z = y - t;
                                        } else {
                                            z = c_36947242.m_8537191();
                                        }

                                        C_5110042 c_51100422 = this.f_4021179.create(this.f_0938264, c_36947242, blockPos6, z, blockRotation2, structureBox4);
                                        int bb;
                                        if (bl) {
                                            bb = k + l;
                                        } else if (bl3) {
                                            bb = u + s;
                                        } else {
                                            if (m == -1) {
                                                m = this.f_6745506.m_0951323(blockPos2.getX(), blockPos2.getZ(), HeightMap.Type.WORLD_SURFACE_WORLDGEN);
                                            }

                                            bb = m + t / 2;
                                        }

                                        c_5110042.m_1536792(new C_6425454(blockPos3.getX(), bb - l + y, blockPos3.getZ(), t, c_22728762));
                                        c_51100422.m_1536792(new C_6425454(blockPos2.getX(), bb - s + z, blockPos2.getZ(), -t, c_2272876));
                                        this.f_3618361.add(c_51100422);
                                        if (j + 1 <= this.f_0121921) {
                                            this.f_6329621.addLast(new C_6738509.C_0126640(c_51100422, atomicReference3, n, j + 1));
                                        }
                                        continue label121;
                                    }
                                }
                            }
                        }
                    }
                } else {
                    C_6738509.f_4962498.warn("Empty or none existent pool: {}", structureBlock.nbt.getString("target_pool"));
                }
            }
        }
    }

    public interface C_5146946 {
        C_5110042 create(
            StructureManager structureManager, C_3694724 c_3694724, BlockPos blockPos, int i, BlockRotation blockRotation, StructureBox structureBox
        );
    }
}

