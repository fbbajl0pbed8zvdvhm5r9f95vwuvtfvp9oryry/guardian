package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class C_03547600 implements Configuration {
    public final boolean f_84164815;

    public C_03547600(boolean bl) {
        this.f_84164815 = bl;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("planted"), dynamicOps.createBoolean(this.f_84164815))));
    }

    public static <T> C_03547600 m_99430831(Dynamic<T> dynamic) {
        boolean bl = dynamic.get("planted").asBoolean(false);
        return new C_03547600(bl);
    }
}

