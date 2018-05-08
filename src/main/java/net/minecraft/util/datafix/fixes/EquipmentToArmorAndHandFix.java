package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class EquipmentToArmorAndHandFix extends C_78351241 {
    public EquipmentToArmorAndHandFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_62485462(this.m_72622138().m_87356508(C_17592268.f_31537164));
    }

    private <IS> C_43273078 m_62485462(C_50967849<IS> c_50967849) {
        IS object = c_50967849.m_84768565(new NbtCompound())
            .m_43755248()
            .orElseThrow(() -> new IllegalStateException("Could not parse newly created empty itemstack."));
        C_50967849<C_16692459<C_24124181<List<IS>, NbtEnd>, NbtCompound>> c_509678492 = C_17592268.m_81643940(
            C_17592268.m_06571352(C_17592268.m_09416411("Equipment", C_17592268.m_88160853(c_50967849)), C_17592268.m_08603580()), C_17592268.m_30097819()
        );
        C_50967849<C_16692459<C_24124181<List<IS>, NbtEnd>, C_16692459<C_24124181<List<IS>, NbtEnd>, NbtCompound>>> c_509678493 = C_17592268.m_81643940(
            C_17592268.m_06571352(C_17592268.m_09416411("ArmorItems", C_17592268.m_88160853(c_50967849)), C_17592268.m_08603580()),
            C_17592268.m_81643940(
                C_17592268.m_06571352(C_17592268.m_09416411("HandItems", C_17592268.m_88160853(c_50967849)), C_17592268.m_08603580()), C_17592268.m_30097819()
            )
        );
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_82644596<C_16692459<C_24124181<List<IS>, NbtEnd>, NbtCompound>> c_826445962 = C_17592268.m_80820022(c_509678492);
        C_82644596<List<IS>> c_826445963 = C_17592268.m_30143339("Equipment", C_17592268.m_88160853(c_50967849));
        return this.m_17688254(
            "EntityEquipmentToArmorAndHandFix",
            this.m_72622138().m_12844247(C_17592268.f_06849254),
            this.m_25473915().m_12844247(C_17592268.f_06849254),
            c_32811432 -> {
                C_24124181<List<IS>, NbtEnd> c_24124181 = C_24124181.m_35805582(new NbtEnd());
                C_24124181<List<IS>, NbtEnd> c_241241812 = C_24124181.m_35805582(new NbtEnd());
                Optional<List<IS>> optional = c_32811432.m_76937684(c_826445963);
                if (optional.isPresent()) {
                    List<IS> list = optional.get();
                    if (!list.isEmpty()) {
                        c_24124181 = C_24124181.m_30981803(Lists.newArrayList(list.get(0), object));
                    }

                    if (list.size() > 1) {
                        List<IS> list2 = Lists.newArrayList(object, object, object, object);

                        for (int i = 1; i < Math.min(list.size(), 5); i++) {
                            list2.set(i - 1, list.get(i));
                        }

                        c_241241812 = C_24124181.m_30981803(list2);
                    }
                }

                NbtCompound nbtCompound = c_32811432.m_44889027(c_82644596);
                if (nbtCompound.contains("DropChances", 9)) {
                    NbtList nbtList = nbtCompound.getList("DropChances", 5);
                    if (!nbtCompound.contains("HandDropChances", 10)) {
                        NbtList nbtList2 = new NbtList();
                        nbtList2.add(new NbtFloat(nbtList.getFloat(0)));
                        nbtList2.add(new NbtFloat(0.0F));
                        nbtCompound.put("HandDropChances", nbtList2);
                    }

                    if (!nbtCompound.contains("ArmorDropChances", 10)) {
                        NbtList nbtList3 = new NbtList();
                        nbtList3.add(new NbtFloat(nbtList.getFloat(1)));
                        nbtList3.add(new NbtFloat(nbtList.getFloat(2)));
                        nbtList3.add(new NbtFloat(nbtList.getFloat(3)));
                        nbtList3.add(new NbtFloat(nbtList.getFloat(4)));
                        nbtCompound.put("ArmorDropChances", nbtList3);
                    }

                    nbtCompound.remove("DropChances");
                }

                return c_32811432.m_33421235(c_826445962, c_509678493, C_16692459.m_80240729(c_24124181, C_16692459.m_80240729(c_241241812, nbtCompound)));
            }
        );
    }
}

