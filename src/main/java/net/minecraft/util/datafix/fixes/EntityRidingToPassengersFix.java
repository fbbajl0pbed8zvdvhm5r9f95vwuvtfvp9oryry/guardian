package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.DataFix;

public class EntityRidingToPassengersFix implements DataFix {
    @Override
    public int getVersion() {
        return 135;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        while (nbtCompound.contains("Riding", 10)) {
            NbtCompound nbtCompound2 = this.removeRidingNbt(nbtCompound);
            this.addPassengersNbt(nbtCompound, nbtCompound2);
            nbtCompound = nbtCompound2;
        }

        return nbtCompound;
    }

    protected void addPassengersNbt(NbtCompound nbtCompound, NbtCompound nbtCompound2) {
        NbtList nbtList = new NbtList();
        nbtList.addElement(nbtCompound);
        nbtCompound2.put("Passengers", nbtList);
    }

    protected NbtCompound removeRidingNbt(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Riding");
        nbtCompound.remove("Riding");
        return nbtCompound2;
    }
}

