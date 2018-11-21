package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_1189336 implements StructureProcessor {
    public static final Identifier f_3682045 = new Identifier("gravity");
    private final HeightMap.Type f_2170327;
    private final int f_2212115;

    public C_1189336(HeightMap.Type type, int i) {
        this.f_2170327 = type;
        this.f_2212115 = i;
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
    public Identifier m_8707162() {
        return f_3682045;
    }

    @Override
    public <T> Dynamic<T> m_9690836(DynamicOps<T> dynamicOps) {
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

    public static <T> C_1189336 m_7358739(Dynamic<T> dynamic) {
        HeightMap.Type type = HeightMap.Type.byId(dynamic.getString("heightmap", HeightMap.Type.WORLD_SURFACE_WORLDGEN.getId()));
        int i = dynamic.getInt("offset", 0);
        return new C_1189336(type, i);
    }
}

