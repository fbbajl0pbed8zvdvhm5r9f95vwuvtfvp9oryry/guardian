package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_45786599;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class EquipmentToArmorAndHandFix extends C_78351241 {
    public EquipmentToArmorAndHandFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_62485462(this.m_72622138().m_87356508(C_17592268.f_31537164));
    }

    private <IS> C_43273078 m_62485462(C_50967849<IS> c_50967849) {
        C_50967849<C_16692459<C_24124181<List<IS>, C_45786599>, C_22499196<?>>> c_509678492 = C_17592268.m_81643940(
            C_17592268.m_37123352(C_17592268.m_09416411("Equipment", C_17592268.m_88160853(c_50967849))), C_17592268.m_30097819()
        );
        C_50967849<C_16692459<C_24124181<List<IS>, C_45786599>, C_16692459<C_24124181<List<IS>, C_45786599>, C_22499196<?>>>> c_509678493 = C_17592268.m_78598503(
            C_17592268.m_37123352(C_17592268.m_09416411("ArmorItems", C_17592268.m_88160853(c_50967849))),
            C_17592268.m_37123352(C_17592268.m_09416411("HandItems", C_17592268.m_88160853(c_50967849))),
            C_17592268.m_30097819()
        );
        C_82644596<C_16692459<C_24124181<List<IS>, C_45786599>, C_22499196<?>>> c_82644596 = C_17592268.m_80820022(c_509678492);
        C_82644596<List<IS>> c_826445962 = C_17592268.m_30143339("Equipment", C_17592268.m_88160853(c_50967849));
        return this.m_17688254(
            "EntityEquipmentToArmorAndHandFix",
            this.m_72622138().m_12844247(C_17592268.f_06849254),
            this.m_25473915().m_12844247(C_17592268.f_06849254),
            c_32811432 -> {
                C_24124181<List<IS>, C_45786599> c_24124181 = C_24124181.m_35805582(C_17592268.m_39209405());
                C_24124181<List<IS>, C_45786599> c_241241812 = C_24124181.m_35805582(C_17592268.m_39209405());
                Optional<List<IS>> optional = c_32811432.m_76937684(c_826445962);
                if (optional.isPresent()) {
                    List<IS> list = optional.get();
                    IS object = c_50967849.m_80657699(new C_22499196<>(c_32811432.m_50879930()))
                        .m_43755248()
                        .orElseThrow(() -> new IllegalStateException("Could not parse newly created empty itemstack."));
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

                C_22499196<?> c_22499196 = c_32811432.m_44889027(C_17592268.m_72489512());
                Optional<? extends Stream<? extends C_22499196<?>>> optional2 = c_22499196.m_58132698("DropChances").flatMap(C_22499196::m_65668453);
                if (optional2.isPresent()) {
                    Iterator<? extends C_22499196<?>> iterator = Stream.concat(
                            (Stream<? extends C_22499196<?>>)optional2.get(), Stream.generate(c_22499196::m_09841679)
                        )
                        .iterator();
                    float f = iterator.next().m_88698080(0).floatValue();
                    if (!c_22499196.m_58132698("HandDropChances").isPresent()) {
                        C_22499196<?> c_224991962 = c_22499196.m_09841679().m_59896967(c_22499196.m_10304392(f)).m_59896967(c_22499196.m_10304392(0.0F));
                        c_22499196 = c_22499196.m_19569765("HandDropChances", c_224991962);
                    }

                    if (!c_22499196.m_58132698("ArmorDropChances").isPresent()) {
                        C_22499196<?> c_224991963 = c_22499196.m_09841679()
                            .m_59896967(c_22499196.m_10304392(iterator.next().m_88698080(0).floatValue()))
                            .m_59896967(c_22499196.m_10304392(iterator.next().m_88698080(0).floatValue()))
                            .m_59896967(c_22499196.m_10304392(iterator.next().m_88698080(0).floatValue()))
                            .m_59896967(c_22499196.m_10304392(iterator.next().m_88698080(0).floatValue()));
                        c_22499196 = c_22499196.m_19569765("ArmorDropChances", c_224991963);
                    }

                    c_22499196 = c_22499196.m_02104771("DropChances");
                }

                return c_32811432.m_33421235(c_82644596, c_509678493, C_16692459.m_80240729(c_24124181, C_16692459.m_80240729(c_241241812, c_22499196)));
            }
        );
    }
}

