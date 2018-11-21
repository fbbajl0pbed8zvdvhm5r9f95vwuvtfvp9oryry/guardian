package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.JigsawBlock;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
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
        BlockRotation blockRotation = BlockRotation.m_3125837(random);
        C_6553606 c_6553606 = f_9326759.m_4360110(identifier);
        C_3694724 c_3694724 = c_6553606.m_3101958(random);
        C_5110042 c_5110042 = c_5146946.create(structureManager, c_3694724, blockPos, 1, blockRotation);
        StructureBox structureBox = c_5110042.getBounds();
        int j = (structureBox.maxX + structureBox.minX) / 2;
        int k = (structureBox.maxZ + structureBox.minZ) / 2;
        c_5110042.move(0, abstractChunkGenerator.m_4186031(j, k, HeightMap.Type.WORLD_SURFACE_WORLDGEN) - structureBox.minY, 0);
        m_7557055(c_5146946, c_5110042, abstractChunkGenerator, structureManager, list, random, 0, i);
    }

    private static void m_7557055(
        C_6738509.C_5146946 c_5146946,
        C_5110042 c_5110042,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        List<StructurePiece> list,
        Random random,
        int i,
        int j
    ) {
        list.add(c_5110042);
        if (i <= j) {
            C_3694724 c_3694724 = c_5110042.m_8508731();
            BlockPos blockPos = c_5110042.m_5958703();
            BlockRotation blockRotation = c_5110042.m_1599826();
            List<StructureBox> list2 = Lists.newArrayList();

            for (StructureTemplate.StructureBlock structureBlock : c_3694724.m_3037341(structureManager, blockPos, blockRotation, random)) {
                Direction direction = structureBlock.state.get(JigsawBlock.FACING);
                BlockPos blockPos2 = structureBlock.pos.offset(direction);
                C_6553606 c_6553606 = f_9326759.m_4360110(new Identifier(structureBlock.nbt.getString("target_pool")));
                C_6553606 c_65536062 = f_9326759.m_4360110(c_6553606.m_5622318());
                if (c_6553606.m_7741893() == 0) {
                    f_4962498.warn("Empty or none existent pool : {}", structureBlock.nbt.getString("target_pool"));
                } else {
                    StructureBox structureBox = c_3694724.m_6175559(structureManager, blockPos, blockRotation);
                    if (i == j
                        || !m_2418563(
                            c_5146946,
                            c_5110042,
                            abstractChunkGenerator,
                            structureManager,
                            list,
                            random,
                            c_3694724,
                            structureBlock,
                            structureBox,
                            list2,
                            blockPos2,
                            c_6553606,
                            i,
                            j
                        )) {
                        m_2418563(
                            c_5146946,
                            c_5110042,
                            abstractChunkGenerator,
                            structureManager,
                            list,
                            random,
                            c_3694724,
                            structureBlock,
                            structureBox,
                            list2,
                            blockPos2,
                            c_65536062,
                            i,
                            j
                        );
                    }
                }
            }
        }
    }

    private static boolean m_2418563(
        C_6738509.C_5146946 c_5146946,
        C_5110042 c_5110042,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        List<StructurePiece> list,
        Random random,
        C_3694724 c_3694724,
        StructureTemplate.StructureBlock structureBlock,
        StructureBox structureBox,
        List<StructureBox> list2,
        BlockPos blockPos,
        C_6553606 c_6553606,
        int i,
        int j
    ) {
        boolean bl = structureBox.contains(blockPos);

        for (int k : c_6553606.m_2532171(random)) {
            C_3694724 c_36947242 = c_6553606.m_1921861(k);
            if (c_36947242 == C_2181907.f_7456984) {
                return true;
            }

            for (BlockRotation blockRotation : BlockRotation.m_4336834(random)) {
                for (StructureTemplate.StructureBlock structureBlock2 : c_36947242.m_3037341(structureManager, new BlockPos(0, 0, 0), blockRotation, random)) {
                    if (JigsawBlock.m_2075320(structureBlock, structureBlock2)) {
                        BlockPos blockPos2 = new BlockPos(
                            blockPos.getX() - structureBlock2.pos.getX(),
                            blockPos.getY() - structureBlock2.pos.getY(),
                            blockPos.getZ() - structureBlock2.pos.getZ()
                        );
                        C_6553606.C_2272876 c_2272876 = c_5110042.m_8508731().m_9779435();
                        C_6553606.C_2272876 c_22728762 = c_36947242.m_9779435();
                        int l = structureBlock.pos.getY() - structureBox.minY;
                        int m = structureBlock2.pos.getY();
                        int n = l - m + structureBlock.state.get(JigsawBlock.FACING).getOffsetY();
                        int o = c_5110042.m_1922508();
                        int p;
                        if (c_22728762 == C_6553606.C_2272876.f_0822411) {
                            p = o - n;
                        } else {
                            p = 1;
                        }

                        StructureBox structureBox2 = c_36947242.m_6175559(structureManager, blockPos2, blockRotation);
                        int r;
                        if (c_2272876 == C_6553606.C_2272876.f_0822411 && c_22728762 == C_6553606.C_2272876.f_0822411) {
                            r = structureBox.minY + n;
                        } else {
                            r = abstractChunkGenerator.m_4186031(structureBlock.pos.getX(), structureBlock.pos.getZ(), HeightMap.Type.WORLD_SURFACE_WORLDGEN)
                                - 1
                                + n;
                        }

                        int t = r - structureBox2.minY;
                        structureBox2.move(0, t, 0);
                        if (structureBox2.maxY - structureBox2.minY < 16) {
                            structureBox2.maxY += 8;
                            structureBox2.minY -= 8;
                        }

                        blockPos2 = blockPos2.add(0, t, 0);
                        if (bl && m_7069661(structureBox, list2, structureBox2) || m_1854422(list, structureBox2)) {
                            if (bl) {
                                list2.add(structureBox2);
                            }

                            C_5110042 c_51100422 = c_5146946.create(structureManager, c_36947242, blockPos2, p, blockRotation);
                            int u;
                            if (c_2272876 == C_6553606.C_2272876.f_0822411) {
                                u = structureBox.minY + l;
                            } else if (c_22728762 == C_6553606.C_2272876.f_0822411) {
                                u = r + m;
                            } else {
                                u = abstractChunkGenerator.m_4186031(
                                        structureBlock.pos.getX(), structureBlock.pos.getZ(), HeightMap.Type.WORLD_SURFACE_WORLDGEN
                                    )
                                    - 1
                                    + n / 2;
                            }

                            c_5110042.m_1536792(new C_6425454(blockPos.getX(), u - l + o, blockPos.getZ(), n, c_22728762));
                            c_51100422.m_1536792(new C_6425454(structureBlock.pos.getX(), u - m + p, structureBlock.pos.getZ(), -n, c_3694724.m_9779435()));
                            m_7557055(c_5146946, c_51100422, abstractChunkGenerator, structureManager, list, random, i + 1, j);
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    private static boolean m_7069661(StructureBox structureBox, List<StructureBox> list, StructureBox structureBox2) {
        if (structureBox2.minX >= structureBox.minX
            && structureBox2.maxX <= structureBox.maxX
            && structureBox2.minZ >= structureBox.minZ
            && structureBox2.maxZ <= structureBox.maxZ) {
            for (StructureBox structureBox3 : list) {
                if (structureBox2.intersects(structureBox3)) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static boolean m_1854422(List<StructurePiece> list, StructureBox structureBox) {
        for (StructurePiece structurePiece : list) {
            if (structureBox.intersects(structurePiece.getBounds())) {
                return false;
            }
        }

        return true;
    }

    static {
        f_9326759.m_6346789(new C_6553606(new Identifier("empty"), new Identifier("empty"), ImmutableList.of(), C_6553606.C_2272876.f_0822411));
    }

    public interface C_5146946 {
        C_5110042 create(StructureManager structureManager, C_3694724 c_3694724, BlockPos blockPos, int i, BlockRotation blockRotation);
    }
}

