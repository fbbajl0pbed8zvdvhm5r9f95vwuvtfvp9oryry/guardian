package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.DataFix;

public class EquipmentToArmorAndHandFix implements DataFix {
    @Override
    public int getVersion() {
        return 100;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        NbtList nbtList = nbtCompound.getList("Equipment", 10);
        if (!nbtList.isEmpty() && !nbtCompound.contains("HandItems", 10)) {
            NbtList nbtList2 = new NbtList();
            nbtList2.addElement(nbtList.getElement(0));
            nbtList2.addElement(new NbtCompound());
            nbtCompound.put("HandItems", nbtList2);
        }

        if (nbtList.size() > 1 && !nbtCompound.contains("ArmorItem", 10)) {
            NbtList nbtList3 = new NbtList();
            nbtList3.addElement(nbtList.getCompound(1));
            nbtList3.addElement(nbtList.getCompound(2));
            nbtList3.addElement(nbtList.getCompound(3));
            nbtList3.addElement(nbtList.getCompound(4));
            nbtCompound.put("ArmorItems", nbtList3);
        }

        nbtCompound.remove("Equipment");
        if (nbtCompound.contains("DropChances", 9)) {
            NbtList nbtList4 = nbtCompound.getList("DropChances", 5);
            if (!nbtCompound.contains("HandDropChances", 10)) {
                NbtList nbtList5 = new NbtList();
                nbtList5.addElement(new NbtFloat(nbtList4.getFloat(0)));
                nbtList5.addElement(new NbtFloat(0.0F));
                nbtCompound.put("HandDropChances", nbtList5);
            }

            if (!nbtCompound.contains("ArmorDropChances", 10)) {
                NbtList nbtList6 = new NbtList();
                nbtList6.addElement(new NbtFloat(nbtList4.getFloat(1)));
                nbtList6.addElement(new NbtFloat(nbtList4.getFloat(2)));
                nbtList6.addElement(new NbtFloat(nbtList4.getFloat(3)));
                nbtList6.addElement(new NbtFloat(nbtList4.getFloat(4)));
                nbtCompound.put("ArmorDropChances", nbtList6);
            }

            nbtCompound.remove("DropChances");
        }

        return nbtCompound;
    }
}

