package net.minecraft.world.gen.structure.template;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.unmapped.C_46816539;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldView;

public abstract class StructureProcessor {
    @Nullable
    public abstract StructureTemplate.StructureBlock process(
        WorldView worldView,
        BlockPos blockPos,
        StructureTemplate.StructureBlock structureBlock,
        StructureTemplate.StructureBlock structureBlock2,
        StructurePlaceSettings structurePlaceSettings
    );

    protected abstract C_46816539 m_65765934();

    protected abstract <T> Dynamic<T> m_07504851(DynamicOps<T> dynamicOps);

    public <T> Dynamic<T> m_24490983(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.mergeInto(
                this.m_07504851(dynamicOps).getValue(),
                dynamicOps.createString("processor_type"),
                dynamicOps.createString(Registry.STRUCTURE_PROCESSOR.getKey(this.m_65765934()).toString())
            )
        );
    }
}

