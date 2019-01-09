package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;

public class C_7604176 implements DecoratorConfiguration {
    public final int f_0754083;
    public final double f_5348897;
    public final double f_5125955;
    public final HeightMap.Type f_6863579;

    public C_7604176(int i, double d, double e, HeightMap.Type type) {
        this.f_0754083 = i;
        this.f_5348897 = d;
        this.f_5125955 = e;
        this.f_6863579 = type;
    }

    @Override
    public <T> Dynamic<T> m_2732983(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("noise_to_count_ratio"),
                    dynamicOps.createInt(this.f_0754083),
                    dynamicOps.createString("noise_factor"),
                    dynamicOps.createDouble(this.f_5348897),
                    dynamicOps.createString("noise_offset"),
                    dynamicOps.createDouble(this.f_5125955),
                    dynamicOps.createString("heightmap"),
                    dynamicOps.createString(this.f_6863579.getId())
                )
            )
        );
    }

    public static C_7604176 m_6226255(Dynamic<?> dynamic) {
        int i = dynamic.get("noise_to_count_ratio").asInt(10);
        double d = dynamic.get("noise_factor").asDouble(80.0);
        double e = dynamic.get("noise_offset").asDouble(0.0);
        HeightMap.Type type = HeightMap.Type.byId(dynamic.get("heightmap").asString("OCEAN_FLOOR_WG"));
        return new C_7604176(i, d, e, type);
    }
}

