package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;

public class C_87690197 extends C_44893374 {
    private static final Map<String, String> f_92287815 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("donkeykong", "donkey_kong");
        hashMap.put("burningskull", "burning_skull");
        hashMap.put("skullandroses", "skull_and_roses");
    });

    public C_87690197(int i, boolean bl) {
        super(i, bl, "EntityPaintingMotiveFix", C_17592268.f_06849254, "minecraft:painting");
    }

    public NbtCompound m_52354982(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Motive", 8)) {
            String string = nbtCompound.getString("Motive").toLowerCase(Locale.ROOT);
            nbtCompound.putString("Motive", new Identifier(f_92287815.getOrDefault(string, string)).toString());
        }

        return nbtCompound;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
        return c_32811432.m_57521111(c_82644596, this.m_52354982(nbtCompound));
    }
}

