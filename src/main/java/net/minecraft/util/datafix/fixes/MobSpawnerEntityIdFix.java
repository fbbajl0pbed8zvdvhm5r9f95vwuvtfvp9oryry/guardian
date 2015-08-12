package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.DataFix;

public class MobSpawnerEntityIdFix implements DataFix {
    @Override
    public int getVersion() {
        return 107;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (!"MobSpawner".equals(nbtCompound.getString("id"))) {
            return nbtCompound;
        }

        if (nbtCompound.contains("EntityId", 8)) {
            String string = nbtCompound.getString("EntityId");
            NbtCompound nbtCompound2 = nbtCompound.getCompound("SpawnData");
            nbtCompound2.putString("id", string.isEmpty() ? "Pig" : string);
            nbtCompound.put("SpawnData", nbtCompound2);
            nbtCompound.remove("EntityId");
        }

        if (nbtCompound.contains("SpawnPotentials", 9)) {
            NbtList nbtList = nbtCompound.getList("SpawnPotentials", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound3 = nbtList.getCompound(i);
                if (nbtCompound3.contains("Type", 8)) {
                    NbtCompound nbtCompound4 = nbtCompound3.getCompound("Properties");
                    nbtCompound4.putString("id", nbtCompound3.getString("Type"));
                    nbtCompound3.put("Entity", nbtCompound4);
                    nbtCompound3.remove("Type");
                    nbtCompound3.remove("Properties");
                }
            }
        }

        return nbtCompound;
    }
}

