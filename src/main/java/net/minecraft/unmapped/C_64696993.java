package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.datafix.DataFix;

public class C_64696993 extends DataFix {
    public C_64696993(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.contains("tag", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
            if (nbtCompound2.contains("display", 10)) {
                NbtCompound nbtCompound3 = nbtCompound2.getCompound("display");
                if (nbtCompound3.contains("Name", 8)) {
                    nbtCompound3.putString("Name", Text.Serializer.toJson(new LiteralText(nbtCompound3.getString("Name"))));
                } else if (nbtCompound3.contains("LocName", 8)) {
                    nbtCompound3.putString("Name", Text.Serializer.toJson(new TranslatableText(nbtCompound3.getString("LocName"))));
                    nbtCompound3.remove("LocName");
                }
            }
        }

        return nbtCompound;
    }
}

