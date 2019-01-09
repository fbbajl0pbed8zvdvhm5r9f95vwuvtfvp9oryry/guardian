package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;

public class C_80862044 implements DecoratorConfiguration {
    public final int f_55325029;
    public final double f_61727001;
    public final double f_87524129;
    public final HeightMap.Type f_04870126;

    public C_80862044(int i, double d, double e, HeightMap.Type type) {
        this.f_55325029 = i;
        this.f_61727001 = d;
        this.f_87524129 = e;
        this.f_04870126 = type;
    }

    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("noise_to_count_ratio"),
                    dynamicOps.createInt(this.f_55325029),
                    dynamicOps.createString("noise_factor"),
                    dynamicOps.createDouble(this.f_61727001),
                    dynamicOps.createString("noise_offset"),
                    dynamicOps.createDouble(this.f_87524129),
                    dynamicOps.createString("heightmap"),
                    dynamicOps.createString(this.f_04870126.getId())
                )
            )
        );
    }

    public static C_80862044 m_88410630(Dynamic<?> dynamic) {
        int i = dynamic.get("noise_to_count_ratio").asInt(10);
        double d = dynamic.get("noise_factor").asDouble(80.0);
        double e = dynamic.get("noise_offset").asDouble(0.0);
        HeightMap.Type type = HeightMap.Type.byId(dynamic.get("heightmap").asString("OCEAN_FLOOR_WG"));
        return new C_80862044(i, d, e, type);
    }
}

