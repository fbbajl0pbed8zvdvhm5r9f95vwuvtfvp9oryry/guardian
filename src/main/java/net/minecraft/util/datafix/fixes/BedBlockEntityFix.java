package net.minecraft.util.datafix.fixes;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_49663353;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BedBlockEntityFix extends C_78351241 {
    private static final Logger LOGGER = LogManager.getLogger();

    public BedBlockEntityFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_25473915().m_12844247(C_17592268.f_90491188);
        C_50967849<?> c_509678492 = c_50967849.m_14105428("Level");
        C_50967849<?> c_509678493 = c_509678492.m_14105428("TileEntities");
        if (!(c_509678493 instanceof C_49663353.C_24725443)) {
            throw new IllegalStateException("Tile entity type is not a list type.");
        }

        C_49663353.C_24725443<?> c_24725443 = (C_49663353.C_24725443<?>)c_509678493;
        return this.m_72534372(c_509678492, c_24725443);
    }

    private <TE> C_43273078 m_72534372(C_50967849<?> c_50967849, C_49663353.C_24725443<TE> c_24725443) {
        C_50967849<TE> c_509678492 = c_24725443.m_71077336();
        C_82644596<?> c_82644596 = C_17592268.m_30143339("Level", c_50967849);
        C_82644596<List<TE>> c_826445962 = C_17592268.m_30143339("TileEntities", c_24725443);
        C_82644596<NbtCompound> c_826445963 = C_17592268.m_30097819().m_83153719();
        int i = 416;
        return C_43273078.m_66561194(
            this.m_18511858(
                "InjectBedBlockEntityType",
                this.m_72622138().m_86566201(C_17592268.f_52617100),
                this.m_25473915().m_86566201(C_17592268.f_52617100),
                c_16692459 -> c_16692459
            ),
            this.m_72574737(
                "BedBlockEntityInjecter",
                this.m_25473915().m_12844247(C_17592268.f_90491188),
                c_32811432 -> {
                    NbtCompound nbtCompound = c_32811432.m_13619890(c_826445963);
                    int ix = nbtCompound.getInt("xPos");
                    int j = nbtCompound.getInt("zPos");
                    C_32811432<?> c_328114322 = c_32811432.m_36473786(c_82644596);
                    List<TE> list = new ArrayList<>(c_328114322.m_44889027(c_826445962));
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
                                    c_509678492.m_84768565(nbtCompound3)
                                        .m_43755248()
                                        .orElseThrow(() -> new IllegalStateException("Could not parse newly created bed block entity."))
                                );
                            }
                        }
                    }

                    return !list.isEmpty() ? c_32811432.m_95699255(c_82644596, c_328114322.m_57521111(c_826445962, list)) : c_32811432;
                }
            )
        );
    }
}

