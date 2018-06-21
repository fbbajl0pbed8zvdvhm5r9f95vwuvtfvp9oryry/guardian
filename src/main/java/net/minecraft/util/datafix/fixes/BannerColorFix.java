package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;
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
                    C_8215692<?> c_8215692 = c_2062529.m_9099615(C_3580359.m_4619061());
                    Optional<? extends C_2062529<?>> optional2 = c_2062529.m_9067389(c_47428122);
                    if (optional2.isPresent()) {
                        C_2062529<?> c_20625292 = (C_2062529<?>)optional2.get();
                        Optional<? extends C_2062529<?>> optional3 = c_20625292.m_9067389(c_47428123);
                        if (optional3.isPresent()) {
                            C_2062529<?> c_20625293 = (C_2062529<?>)optional3.get();
                            C_8215692<?> c_82156922 = c_20625292.m_9099615(C_3580359.m_4619061());
                            C_8215692<?> c_82156923 = c_20625293.m_9891260(C_3580359.m_4619061());
                            if (c_82156923.m_4434135("Base").flatMap(C_8215692::m_3169012).isPresent()) {
                                c_8215692 = c_8215692.m_8354728("Damage", c_8215692.m_5370300((short)(c_82156923.m_3866912("Base") & 15)));
                                Optional<? extends C_8215692<?>> optional4 = c_82156922.m_4434135("display");
                                if (optional4.isPresent()) {
                                    C_8215692<?> c_82156924 = (C_8215692<?>)optional4.get();
                                    if (Objects.equals(
                                        c_82156924,
                                        c_82156924.m_2619603()
                                            .m_5158786(c_82156924.m_7591689("Lore"), c_82156924.m_9862181(Stream.of(c_82156924.m_7591689("(+NBT"))))
                                    )) {
                                        return c_2062529.m_1112527(C_3580359.m_4619061(), c_8215692);
                                    }
                                }

                                c_82156923.m_4282120("Base");
                                return c_2062529.m_1112527(C_3580359.m_4619061(), c_8215692)
                                    .m_2792316(c_47428122, c_20625292.m_2792316(c_47428123, c_20625293.m_1112527(C_3580359.m_4619061(), c_82156923)));
                            }
                        }
                    }

                    return c_2062529.m_1112527(C_3580359.m_4619061(), c_8215692);
                } else {
                    return c_2062529;
                }
            }
        );
    }
}

