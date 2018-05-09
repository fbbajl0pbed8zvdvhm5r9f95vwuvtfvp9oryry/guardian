package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class C_76710664 extends C_78351241 {
    public C_76710664(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    protected C_43273078 m_01806794() {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_90491188);
        C_50967849<?> c_509678492 = c_50967849.m_14105428("Level");
        C_82644596<?> c_826445962 = C_17592268.m_30143339("Level", c_509678492);
        return this.m_72574737(
            "HeightmapRenamingFix",
            c_50967849,
            c_32811432 -> c_32811432.m_80759990(c_826445962, c_509678492, c_32811432x -> c_32811432x.m_21880976(c_82644596, this::m_22498019, false), false)
        );
    }

    private NbtCompound m_22498019(NbtCompound nbtCompound) {
        if (!nbtCompound.contains("Heightmaps", 10)) {
            return nbtCompound;
        }

        NbtCompound nbtCompound2 = nbtCompound.getCompound("Heightmaps");
        if (nbtCompound2.contains("LIQUID", 12)) {
            NbtList nbtList = nbtCompound2.getList("LIQUID", 12);
            nbtCompound2.remove("LIQUID");
            nbtCompound2.put("WORLD_SURFACE_WG", nbtList);
        }

        if (nbtCompound2.contains("SOLID", 12)) {
            NbtList nbtList2 = nbtCompound2.getList("SOLID", 12);
            nbtCompound2.remove("SOLID");
            nbtCompound2.put("OCEAN_FLOOR_WG", nbtList2);
            nbtCompound2.put("OCEAN_FLOOR", nbtList2);
        }

        if (nbtCompound2.contains("LIGHT", 12)) {
            NbtList nbtList3 = nbtCompound2.getList("LIGHT", 12);
            nbtCompound2.remove("LIGHT");
            nbtCompound2.put("LIGHT_BLOCKING", nbtList3);
        }

        if (nbtCompound2.contains("RAIN", 12)) {
            NbtList nbtList4 = nbtCompound2.getList("RAIN", 12);
            nbtCompound2.remove("RAIN");
            nbtCompound2.put("MOTION_BLOCKING", nbtList4);
            nbtCompound2.put("MOTION_BLOCKING_NO_LEAVES", nbtList4);
        }

        nbtCompound.put("Heightmaps", nbtCompound2);
        return nbtCompound;
    }
}

