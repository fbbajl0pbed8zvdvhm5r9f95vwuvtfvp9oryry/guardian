package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_13235141 extends StructureProcessor {
    private final ImmutableList<C_81010548> f_42940375;

    public C_13235141(ImmutableList<C_81010548> immutableList) {
        this.f_42940375 = immutableList;
    }

    public C_13235141(Dynamic<?> dynamic) {
        this(dynamic.get("rules").flatMap(Dynamic::getStream).orElse(Stream.empty()).map(C_81010548::m_57850850).collect(ImmutableList.toImmutableList()));
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlock process(
        WorldView worldView,
        BlockPos blockPos,
        StructureTemplate.StructureBlock structureBlock,
        StructureTemplate.StructureBlock structureBlock2,
        StructurePlaceSettings structurePlaceSettings
    ) {
        Random random = new Random(MathHelper.hashCode(structureBlock2.pos));
        BlockState blockState = worldView.getBlockState(structureBlock2.pos);

        for (C_81010548 c_81010548 : this.f_42940375) {
            if (c_81010548.m_43864319(structureBlock2.state, blockState, random)) {
                return new StructureTemplate.StructureBlock(structureBlock2.pos, c_81010548.m_01002365(), c_81010548.m_18236393());
            }
        }

        return structureBlock2;
    }

    @Override
    protected C_46816539 m_65765934() {
        return C_46816539.f_92991329;
    }

    @Override
    protected <T> Dynamic<T> m_07504851(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("rules"),
                    dynamicOps.createList(this.f_42940375.stream().map(c_81010548 -> c_81010548.m_76603090(dynamicOps).getValue()))
                )
            )
        );
    }
}

