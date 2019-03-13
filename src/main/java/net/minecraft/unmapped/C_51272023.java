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

public class C_51272023 {
    private static final Logger f_16502490 = LogManager.getLogger();
    public static final C_34728256 f_79681339 = new C_34728256();

    public static void m_00687008(
        Identifier identifier,
        int i,
        C_51272023.C_47345405 c_47345405,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        BlockPos blockPos,
        List<StructurePiece> list,
        Random random
    ) {
        StructureRegistry.m_36321022();
        new C_51272023.C_64481811(identifier, i, c_47345405, abstractChunkGenerator, structureManager, blockPos, list, random);
    }

    static {
        f_79681339.m_22534828(C_79288707.f_42630042);
    }

    static final class C_08856788 {
        private final C_11783614 f_76554287;
        private final AtomicReference<VoxelShape> f_26774983;
        private final int f_64682961;
        private final int f_09437493;

        private C_08856788(C_11783614 c_11783614, AtomicReference<VoxelShape> atomicReference, int i, int j) {
            this.f_76554287 = c_11783614;
            this.f_26774983 = atomicReference;
            this.f_64682961 = i;
            this.f_09437493 = j;
        }
    }

    public interface C_47345405 {
        C_11783614 m_68748360(
            StructureManager structureManager, C_63984096 c_63984096, BlockPos blockPos, int i, BlockRotation blockRotation, StructureBox structureBox
        );
    }

    static final class C_64481811 {
        private final int f_69770381;
        private final C_51272023.C_47345405 f_40880632;
        private final AbstractChunkGenerator<?> f_43372206;
        private final StructureManager f_28422037;
        private final List<StructurePiece> f_91455207;
        private final Random f_81644332;
        private final Deque<C_51272023.C_08856788> f_75489859 = Queues.newArrayDeque();

        public C_64481811(
            Identifier identifier,
            int i,
            C_51272023.C_47345405 c_47345405,
            AbstractChunkGenerator<?> abstractChunkGenerator,
            StructureManager structureManager,
            BlockPos blockPos,
            List<StructurePiece> list,
            Random random
        ) {
            this.f_69770381 = i;
            this.f_40880632 = c_47345405;
            this.f_43372206 = abstractChunkGenerator;
            this.f_28422037 = structureManager;
            this.f_91455207 = list;
            this.f_81644332 = random;
            BlockRotation blockRotation = BlockRotation.m_14471639(random);
            C_79288707 c_79288707 = C_51272023.f_79681339.m_18263858(identifier);
            C_63984096 c_63984096 = c_79288707.m_99157568(random);
            C_11783614 c_11783614 = c_47345405.m_68748360(
                structureManager,
                c_63984096,
                blockPos,
                c_63984096.m_65680920(),
                blockRotation,
                c_63984096.m_66276247(structureManager, blockPos, blockRotation)
            );
            StructureBox structureBox = c_11783614.getBounds();
            int j = (structureBox.maxX + structureBox.minX) / 2;
            int k = (structureBox.maxZ + structureBox.minZ) / 2;
            int l = abstractChunkGenerator.m_75724241(j, k, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
            c_11783614.move(0, l - (structureBox.minY + c_11783614.m_30064379()), 0);
            list.add(c_11783614);
            if (i > 0) {
                int m = 80;
                Box box = new Box(j - 80, l - 80, k - 80, j + 80 + 1, l + 80 + 1, k + 80 + 1);
                this.f_75489859
                    .addLast(
                        new C_51272023.C_08856788(
                            c_11783614,
                            new AtomicReference<>(
                                VoxelShapes.join(VoxelShapes.block(box), VoxelShapes.block(Box.m_03149041(structureBox)), BooleanOp.ONLY_FIRST)
                            ),
                            l + 80,
                            0
                        )
                    );

                while (!this.f_75489859.isEmpty()) {
                    C_51272023.C_08856788 c_08856788 = this.f_75489859.removeFirst();
                    this.m_58533997(c_08856788.f_76554287, c_08856788.f_26774983, c_08856788.f_64682961, c_08856788.f_09437493);
                }
            }
        }

        private void m_58533997(C_11783614 c_11783614, AtomicReference<VoxelShape> atomicReference, int i, int j) {
            C_63984096 c_63984096 = c_11783614.m_21767219();
            BlockPos blockPos = c_11783614.m_80792917();
            BlockRotation blockRotation = c_11783614.m_03338396();
            C_79288707.C_47227365 c_47227365 = c_63984096.m_16441734();
            boolean bl = c_47227365 == C_79288707.C_47227365.RIGID;
            AtomicReference<VoxelShape> atomicReference2 = new AtomicReference<>();
            StructureBox structureBox = c_11783614.getBounds();
            int k = structureBox.minY;

            label121:
            for (StructureTemplate.StructureBlock structureBlock : c_63984096.m_60532257(this.f_28422037, blockPos, blockRotation, this.f_81644332)) {
                Direction direction = structureBlock.state.get(JigsawBlock.FACING);
                BlockPos blockPos2 = structureBlock.pos;
                BlockPos blockPos3 = blockPos2.offset(direction);
                int l = blockPos2.getY() - k;
                int m = -1;
                C_79288707 c_79288707 = C_51272023.f_79681339.m_18263858(new Identifier(structureBlock.nbt.getString("target_pool")));
                C_79288707 c_792887072 = C_51272023.f_79681339.m_18263858(c_79288707.m_64637527());
                if (c_79288707 != C_79288707.f_31880446 && (c_79288707.m_83321369() != 0 || c_79288707 == C_79288707.f_42630042)) {
                    boolean bl2 = structureBox.contains(blockPos3);
                    AtomicReference<VoxelShape> atomicReference3;
                    int n;
                    if (bl2) {
                        atomicReference3 = atomicReference2;
                        n = k;
                        if (atomicReference2.get() == null) {
                            atomicReference2.set(VoxelShapes.block(Box.m_03149041(structureBox)));
                        }
                    } else {
                        atomicReference3 = atomicReference;
                        n = i;
                    }

                    List<C_63984096> list = Lists.newArrayList();
                    if (j != this.f_69770381) {
                        list.addAll(c_79288707.m_55996845(this.f_81644332));
                    }

                    list.addAll(c_792887072.m_55996845(this.f_81644332));

                    for (C_63984096 c_639840962 : list) {
                        if (c_639840962 == C_81259507.f_31301275) {
                            break;
                        }

                        for (BlockRotation blockRotation2 : BlockRotation.m_46158861(this.f_81644332)) {
                            List<StructureTemplate.StructureBlock> list2 = c_639840962.m_60532257(
                                this.f_28422037, BlockPos.ORIGIN, blockRotation2, this.f_81644332
                            );
                            StructureBox structureBox2 = c_639840962.m_66276247(this.f_28422037, BlockPos.ORIGIN, blockRotation2);
                            int p;
                            if (structureBox2.getSpanY() > 16) {
                                p = 0;
                            } else {
                                p = list2.stream().mapToInt(structureBlockx -> {
                                    if (!structureBox2.contains(structureBlockx.pos.offset(structureBlockx.state.get(JigsawBlock.FACING)))) {
                                        return 0;
                                    }

                                    Identifier identifier = new Identifier(structureBlockx.nbt.getString("target_pool"));
                                    C_79288707 c_79288707x = C_51272023.f_79681339.m_18263858(identifier);
                                    C_79288707 c_792887072x = C_51272023.f_79681339.m_18263858(c_79288707x.m_64637527());
                                    return Math.max(c_79288707x.m_07326062(this.f_28422037), c_792887072x.m_07326062(this.f_28422037));
                                }).max().orElse(0);
                            }

                            for (StructureTemplate.StructureBlock structureBlock2 : list2) {
                                if (JigsawBlock.m_65461835(structureBlock, structureBlock2)) {
                                    BlockPos blockPos4 = structureBlock2.pos;
                                    BlockPos blockPos5 = new BlockPos(
                                        blockPos3.getX() - blockPos4.getX(), blockPos3.getY() - blockPos4.getY(), blockPos3.getZ() - blockPos4.getZ()
                                    );
                                    StructureBox structureBox3 = c_639840962.m_66276247(this.f_28422037, blockPos5, blockRotation2);
                                    int r = structureBox3.minY;
                                    C_79288707.C_47227365 c_472273652 = c_639840962.m_16441734();
                                    boolean bl3 = c_472273652 == C_79288707.C_47227365.RIGID;
                                    int s = blockPos4.getY();
                                    int t = l - s + structureBlock.state.get(JigsawBlock.FACING).getOffsetY();
                                    int u;
                                    if (bl && bl3) {
                                        u = k + t;
                                    } else {
                                        if (m == -1) {
                                            m = this.f_43372206.m_75724241(blockPos2.getX(), blockPos2.getZ(), HeightMap.Type.WORLD_SURFACE_WORLDGEN);
                                        }

                                        u = m + t;
                                    }

                                    int w = u - r;
                                    StructureBox structureBox4 = structureBox3.m_62110855(0, w, 0);
                                    BlockPos blockPos6 = blockPos5.add(0, w, 0);
                                    if (p > 0) {
                                        int x = Math.max(p + 1, structureBox4.maxY - structureBox4.minY);
                                        structureBox4.maxY = structureBox4.minY + x;
                                    }

                                    if (!VoxelShapes.overlap(
                                        atomicReference3.get(), VoxelShapes.block(Box.m_03149041(structureBox4).contract(0.25)), BooleanOp.ONLY_SECOND
                                    )) {
                                        atomicReference3.set(
                                            VoxelShapes.joinUnoptimized(
                                                atomicReference3.get(), VoxelShapes.block(Box.m_03149041(structureBox4)), BooleanOp.ONLY_FIRST
                                            )
                                        );
                                        int y = c_11783614.m_30064379();
                                        int z;
                                        if (bl3) {
                                            z = y - t;
                                        } else {
                                            z = c_639840962.m_65680920();
                                        }

                                        C_11783614 c_117836142 = this.f_40880632
                                            .m_68748360(this.f_28422037, c_639840962, blockPos6, z, blockRotation2, structureBox4);
                                        int bb;
                                        if (bl) {
                                            bb = k + l;
                                        } else if (bl3) {
                                            bb = u + s;
                                        } else {
                                            if (m == -1) {
                                                m = this.f_43372206.m_75724241(blockPos2.getX(), blockPos2.getZ(), HeightMap.Type.WORLD_SURFACE_WORLDGEN);
                                            }

                                            bb = m + t / 2;
                                        }

                                        c_11783614.m_78668960(new C_68695494(blockPos3.getX(), bb - l + y, blockPos3.getZ(), t, c_472273652));
                                        c_117836142.m_78668960(new C_68695494(blockPos2.getX(), bb - s + z, blockPos2.getZ(), -t, c_47227365));
                                        this.f_91455207.add(c_117836142);
                                        if (j + 1 <= this.f_69770381) {
                                            this.f_75489859.addLast(new C_51272023.C_08856788(c_117836142, atomicReference3, n, j + 1));
                                        }
                                        continue label121;
                                    }
                                }
                            }
                        }
                    }
                } else {
                    C_51272023.f_16502490.warn("Empty or none existent pool: {}", structureBlock.nbt.getString("target_pool"));
                }
            }
        }
    }
}

