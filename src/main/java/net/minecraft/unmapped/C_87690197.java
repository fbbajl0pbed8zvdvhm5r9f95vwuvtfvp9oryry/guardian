package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.DataFix;

public class C_87690197 extends DataFix {
    private static final Map<String, String> f_92287815 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("donkeykong", "donkey_kong");
        hashMap.put("burningskull", "burning_skull");
        hashMap.put("skullandroses", "skull_and_roses");
    });

    public C_87690197(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.getString("id").equals("minecraft:painting") && nbtCompound.contains("Motive", 8)) {
            String string = nbtCompound.getString("Motive").toLowerCase(Locale.ROOT);
            nbtCompound.putString("Motive", new Identifier(f_92287815.getOrDefault(string, string)).toString());
        }

        return nbtCompound;
    }
}

