package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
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

    public NbtCompound m_9764192(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Motive", 8)) {
            String string = nbtCompound.getString("Motive").toLowerCase(Locale.ROOT);
            nbtCompound.putString("Motive", new Identifier(f_2580903.getOrDefault(string, string)).toString());
        }

        return nbtCompound;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_9764192);
    }
}

