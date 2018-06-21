package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_7470289;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.unmapped.C_9475358;

public class BedBlockEntityFix extends C_2182729 {
    public BedBlockEntityFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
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
        int i = 416;
        return C_6383824.m_1918997(
            this.m_8592687(
                "InjectBedBlockEntityType",
                this.m_6724949().m_9798566(C_3580359.f_2715054),
                this.m_5723448().m_9798566(C_3580359.f_2715054),
                c_8785082 -> c_3327223 -> c_3327223
            ),
            this.m_2540837(
                "BedBlockEntityInjecter",
                this.m_5723448().m_2073957(C_3580359.f_6861002),
                c_2062529 -> {
                    C_2062529<?> c_20625292 = c_2062529.m_9870675(c_4742812);
                    C_8215692<?> c_8215692 = c_20625292.m_9099615(C_3580359.m_4619061());
                    int ix = c_8215692.m_5130177("xPos");
                    int j = c_8215692.m_5130177("zPos");
                    List<TE> list = Lists.newArrayList(c_20625292.m_9891260(c_47428122));
                    List<? extends C_8215692<?>> list2 = c_8215692.m_4434135("Sections")
                        .flatMap(C_8215692::m_3199031)
                        .orElse(Stream.empty())
                        .collect(Collectors.toList());

                    for (int k = 0; k < list2.size(); k++) {
                        C_8215692<?> c_82156922 = (C_8215692<?>)list2.get(k);
                        int l = c_82156922.m_4434135("Y").flatMap(C_8215692::m_3169012).orElse(0).intValue();
                        Stream<Integer> stream = c_82156922.m_4434135("Blocks")
                            .flatMap(C_8215692::m_3199031)
                            .orElse(Stream.empty())
                            .map(c_8215692x -> c_8215692x.m_3169012().orElse(0).intValue());
                        int m = 0;

                        for (int n : stream::iterator) {
                            if (416 == (n & 0xFF) << 4) {
                                int o = m & 15;
                                int p = m >> 8 & 15;
                                int q = m >> 4 & 15;
                                Map<C_8215692<?>, C_8215692<?>> map = Maps.newHashMap();
                                map.put(c_82156922.m_7591689("id"), c_82156922.m_7591689("minecraft:bed"));
                                map.put(c_82156922.m_7591689("x"), c_82156922.m_2000097(o + (ix << 4)));
                                map.put(c_82156922.m_7591689("y"), c_82156922.m_2000097(p + (l << 4)));
                                map.put(c_82156922.m_7591689("z"), c_82156922.m_2000097(q + (j << 4)));
                                map.put(c_82156922.m_7591689("color"), c_82156922.m_5370300((short)14));
                                list.add(
                                    c_94753582.m_5711097(c_82156922.m_3926393(map))
                                        .m_2074969()
                                        .orElseThrow(() -> new IllegalStateException("Could not parse newly created bed block entity."))
                                );
                                m++;
                            }
                        }
                    }

                    return !list.isEmpty() ? c_2062529.m_2792316(c_4742812, c_20625292.m_1112527(c_47428122, list)) : c_2062529;
                }
            )
        );
    }
}

