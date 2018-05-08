package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;

public class EquipmentToArmorAndHandFix extends C_2182729 {
    public EquipmentToArmorAndHandFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_0618773(this.m_6724949().m_5643107(C_3580359.f_3739301));
    }

    private <IS> C_6383824 m_0618773(C_9475358<IS> c_9475358) {
        IS object = c_9475358.m_8207017(new NbtCompound())
            .m_2074969()
            .orElseThrow(() -> new IllegalStateException("Could not parse newly created empty itemstack."));
        C_9475358<C_3327223<C_6158535<List<IS>, NbtEnd>, NbtCompound>> c_94753582 = C_3580359.m_3054816(
            C_3580359.m_4619582(C_3580359.m_6752539("Equipment", C_3580359.m_5294473(c_9475358)), C_3580359.m_3762144()), C_3580359.m_3300846()
        );
        C_9475358<C_3327223<C_6158535<List<IS>, NbtEnd>, C_3327223<C_6158535<List<IS>, NbtEnd>, NbtCompound>>> c_94753583 = C_3580359.m_3054816(
            C_3580359.m_4619582(C_3580359.m_6752539("ArmorItems", C_3580359.m_5294473(c_9475358)), C_3580359.m_3762144()),
            C_3580359.m_3054816(
                C_3580359.m_4619582(C_3580359.m_6752539("HandItems", C_3580359.m_5294473(c_9475358)), C_3580359.m_3762144()), C_3580359.m_3300846()
            )
        );
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        C_4742812<C_3327223<C_6158535<List<IS>, NbtEnd>, NbtCompound>> c_47428122 = C_3580359.m_5371591(c_94753582);
        C_4742812<List<IS>> c_47428123 = C_3580359.m_8534045("Equipment", C_3580359.m_5294473(c_9475358));
        return this.m_0921830(
            "EntityEquipmentToArmorAndHandFix",
            this.m_6724949().m_2073957(C_3580359.f_1648932),
            this.m_5723448().m_2073957(C_3580359.f_1648932),
            c_2062529 -> {
                C_6158535<List<IS>, NbtEnd> c_6158535 = C_6158535.m_8444405(new NbtEnd());
                C_6158535<List<IS>, NbtEnd> c_61585352 = C_6158535.m_8444405(new NbtEnd());
                Optional<List<IS>> optional = c_2062529.m_3064709(c_47428123);
                if (optional.isPresent()) {
                    List<IS> list = optional.get();
                    if (!list.isEmpty()) {
                        c_6158535 = C_6158535.m_2008699(Lists.newArrayList(list.get(0), object));
                    }

                    if (list.size() > 1) {
                        List<IS> list2 = Lists.newArrayList(object, object, object, object);

                        for (int i = 1; i < Math.min(list.size(), 5); i++) {
                            list2.set(i - 1, list.get(i));
                        }

                        c_61585352 = C_6158535.m_2008699(list2);
                    }
                }

                NbtCompound nbtCompound = c_2062529.m_9891260(c_4742812);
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

                return c_2062529.m_2178435(c_47428122, c_94753583, C_3327223.m_4516495(c_6158535, C_3327223.m_4516495(c_61585352, nbtCompound)));
            }
        );
    }
}

