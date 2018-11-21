package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.datafixers.Dynamic;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resource.Identifier;

public class C_23048496 {
    private static final Map<Identifier, Function<Dynamic<?>, ? extends C_63984096>> f_62108747 = Maps.newHashMap();

    public static <T> C_63984096 m_44142161(Dynamic<T> dynamic) {
        return f_62108747.get(new Identifier(dynamic.getString("element_type", ""))).apply(dynamic);
    }

    static {
        f_62108747.put(C_12705784.f_96824520, C_12705784::m_62908842);
        f_62108747.put(C_66833121.f_37901018, C_66833121::m_45389240);
        f_62108747.put(C_27734795.f_58587853, C_27734795::m_29245937);
        f_62108747.put(C_81259507.f_35352737, C_81259507::m_95628360);
    }
}

