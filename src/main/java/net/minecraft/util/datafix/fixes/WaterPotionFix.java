package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class WaterPotionFix implements DataFix {
    @Override
    public int getVersion() {
        return 806;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        if ("minecraft:potion".equals(string)
            || "minecraft:splash_potion".equals(string)
            || "minecraft:lingering_potion".equals(string)
            || "minecraft:tipped_arrow".equals(string)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
            if (!nbtCompound2.contains("Potion", 8)) {
                nbtCompound2.putString("Potion", "minecraft:water");
            }

            if (!nbtCompound.contains("tag", 10)) {
                nbtCompound.put("tag", nbtCompound2);
            }
        }

        return nbtCompound;
    }
}

