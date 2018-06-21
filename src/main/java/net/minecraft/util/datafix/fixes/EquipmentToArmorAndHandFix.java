package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4633796;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.unmapped.C_9475358;

public class EquipmentToArmorAndHandFix extends C_2182729 {
    public EquipmentToArmorAndHandFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_0618773(this.m_6724949().m_5643107(C_3580359.f_3739301));
    }

    private <IS> C_6383824 m_0618773(C_9475358<IS> c_9475358) {
        C_9475358<C_3327223<C_6158535<List<IS>, C_4633796>, C_8215692<?>>> c_94753582 = C_3580359.m_3054816(
            C_3580359.m_6667790(C_3580359.m_6752539("Equipment", C_3580359.m_5294473(c_9475358))), C_3580359.m_3300846()
        );
        C_9475358<C_3327223<C_6158535<List<IS>, C_4633796>, C_3327223<C_6158535<List<IS>, C_4633796>, C_8215692<?>>>> c_94753583 = C_3580359.m_0845773(
            C_3580359.m_6667790(C_3580359.m_6752539("ArmorItems", C_3580359.m_5294473(c_9475358))),
            C_3580359.m_6667790(C_3580359.m_6752539("HandItems", C_3580359.m_5294473(c_9475358))),
            C_3580359.m_3300846()
        );
        C_4742812<C_3327223<C_6158535<List<IS>, C_4633796>, C_8215692<?>>> c_4742812 = C_3580359.m_5371591(c_94753582);
        C_4742812<List<IS>> c_47428122 = C_3580359.m_8534045("Equipment", C_3580359.m_5294473(c_9475358));
        return this.m_0921830(
            "EntityEquipmentToArmorAndHandFix",
            this.m_6724949().m_2073957(C_3580359.f_1648932),
            this.m_5723448().m_2073957(C_3580359.f_1648932),
            c_2062529 -> {
                C_6158535<List<IS>, C_4633796> c_6158535 = C_6158535.m_8444405(C_3580359.m_6335308());
                C_6158535<List<IS>, C_4633796> c_61585352 = C_6158535.m_8444405(C_3580359.m_6335308());
                Optional<List<IS>> optional = c_2062529.m_3064709(c_47428122);
                if (optional.isPresent()) {
                    List<IS> list = optional.get();
                    IS object = c_9475358.m_5711097(new C_8215692<>(c_2062529.m_1031470()))
                        .m_2074969()
                        .orElseThrow(() -> new IllegalStateException("Could not parse newly created empty itemstack."));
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

                C_8215692<?> c_8215692 = c_2062529.m_9891260(C_3580359.m_4619061());
                Optional<? extends Stream<? extends C_8215692<?>>> optional2 = c_8215692.m_4434135("DropChances").flatMap(C_8215692::m_3199031);
                if (optional2.isPresent()) {
                    Iterator<? extends C_8215692<?>> iterator = Stream.concat(
                            (Stream<? extends C_8215692<?>>)optional2.get(), Stream.generate(c_8215692::m_2619603)
                        )
                        .iterator();
                    float f = iterator.next().m_2261361(0).floatValue();
                    if (!c_8215692.m_4434135("HandDropChances").isPresent()) {
                        C_8215692<?> c_82156922 = c_8215692.m_2619603().m_8166869(c_8215692.m_5076417(f)).m_8166869(c_8215692.m_5076417(0.0F));
                        c_8215692 = c_8215692.m_8354728("HandDropChances", c_82156922);
                    }

                    if (!c_8215692.m_4434135("ArmorDropChances").isPresent()) {
                        C_8215692<?> c_82156923 = c_8215692.m_2619603()
                            .m_8166869(c_8215692.m_5076417(iterator.next().m_2261361(0).floatValue()))
                            .m_8166869(c_8215692.m_5076417(iterator.next().m_2261361(0).floatValue()))
                            .m_8166869(c_8215692.m_5076417(iterator.next().m_2261361(0).floatValue()))
                            .m_8166869(c_8215692.m_5076417(iterator.next().m_2261361(0).floatValue()));
                        c_8215692 = c_8215692.m_8354728("ArmorDropChances", c_82156923);
                    }

                    c_8215692 = c_8215692.m_4282120("DropChances");
                }

                return c_2062529.m_2178435(c_4742812, c_94753583, C_3327223.m_4516495(c_6158535, C_3327223.m_4516495(c_61585352, c_8215692)));
            }
        );
    }
}

