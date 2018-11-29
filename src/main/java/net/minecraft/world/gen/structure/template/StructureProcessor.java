package net.minecraft.world.gen.structure.template;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.unmapped.C_8763705;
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

    protected abstract C_8763705 m_7373238();

    protected abstract <T> Dynamic<T> m_9690836(DynamicOps<T> dynamicOps);

    public <T> Dynamic<T> m_9350297(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.mergeInto(
                this.m_9690836(dynamicOps).getValue(),
                dynamicOps.createString("processor_type"),
                dynamicOps.createString(Registry.f_2367048.getKey(this.m_7373238()).toString())
            )
        );
    }
}

