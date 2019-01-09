package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.Configuration;

public class C_72373046 implements Configuration {
    public final Identifier f_05545296;
    public final int f_87494105;

    public C_72373046(String string, int i) {
        this.f_05545296 = new Identifier(string);
        this.f_87494105 = i;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("start_pool"),
                    dynamicOps.createString(this.f_05545296.toString()),
                    dynamicOps.createString("size"),
                    dynamicOps.createInt(this.f_87494105)
                )
            )
        );
    }

    public static <T> C_72373046 m_91934699(Dynamic<T> dynamic) {
        String string = dynamic.get("start_pool").asString("");
        int i = dynamic.get("size").asInt(6);
        return new C_72373046(string, i);
    }
}

