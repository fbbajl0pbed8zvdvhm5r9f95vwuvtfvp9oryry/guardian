package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class MobSpawnerEntityIdFix extends C_78351241 {
    public MobSpawnerEntityIdFix(int i, boolean bl) {
        super(i, bl);
    }

    private NbtCompound m_75042083(NbtCompound nbtCompound) {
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
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_25473915().m_12844247(C_17592268.f_72103131);
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return this.m_17688254("MobSpawnerEntityIdentifiersFix", this.m_72622138().m_12844247(C_17592268.f_72103131), c_50967849, c_32811432 -> {
            NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
            nbtCompound.putString("id", "MobSpawner");
            C_16692459<NbtElement, ? extends Optional<? extends C_32811432<?>>> c_16692459 = c_50967849.m_85950793(this.m_75042083(nbtCompound));
            return !c_16692459.m_43755248().isPresent() ? c_32811432 : c_16692459.m_43755248().get();
        });
    }
}

