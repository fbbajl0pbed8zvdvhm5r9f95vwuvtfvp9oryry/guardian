package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class C_0920929 implements Configuration {
    public final boolean f_1097582;

    public C_0920929(boolean bl) {
        this.f_1097582 = bl;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("planted"), dynamicOps.createBoolean(this.f_1097582))));
    }

    public static <T> C_0920929 m_6230288(Dynamic<T> dynamic) {
        boolean bl = dynamic.get("planted").asBoolean(false);
        return new C_0920929(bl);
    }
}

