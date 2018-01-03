package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.datafix.DataFix;

public class C_0949143 extends DataFix {
    private static final Set<String> f_4244164 = Sets.newHashSet();

    public C_0949143(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        if (f_4244164.contains(string) && nbtCompound.contains("CustomName", 8)) {
            String string2 = nbtCompound.getString("CustomName");
            if (string2.isEmpty()) {
                nbtCompound.remove("CustomName");
            } else {
                nbtCompound.putString("CustomName", Text.Serializer.toJson(new LiteralText(string2)));
            }
        }

        return nbtCompound;
    }

    static {
        f_4244164.add("minecraft:shulker_box");
        f_4244164.add("minecraft:dispenser");
        f_4244164.add("minecraft:banner");
        f_4244164.add("minecraft:chest");
        f_4244164.add("minecraft:brewing_stand");
        f_4244164.add("minecraft:enchanting_table");
        f_4244164.add("minecraft:furnace");
        f_4244164.add("minecraft:hopper");
    }
}

