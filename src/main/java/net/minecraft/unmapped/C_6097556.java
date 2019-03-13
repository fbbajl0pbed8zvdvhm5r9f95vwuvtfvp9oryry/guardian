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

public class C_6097556 {
    public static void m_5905981(
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        BlockPos blockPos,
        List<StructurePiece> list,
        WorldGenRandom worldGenRandom
    ) {
        C_6738509.m_2964124(
            new Identifier("pillager_outpost/base_plates"),
            7,
            C_6097556.C_5161810::new,
            abstractChunkGenerator,
            structureManager,
            blockPos,
            list,
            worldGenRandom
        );
    }

    static {
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("pillager_outpost/base_plates"),
                    new Identifier("empty"),
                    ImmutableList.of(Pair.of(new C_2328505("pillager_outpost/base_plate"), 1)),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("pillager_outpost/towers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        Pair.of(
                            new C_8745078(
                                ImmutableList.of(
                                    new C_2328505("pillager_outpost/watchtower"),
                                    new C_2328505("pillager_outpost/watchtower_overgrown", ImmutableList.of(new BlockRotProcessor(0.05F)))
                                )
                            ),
                            1
                        )
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("pillager_outpost/feature_plates"),
                    new Identifier("empty"),
                    ImmutableList.of(Pair.of(new C_2328505("pillager_outpost/feature_plate"), 1)),
                    C_6553606.C_2272876.f_6832226
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("pillager_outpost/features"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        Pair.of(new C_2328505("pillager_outpost/feature_cage1"), 1),
                        Pair.of(new C_2328505("pillager_outpost/feature_cage2"), 1),
                        Pair.of(new C_2328505("pillager_outpost/feature_logs"), 1),
                        Pair.of(new C_2328505("pillager_outpost/feature_tent1"), 1),
                        Pair.of(new C_2328505("pillager_outpost/feature_tent2"), 1),
                        Pair.of(new C_2328505("pillager_outpost/feature_targets"), 1),
                        Pair.of(C_2181907.f_7456984, 6)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
    }

    public static class C_5161810 extends C_5110042 {
        public C_5161810(
            StructureManager structureManager, C_3694724 c_3694724, BlockPos blockPos, int i, BlockRotation blockRotation, StructureBox structureBox
        ) {
            super(C_5169260.f_3448695, structureManager, c_3694724, blockPos, i, blockRotation, structureBox);
        }

        public C_5161810(StructureManager structureManager, NbtCompound nbtCompound) {
            super(structureManager, nbtCompound, C_5169260.f_3448695);
        }
    }
}

