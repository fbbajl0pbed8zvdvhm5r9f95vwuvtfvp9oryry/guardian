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
        BlockRotation blockRotation = BlockRotation.m_14471639(random);
        C_79288707 c_79288707 = f_79681339.m_18263858(identifier);
        C_63984096 c_63984096 = c_79288707.m_99157568(random);
        C_11783614 c_11783614 = c_47345405.m_68748360(structureManager, c_63984096, blockPos, 1, blockRotation);
        StructureBox structureBox = c_11783614.getBounds();
        int j = (structureBox.maxX + structureBox.minX) / 2;
        int k = (structureBox.maxZ + structureBox.minZ) / 2;
        c_11783614.move(0, abstractChunkGenerator.m_07203520(j, k, HeightMap.Type.WORLD_SURFACE_WORLDGEN) - structureBox.minY, 0);
        m_83231553(c_47345405, c_11783614, abstractChunkGenerator, structureManager, list, random, 0, i);
    }

    private static void m_83231553(
        C_51272023.C_47345405 c_47345405,
        C_11783614 c_11783614,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        List<StructurePiece> list,
        Random random,
        int i,
        int j
    ) {
        list.add(c_11783614);
        if (i <= j) {
            C_63984096 c_63984096 = c_11783614.m_21767219();
            BlockPos blockPos = c_11783614.m_80792917();
            BlockRotation blockRotation = c_11783614.m_03338396();
            List<StructureBox> list2 = Lists.newArrayList();

            for (StructureTemplate.StructureBlock structureBlock : c_63984096.m_60532257(structureManager, blockPos, blockRotation, random)) {
                Direction direction = structureBlock.state.get(JigsawBlock.FACING);
                BlockPos blockPos2 = structureBlock.pos.offset(direction);
                C_79288707 c_79288707 = f_79681339.m_18263858(new Identifier(structureBlock.nbt.getString("target_pool")));
                C_79288707 c_792887072 = f_79681339.m_18263858(c_79288707.m_64637527());
                if (c_79288707.m_83321369() == 0) {
                    f_16502490.warn("Empty or none existent pool : {}", structureBlock.nbt.getString("target_pool"));
                } else {
                    StructureBox structureBox = c_63984096.m_66276247(structureManager, blockPos, blockRotation);
                    if (i == j
                        || !m_68090104(
                            c_47345405,
                            c_11783614,
                            abstractChunkGenerator,
                            structureManager,
                            list,
                            random,
                            c_63984096,
                            structureBlock,
                            structureBox,
                            list2,
                            blockPos2,
                            c_79288707,
                            i,
                            j
                        )) {
                        m_68090104(
                            c_47345405,
                            c_11783614,
                            abstractChunkGenerator,
                            structureManager,
                            list,
                            random,
                            c_63984096,
                            structureBlock,
                            structureBox,
                            list2,
                            blockPos2,
                            c_792887072,
                            i,
                            j
                        );
                    }
                }
            }
        }
    }

    private static boolean m_68090104(
        C_51272023.C_47345405 c_47345405,
        C_11783614 c_11783614,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        List<StructurePiece> list,
        Random random,
        C_63984096 c_63984096,
        StructureTemplate.StructureBlock structureBlock,
        StructureBox structureBox,
        List<StructureBox> list2,
        BlockPos blockPos,
        C_79288707 c_79288707,
        int i,
        int j
    ) {
        boolean bl = structureBox.contains(blockPos);

        for (int k : c_79288707.m_55996845(random)) {
            C_63984096 c_639840962 = c_79288707.m_24477907(k);
            if (c_639840962 == C_81259507.f_31301275) {
                return true;
            }

            for (BlockRotation blockRotation : BlockRotation.m_46158861(random)) {
                for (StructureTemplate.StructureBlock structureBlock2 : c_639840962.m_60532257(structureManager, new BlockPos(0, 0, 0), blockRotation, random)) {
                    if (JigsawBlock.m_65461835(structureBlock, structureBlock2)) {
                        BlockPos blockPos2 = new BlockPos(
                            blockPos.getX() - structureBlock2.pos.getX(),
                            blockPos.getY() - structureBlock2.pos.getY(),
                            blockPos.getZ() - structureBlock2.pos.getZ()
                        );
                        C_79288707.C_47227365 c_47227365 = c_11783614.m_21767219().m_16441734();
                        C_79288707.C_47227365 c_472273652 = c_639840962.m_16441734();
                        int l = structureBlock.pos.getY() - structureBox.minY;
                        int m = structureBlock2.pos.getY();
                        int n = l - m + structureBlock.state.get(JigsawBlock.FACING).getOffsetY();
                        int o = c_11783614.m_30064379();
                        int p;
                        if (c_472273652 == C_79288707.C_47227365.RIGID) {
                            p = o - n;
                        } else {
                            p = 1;
                        }

                        StructureBox structureBox2 = c_639840962.m_66276247(structureManager, blockPos2, blockRotation);
                        int r;
                        if (c_47227365 == C_79288707.C_47227365.RIGID && c_472273652 == C_79288707.C_47227365.RIGID) {
                            r = structureBox.minY + n;
                        } else {
                            r = abstractChunkGenerator.m_07203520(structureBlock.pos.getX(), structureBlock.pos.getZ(), HeightMap.Type.WORLD_SURFACE_WORLDGEN)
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
                        if (bl && m_04206190(structureBox, list2, structureBox2) || m_23082636(list, structureBox2)) {
                            if (bl) {
                                list2.add(structureBox2);
                            }

                            C_11783614 c_117836142 = c_47345405.m_68748360(structureManager, c_639840962, blockPos2, p, blockRotation);
                            int u;
                            if (c_47227365 == C_79288707.C_47227365.RIGID) {
                                u = structureBox.minY + l;
                            } else if (c_472273652 == C_79288707.C_47227365.RIGID) {
                                u = r + m;
                            } else {
                                u = abstractChunkGenerator.m_07203520(
                                        structureBlock.pos.getX(), structureBlock.pos.getZ(), HeightMap.Type.WORLD_SURFACE_WORLDGEN
                                    )
                                    - 1
                                    + n / 2;
                            }

                            c_11783614.m_78668960(new C_68695494(blockPos.getX(), u - l + o, blockPos.getZ(), n, c_472273652));
                            c_117836142.m_78668960(new C_68695494(structureBlock.pos.getX(), u - m + p, structureBlock.pos.getZ(), -n, c_63984096.m_16441734()));
                            m_83231553(c_47345405, c_117836142, abstractChunkGenerator, structureManager, list, random, i + 1, j);
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    private static boolean m_04206190(StructureBox structureBox, List<StructureBox> list, StructureBox structureBox2) {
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

    private static boolean m_23082636(List<StructurePiece> list, StructureBox structureBox) {
        for (StructurePiece structurePiece : list) {
            if (structureBox.intersects(structurePiece.getBounds())) {
                return false;
            }
        }

        return true;
    }

    static {
        f_79681339.m_22534828(new C_79288707(new Identifier("empty"), new Identifier("empty"), ImmutableList.of(), C_79288707.C_47227365.RIGID));
    }

    public interface C_47345405 {
        C_11783614 m_68748360(StructureManager structureManager, C_63984096 c_63984096, BlockPos blockPos, int i, BlockRotation blockRotation);
    }
}

