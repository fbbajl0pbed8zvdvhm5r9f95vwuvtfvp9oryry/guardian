package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.DataFix;

public class BannerColorFix implements DataFix {
    @Override
    public int getVersion() {
        return 804;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:banner".equals(nbtCompound.getString("id")) && nbtCompound.contains("tag", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
            if (nbtCompound2.contains("BlockEntityTag", 10)) {
                NbtCompound nbtCompound3 = nbtCompound2.getCompound("BlockEntityTag");
                if (nbtCompound3.contains("Base", 99)) {
                    nbtCompound.putShort("Damage", (short)(nbtCompound3.getShort("Base") & 15));
                    if (nbtCompound2.contains("display", 10)) {
                        NbtCompound nbtCompound4 = nbtCompound2.getCompound("display");
                        if (nbtCompound4.contains("Lore", 9)) {
                            NbtList nbtList = nbtCompound4.getList("Lore", 8);
                            if (nbtList.size() == 1 && "(+NBT)".equals(nbtList.getString(0))) {
                                return nbtCompound;
                            }
                        }
                    }

                    nbtCompound3.remove("Base");
                    if (nbtCompound3.isEmpty()) {
                        nbtCompound2.remove("BlockEntityTag");
                    }

                    if (nbtCompound2.isEmpty()) {
                        nbtCompound.remove("tag");
                    }
                }
            }
        }

        return nbtCompound;
    }
}

