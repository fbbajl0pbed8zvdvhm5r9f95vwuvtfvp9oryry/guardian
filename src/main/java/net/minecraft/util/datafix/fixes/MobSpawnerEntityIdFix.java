package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;

public class MobSpawnerEntityIdFix extends C_2182729 {
    public MobSpawnerEntityIdFix(int i, boolean bl) {
        super(i, bl);
    }

    private NbtCompound m_7571232(NbtCompound nbtCompound) {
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

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_5723448().m_2073957(C_3580359.f_4822976);
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_0921830("MobSpawnerEntityIdentifiersFix", this.m_6724949().m_2073957(C_3580359.f_4822976), c_9475358, c_2062529 -> {
            NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
            nbtCompound.putString("id", "MobSpawner");
            C_3327223<NbtElement, ? extends Optional<? extends C_2062529<?>>> c_3327223 = c_9475358.m_9921340(this.m_7571232(nbtCompound));
            return !c_3327223.m_2074969().isPresent() ? c_2062529 : c_3327223.m_2074969().get();
        });
    }
}

