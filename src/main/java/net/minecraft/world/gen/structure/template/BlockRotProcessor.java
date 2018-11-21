package net.minecraft.world.gen.structure.template;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class BlockRotProcessor implements StructureProcessor {
    public static final Identifier f_56323655 = new Identifier("block_rot");
    final float integrity;

    public BlockRotProcessor(float f) {
        this.integrity = f;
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
    public Identifier m_20390895() {
        return f_56323655;
    }

    @Override
    public <T> Dynamic<T> m_07504851(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("integrity"), dynamicOps.createFloat(this.integrity))));
    }

    public static <T> BlockRotProcessor m_90427579(Dynamic<T> dynamic) {
        float f = dynamic.getFloat("integrity", 1.0F);
        return new BlockRotProcessor(f);
    }
}

