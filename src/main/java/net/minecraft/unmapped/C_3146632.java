package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.Configuration;

public class C_3146632 implements Configuration {
    public final Identifier f_6118841;
    public final int f_5471751;

    public C_3146632(String string, int i) {
        this.f_6118841 = new Identifier(string);
        this.f_5471751 = i;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("start_pool"),
                    dynamicOps.createString(this.f_6118841.toString()),
                    dynamicOps.createString("size"),
                    dynamicOps.createInt(this.f_5471751)
                )
            )
        );
    }

    public static <T> C_3146632 m_3483410(Dynamic<T> dynamic) {
        String string = dynamic.get("start_pool").asString("");
        int i = dynamic.get("size").asInt(6);
        return new C_3146632(string, i);
    }
}

