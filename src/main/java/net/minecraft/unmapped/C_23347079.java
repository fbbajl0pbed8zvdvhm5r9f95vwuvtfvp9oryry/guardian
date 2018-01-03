package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.datafix.DataFix;

public class C_23347079 extends DataFix {
    private static final Set<String> f_78335166 = Sets.newHashSet();

    public C_23347079(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        if (f_78335166.contains(string) && nbtCompound.contains("CustomName", 8)) {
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
        f_78335166.add("minecraft:shulker_box");
        f_78335166.add("minecraft:dispenser");
        f_78335166.add("minecraft:banner");
        f_78335166.add("minecraft:chest");
        f_78335166.add("minecraft:brewing_stand");
        f_78335166.add("minecraft:enchanting_table");
        f_78335166.add("minecraft:furnace");
        f_78335166.add("minecraft:hopper");
    }
}

