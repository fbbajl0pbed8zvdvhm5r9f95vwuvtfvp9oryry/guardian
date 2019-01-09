package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class C_8814697 implements Configuration {
    public final double f_0937652;

    public C_8814697(double d) {
        this.f_0937652 = d;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("probability"), dynamicOps.createDouble(this.f_0937652))));
    }

    public static <T> C_8814697 m_7298334(Dynamic<T> dynamic) {
        float f = dynamic.get("probability").asFloat(0.0F);
        return new C_8814697(f);
    }
}

