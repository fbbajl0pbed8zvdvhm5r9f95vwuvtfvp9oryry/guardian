package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;

public class C_1234609 extends C_6128795 {
    private static final Map<String, String> f_2580903 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("donkeykong", "donkey_kong");
        hashMap.put("burningskull", "burning_skull");
        hashMap.put("skullandroses", "skull_and_roses");
    });

    public C_1234609(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityPaintingMotiveFix", C_3580359.f_1648932, "minecraft:painting");
    }

    public C_8215692<?> m_9764192(C_8215692<?> c_8215692) {
        Optional<String> optional = c_8215692.m_4434135("Motive").flatMap(C_8215692::m_4405949);
        if (optional.isPresent()) {
            String string = optional.get().toLowerCase(Locale.ROOT);
            return c_8215692.m_8354728("Motive", c_8215692.m_7591689(new Identifier(f_2580903.getOrDefault(string, string)).toString()));
        } else {
            return c_8215692;
        }
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_9764192);
    }
}

