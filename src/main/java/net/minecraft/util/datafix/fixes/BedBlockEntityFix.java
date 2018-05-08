package net.minecraft.util.datafix.fixes;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_7470289;
import net.minecraft.unmapped.C_9475358;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BedBlockEntityFix extends C_2182729 {
    private static final Logger LOGGER = LogManager.getLogger();

    public BedBlockEntityFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_5723448().m_2073957(C_3580359.f_6861002);
        C_9475358<?> c_94753582 = c_9475358.m_7960740("Level");
        C_9475358<?> c_94753583 = c_94753582.m_7960740("TileEntities");
        if (!(c_94753583 instanceof C_7470289.C_1583387)) {
            throw new IllegalStateException("Tile entity type is not a list type.");
        }

        C_7470289.C_1583387<?> c_1583387 = (C_7470289.C_1583387<?>)c_94753583;
        return this.m_4963957(c_94753582, c_1583387);
    }

    private <TE> C_6383824 m_4963957(C_9475358<?> c_9475358, C_7470289.C_1583387<TE> c_1583387) {
        C_9475358<TE> c_94753582 = c_1583387.m_4298319();
        C_4742812<?> c_4742812 = C_3580359.m_8534045("Level", c_9475358);
        C_4742812<List<TE>> c_47428122 = C_3580359.m_8534045("TileEntities", c_1583387);
        C_4742812<NbtCompound> c_47428123 = C_3580359.m_3300846().m_5629522();
        int i = 416;
        return C_6383824.m_1918997(
            this.m_8592687(
                "InjectBedBlockEntityType",
                this.m_6724949().m_9798566(C_3580359.f_2715054),
                this.m_5723448().m_9798566(C_3580359.f_2715054),
                c_3327223 -> c_3327223
            ),
            this.m_2540837(
                "BedBlockEntityInjecter",
                this.m_5723448().m_2073957(C_3580359.f_6861002),
                c_2062529 -> {
                    NbtCompound nbtCompound = c_2062529.m_9099615(c_47428123);
                    int ix = nbtCompound.getInt("xPos");
                    int j = nbtCompound.getInt("zPos");
                    C_2062529<?> c_20625292 = c_2062529.m_9870675(c_4742812);
                    List<TE> list = new ArrayList<>(c_20625292.m_9891260(c_47428122));
                    NbtList nbtList = nbtCompound.getList("Sections", 10);

                    for (int k = 0; k < nbtList.size(); k++) {
                        NbtCompound nbtCompound2 = nbtList.getCompound(k);
                        int l = nbtCompound2.getByte("Y");
                        byte[] bs = nbtCompound2.getByteArray("Blocks");

                        for (int m = 0; m < bs.length; m++) {
                            if (416 == (bs[m] & 255) << 4) {
                                int n = m & 15;
                                int o = m >> 8 & 15;
                                int p = m >> 4 & 15;
                                NbtCompound nbtCompound3 = new NbtCompound();
                                nbtCompound3.putString("id", "minecraft:bed");
                                nbtCompound3.putInt("x", n + (ix << 4));
                                nbtCompound3.putInt("y", o + (l << 4));
                                nbtCompound3.putInt("z", p + (j << 4));
                                list.add(
                                    c_94753582.m_8207017(nbtCompound3)
                                        .m_2074969()
                                        .orElseThrow(() -> new IllegalStateException("Could not parse newly created bed block entity."))
                                );
                            }
                        }
                    }

                    return !list.isEmpty() ? c_2062529.m_2792316(c_4742812, c_20625292.m_1112527(c_47428122, list)) : c_2062529;
                }
            )
        );
    }
}

