package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class C_00684922 implements Configuration {
    public final double f_91272392;

    public C_00684922(double d) {
        this.f_91272392 = d;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("probability"), dynamicOps.createDouble(this.f_91272392)))
        );
    }

    public static <T> C_00684922 m_72331821(Dynamic<T> dynamic) {
        float f = dynamic.get("probability").asFloat(0.0F);
        return new C_00684922(f);
    }
}

