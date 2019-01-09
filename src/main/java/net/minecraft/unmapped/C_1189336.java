package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_1189336 extends StructureProcessor {
    private final HeightMap.Type f_2170327;
    private final int f_2212115;

    public C_1189336(HeightMap.Type type, int i) {
        this.f_2170327 = type;
        this.f_2212115 = i;
    }

    public C_1189336(Dynamic<?> dynamic) {
        this(HeightMap.Type.byId(dynamic.get("heightmap").asString(HeightMap.Type.WORLD_SURFACE_WORLDGEN.getId())), dynamic.get("offset").asInt(0));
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
        int i = worldView.getHeight(this.f_2170327, structureBlock2.pos.getX(), structureBlock2.pos.getZ()) + this.f_2212115;
        int j = structureBlock.pos.getY();
        return new StructureTemplate.StructureBlock(
            new BlockPos(structureBlock2.pos.getX(), i + j, structureBlock2.pos.getZ()), structureBlock2.state, structureBlock2.nbt
        );
    }

    @Override
    protected C_8763705 m_7373238() {
        return C_8763705.f_3688866;
    }

    @Override
    protected <T> Dynamic<T> m_9690836(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("heightmap"),
                    dynamicOps.createString(this.f_2170327.getId()),
                    dynamicOps.createString("offset"),
                    dynamicOps.createInt(this.f_2212115)
                )
            )
        );
    }
}

