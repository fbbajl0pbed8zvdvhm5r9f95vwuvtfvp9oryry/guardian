package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.datafix.DataFix;

public class C_62969989 extends DataFix {
    public C_62969989(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.contains("CustomName", 8)) {
            String string = nbtCompound.getString("CustomName");
            if (string.isEmpty()) {
                nbtCompound.remove("CustomName");
            } else {
                nbtCompound.putString("CustomName", Text.Serializer.toJson(new LiteralText(string)));
            }
        }

        return nbtCompound;
    }
}

