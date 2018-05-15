package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class C_8448670 extends C_2182729 {
    public C_8448670(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_6861002);
        C_4742812<?> c_4742812 = c_9475358.m_7558365("Level");
        return this.m_2540837(
            "HeightmapRenamingFix",
            c_9475358,
            c_2062529 -> c_2062529.m_4467880(c_4742812, c_2062529x -> c_2062529x.m_9613191(C_3580359.m_4619061(), this::m_4335130))
        );
    }

    private NbtCompound m_4335130(NbtCompound nbtCompound) {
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

