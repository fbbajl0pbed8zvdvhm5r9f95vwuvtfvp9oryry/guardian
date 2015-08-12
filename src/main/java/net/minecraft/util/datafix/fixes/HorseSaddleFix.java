package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class HorseSaddleFix implements DataFix {
    @Override
    public int getVersion() {
        return 110;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("EntityHorse".equals(nbtCompound.getString("id")) && !nbtCompound.contains("SaddleItem", 10) && nbtCompound.getBoolean("Saddle")) {
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putString("id", "minecraft:saddle");
            nbtCompound2.putByte("Count", (byte)1);
            nbtCompound2.putShort("Damage", (short)0);
            nbtCompound.put("SaddleItem", nbtCompound2);
            nbtCompound.remove("Saddle");
        }

        return nbtCompound;
    }
}

