package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;

public class BannerColorFix extends C_2182729 {
    public BannerColorFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        C_4742812<?> c_47428122 = c_9475358.m_7558365("tag");
        C_4742812<?> c_47428123 = c_47428122.m_3528141().m_7558365("BlockEntityTag");
        return this.m_2540837(
            "ItemBannerColorFix",
            c_9475358,
            c_2062529 -> {
                Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_4742812);
                if (optional.isPresent() && Objects.equals(optional.get().m_2074969(), "minecraft:banner")) {
                    NbtCompound nbtCompound = c_2062529.m_9099615(C_3580359.m_4619061());
                    Optional<? extends C_2062529<?>> optional2 = c_2062529.m_9067389(c_47428122);
                    if (optional2.isPresent()) {
                        C_2062529<?> c_20625292 = (C_2062529<?>)optional2.get();
                        Optional<? extends C_2062529<?>> optional3 = c_20625292.m_9067389(c_47428123);
                        if (optional3.isPresent()) {
                            C_2062529<?> c_20625293 = (C_2062529<?>)optional3.get();
                            NbtCompound nbtCompound2 = c_20625292.m_9099615(C_3580359.m_4619061());
                            NbtCompound nbtCompound3 = c_20625293.m_9891260(C_3580359.m_4619061());
                            if (nbtCompound3.contains("Base", 99)) {
                                nbtCompound.putShort("Damage", (short)(nbtCompound3.getShort("Base") & 15));
                                if (nbtCompound2.contains("display", 10)) {
                                    NbtCompound nbtCompound4 = nbtCompound2.getCompound("display");
                                    if (nbtCompound4.contains("Lore", 9)) {
                                        NbtList nbtList = nbtCompound4.getList("Lore", 8);
                                        if (nbtList.size() == 1 && "(+NBT)".equals(nbtList.getString(0))) {
                                            return c_2062529.m_1112527(C_3580359.m_4619061(), nbtCompound);
                                        }
                                    }
                                }

                                nbtCompound3.remove("Base");
                                return c_2062529.m_1112527(C_3580359.m_4619061(), nbtCompound)
                                    .m_2792316(c_47428122, c_20625292.m_2792316(c_47428123, c_20625293.m_1112527(C_3580359.m_4619061(), nbtCompound3)));
                            }
                        }
                    }
                }

                return c_2062529;
            }
        );
    }
}

