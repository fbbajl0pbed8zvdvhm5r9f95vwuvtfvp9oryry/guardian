package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.block.BlockRotation;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructurePiece;
import net.minecraft.world.gen.structure.template.BlockRotProcessor;
import net.minecraft.world.gen.structure.template.StructureManager;

public class C_92911798 {
    public static void m_12928752(
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        BlockPos blockPos,
        List<StructurePiece> list,
        WorldGenRandom worldGenRandom
    ) {
        C_51272023.m_00687008(
            new Identifier("pillager_outpost/base_plates"),
            7,
            C_92911798.C_35259543::new,
            abstractChunkGenerator,
            structureManager,
            blockPos,
            list,
            worldGenRandom
        );
    }

    static {
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("pillager_outpost/base_plates"),
                    new Identifier("empty"),
                    ImmutableList.of(Pair.of(new C_12705784("pillager_outpost/base_plate"), 1)),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("pillager_outpost/towers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        Pair.of(
                            new C_66833121(
                                ImmutableList.of(
                                    new C_12705784("pillager_outpost/watchtower"),
                                    new C_12705784("pillager_outpost/watchtower_overgrown", ImmutableList.of(new BlockRotProcessor(0.05F)))
                                )
                            ),
                            1
                        )
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("pillager_outpost/feature_plates"),
                    new Identifier("empty"),
                    ImmutableList.of(Pair.of(new C_12705784("pillager_outpost/feature_plate"), 1)),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("pillager_outpost/features"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        Pair.of(new C_12705784("pillager_outpost/feature_cage1"), 1),
                        Pair.of(new C_12705784("pillager_outpost/feature_cage2"), 1),
                        Pair.of(new C_12705784("pillager_outpost/feature_logs"), 1),
                        Pair.of(new C_12705784("pillager_outpost/feature_tent1"), 1),
                        Pair.of(new C_12705784("pillager_outpost/feature_tent2"), 1),
                        Pair.of(new C_12705784("pillager_outpost/feature_targets"), 1),
                        Pair.of(C_81259507.f_31301275, 6)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
    }

    public static class C_35259543 extends C_11783614 {
        public C_35259543(
            StructureManager structureManager, C_63984096 c_63984096, BlockPos blockPos, int i, BlockRotation blockRotation, StructureBox structureBox
        ) {
            super(C_16447690.f_37999130, structureManager, c_63984096, blockPos, i, blockRotation, structureBox);
        }

        public C_35259543(StructureManager structureManager, NbtCompound nbtCompound) {
            super(structureManager, nbtCompound, C_16447690.f_37999130);
        }
    }
}

