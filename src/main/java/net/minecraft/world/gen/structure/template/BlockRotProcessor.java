package net.minecraft.world.gen.structure.template;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.unmapped.C_8763705;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class BlockRotProcessor extends StructureProcessor {
    private final float integrity;

    public BlockRotProcessor(float f) {
        this.integrity = f;
    }

    public BlockRotProcessor(Dynamic<?> dynamic) {
        this(dynamic.get("integrity").asFloat(1.0F));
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
        return !(this.integrity >= 1.0F) && !(random.nextFloat() <= this.integrity) ? null : structureBlock2;
    }

    @Override
    protected C_8763705 m_7373238() {
        return C_8763705.f_6111528;
    }

    @Override
    protected <T> Dynamic<T> m_9690836(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("integrity"), dynamicOps.createFloat(this.integrity))));
    }
}

