package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.datafixers.Dynamic;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resource.Identifier;

public class C_9319469 {
    private static final Map<Identifier, Function<Dynamic<?>, ? extends C_3694724>> f_4929265 = Maps.newHashMap();

    public static <T> C_3694724 m_6293788(Dynamic<T> dynamic) {
        return f_4929265.get(new Identifier(dynamic.getString("element_type", ""))).apply(dynamic);
    }

    static {
        f_4929265.put(C_2328505.f_6561730, C_2328505::m_7573704);
        f_4929265.put(C_8745078.f_4940938, C_8745078::m_2546493);
        f_4929265.put(C_2999487.f_3563361, C_2999487::m_0116070);
        f_4929265.put(C_2181907.f_3788001, C_2181907::m_9096165);
    }
}

