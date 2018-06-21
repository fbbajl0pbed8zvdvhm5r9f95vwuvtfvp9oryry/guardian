package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;

public class C_87690197 extends C_44893374 {
    private static final Map<String, String> f_92287815 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("donkeykong", "donkey_kong");
        hashMap.put("burningskull", "burning_skull");
        hashMap.put("skullandroses", "skull_and_roses");
    });

    public C_87690197(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityPaintingMotiveFix", C_17592268.f_06849254, "minecraft:painting");
    }

    public C_22499196<?> m_52354982(C_22499196<?> c_22499196) {
        Optional<String> optional = c_22499196.m_58132698("Motive").flatMap(C_22499196::m_14072185);
        if (optional.isPresent()) {
            String string = optional.get().toLowerCase(Locale.ROOT);
            return c_22499196.m_19569765("Motive", c_22499196.m_87124683(new Identifier(f_92287815.getOrDefault(string, string)).toString()));
        } else {
            return c_22499196;
        }
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_52354982);
    }
}

