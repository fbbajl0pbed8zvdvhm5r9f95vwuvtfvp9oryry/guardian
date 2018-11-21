package net.minecraft.world.gen.structure.template;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public interface StructureProcessor {
    <T> Dynamic<T> m_07504851(DynamicOps<T> dynamicOps);

    @Nullable
    StructureTemplate.StructureBlock process(
        WorldView worldView,
        BlockPos blockPos,
        StructureTemplate.StructureBlock structureBlock,
        StructureTemplate.StructureBlock structureBlock2,
        StructurePlaceSettings structurePlaceSettings
    );

    Identifier m_20390895();
}

