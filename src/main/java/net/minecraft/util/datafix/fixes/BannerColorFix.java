package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class BannerColorFix extends C_78351241 {
    public BannerColorFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_82644596<C_16692459<String, String>> c_82644596 = C_17592268.m_30143339(
            "id", C_17592268.m_65684056(C_17592268.f_88183208.m_39296074(), C_17592268.m_73240577())
        );
        C_82644596<?> c_826445962 = c_50967849.m_75424284("tag");
        C_82644596<?> c_826445963 = c_826445962.m_45374451().m_75424284("BlockEntityTag");
        return this.m_72574737(
            "ItemBannerColorFix",
            c_50967849,
            c_32811432 -> {
                Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_82644596);
                if (optional.isPresent() && Objects.equals(optional.get().m_43755248(), "minecraft:banner")) {
                    C_22499196<?> c_22499196 = c_32811432.m_13619890(C_17592268.m_72489512());
                    Optional<? extends C_32811432<?>> optional2 = c_32811432.m_17268687(c_826445962);
                    if (optional2.isPresent()) {
                        C_32811432<?> c_328114322 = (C_32811432<?>)optional2.get();
                        Optional<? extends C_32811432<?>> optional3 = c_328114322.m_17268687(c_826445963);
                        if (optional3.isPresent()) {
                            C_32811432<?> c_328114323 = (C_32811432<?>)optional3.get();
                            C_22499196<?> c_224991962 = c_328114322.m_13619890(C_17592268.m_72489512());
                            C_22499196<?> c_224991963 = c_328114323.m_44889027(C_17592268.m_72489512());
                            if (c_224991963.m_58132698("Base").flatMap(C_22499196::m_12658505).isPresent()) {
                                c_22499196 = c_22499196.m_19569765("Damage", c_22499196.m_03445762((short)(c_224991963.m_39280561("Base") & 15)));
                                Optional<? extends C_22499196<?>> optional4 = c_224991962.m_58132698("display");
                                if (optional4.isPresent()) {
                                    C_22499196<?> c_224991964 = (C_22499196<?>)optional4.get();
                                    if (Objects.equals(
                                        c_224991964,
                                        c_224991964.m_09841679()
                                            .m_63018850(c_224991964.m_87124683("Lore"), c_224991964.m_24652055(Stream.of(c_224991964.m_87124683("(+NBT"))))
                                    )) {
                                        return c_32811432.m_57521111(C_17592268.m_72489512(), c_22499196);
                                    }
                                }

                                c_224991963.m_02104771("Base");
                                return c_32811432.m_57521111(C_17592268.m_72489512(), c_22499196)
                                    .m_95699255(c_826445962, c_328114322.m_95699255(c_826445963, c_328114323.m_57521111(C_17592268.m_72489512(), c_224991963)));
                            }
                        }
                    }

                    return c_32811432.m_57521111(C_17592268.m_72489512(), c_22499196);
                } else {
                    return c_32811432;
                }
            }
        );
    }
}

