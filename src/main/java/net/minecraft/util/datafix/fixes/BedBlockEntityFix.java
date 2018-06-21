package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_49663353;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class BedBlockEntityFix extends C_78351241 {
    public BedBlockEntityFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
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
        int i = 416;
        return C_43273078.m_66561194(
            this.m_18511858(
                "InjectBedBlockEntityType",
                this.m_72622138().m_86566201(C_17592268.f_52617100),
                this.m_25473915().m_86566201(C_17592268.f_52617100),
                c_30519644 -> c_16692459 -> c_16692459
            ),
            this.m_72574737(
                "BedBlockEntityInjecter",
                this.m_25473915().m_12844247(C_17592268.f_90491188),
                c_32811432 -> {
                    C_32811432<?> c_328114322 = c_32811432.m_36473786(c_82644596);
                    C_22499196<?> c_22499196 = c_328114322.m_13619890(C_17592268.m_72489512());
                    int ix = c_22499196.m_62446335("xPos");
                    int j = c_22499196.m_62446335("zPos");
                    List<TE> list = Lists.newArrayList(c_328114322.m_44889027(c_826445962));
                    List<? extends C_22499196<?>> list2 = c_22499196.m_58132698("Sections")
                        .flatMap(C_22499196::m_65668453)
                        .orElse(Stream.empty())
                        .collect(Collectors.toList());

                    for (int k = 0; k < list2.size(); k++) {
                        C_22499196<?> c_224991962 = (C_22499196<?>)list2.get(k);
                        int l = c_224991962.m_58132698("Y").flatMap(C_22499196::m_12658505).orElse(0).intValue();
                        Stream<Integer> stream = c_224991962.m_58132698("Blocks")
                            .flatMap(C_22499196::m_65668453)
                            .orElse(Stream.empty())
                            .map(c_22499196x -> c_22499196x.m_12658505().orElse(0).intValue());
                        int m = 0;

                        for (int n : stream::iterator) {
                            if (416 == (n & 0xFF) << 4) {
                                int o = m & 15;
                                int p = m >> 8 & 15;
                                int q = m >> 4 & 15;
                                Map<C_22499196<?>, C_22499196<?>> map = Maps.newHashMap();
                                map.put(c_224991962.m_87124683("id"), c_224991962.m_87124683("minecraft:bed"));
                                map.put(c_224991962.m_87124683("x"), c_224991962.m_74323788(o + (ix << 4)));
                                map.put(c_224991962.m_87124683("y"), c_224991962.m_74323788(p + (l << 4)));
                                map.put(c_224991962.m_87124683("z"), c_224991962.m_74323788(q + (j << 4)));
                                map.put(c_224991962.m_87124683("color"), c_224991962.m_03445762((short)14));
                                list.add(
                                    c_509678492.m_80657699(c_224991962.m_13847146(map))
                                        .m_43755248()
                                        .orElseThrow(() -> new IllegalStateException("Could not parse newly created bed block entity."))
                                );
                                m++;
                            }
                        }
                    }

                    return !list.isEmpty() ? c_32811432.m_95699255(c_82644596, c_328114322.m_57521111(c_826445962, list)) : c_32811432;
                }
            )
        );
    }
}

