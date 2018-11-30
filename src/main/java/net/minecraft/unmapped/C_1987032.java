package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_1987032 extends StructureProcessor {
    public static final C_1987032 f_5818782 = new C_1987032();

    private C_1987032() {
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
        return structureBlock2;
    }

    @Override
    protected C_8763705 m_7373238() {
        return C_8763705.f_2312531;
    }

    @Override
    protected <T> Dynamic<T> m_9690836(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.emptyMap());
    }
}

