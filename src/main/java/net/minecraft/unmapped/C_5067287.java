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

public class C_5067287 extends StructureProcessor {
    private final ImmutableList<C_5121313> f_3574745;

    public C_5067287(ImmutableList<C_5121313> immutableList) {
        this.f_3574745 = immutableList;
    }

    public C_5067287(Dynamic<?> dynamic) {
        this(dynamic.get("rules").flatMap(Dynamic::getStream).orElse(Stream.empty()).map(C_5121313::m_5614208).collect(ImmutableList.toImmutableList()));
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

        for (C_5121313 c_5121313 : this.f_3574745) {
            if (c_5121313.m_9595718(structureBlock2.state, blockState, random)) {
                return new StructureTemplate.StructureBlock(structureBlock2.pos, c_5121313.m_0081872(), c_5121313.m_7039169());
            }
        }

        return structureBlock2;
    }

    @Override
    protected C_8763705 m_7373238() {
        return C_8763705.f_5336621;
    }

    @Override
    protected <T> Dynamic<T> m_9690836(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("rules"),
                    dynamicOps.createList(this.f_3574745.stream().map(c_5121313 -> c_5121313.m_8251729(dynamicOps).getValue()))
                )
            )
        );
    }
}

