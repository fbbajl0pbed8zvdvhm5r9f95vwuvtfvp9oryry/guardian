package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;

public class EntityRidingToPassengersFix extends C_2182729 {
    public EntityRidingToPassengersFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_2367458 c_2367458 = this.m_6724949();
        C_2367458 c_23674582 = this.m_5723448();
        C_9475358<?> c_9475358 = c_2367458.m_5643107(C_3580359.f_5351318);
        C_9475358<?> c_94753582 = c_23674582.m_5643107(C_3580359.f_5351318);
        C_9475358<?> c_94753583 = c_2367458.m_5643107(C_3580359.f_1648932);
        return this.m_9319900(c_2367458, c_23674582, c_9475358, c_94753582, c_94753583);
    }

    private <OE, NE, EC> C_6383824 m_9319900(
        C_2367458 c_2367458, C_2367458 c_23674582, C_9475358<OE> c_9475358, C_9475358<NE> c_94753582, C_9475358<EC> c_94753583
    ) {
        C_9475358<C_3327223<String, C_3327223<C_6158535<OE, NbtEnd>, EC>>> c_94753584 = C_3580359.m_5125751(
            C_3580359.f_5351318.typeName(), C_3580359.m_3054816(C_3580359.m_6667790(C_3580359.m_6752539("Riding", c_9475358)), c_94753583)
        );
        C_9475358<C_3327223<String, C_3327223<C_6158535<List<NE>, NbtEnd>, EC>>> c_94753585 = C_3580359.m_5125751(
            C_3580359.f_5351318.typeName(),
            C_3580359.m_3054816(C_3580359.m_6667790(C_3580359.m_6752539("Passengers", C_3580359.m_5294473(c_94753582))), c_94753583)
        );
        C_9475358<?> c_94753586 = c_2367458.m_2073957(C_3580359.f_5351318);
        C_9475358<?> c_94753587 = c_23674582.m_2073957(C_3580359.f_5351318);
        if (!Objects.equals(c_94753586, c_94753584)) {
            throw new IllegalStateException("Old entity type is not what was expected.");
        }

        C_9475358<?> c_94753588 = c_2367458.m_2073957(C_3580359.f_4002796);
        C_9475358<?> c_94753589 = c_23674582.m_2073957(C_3580359.f_4002796);
        return C_6383824.m_1918997(
            this.m_8592687(
                "EntityRidingToPassengerFix",
                c_94753584,
                c_94753585,
                c_3327223 -> {
                    C_3327223<String, C_3327223<C_6158535<OE, NbtEnd>, EC>> c_33272232 = c_3327223;

                    while (true) {
                        List<C_3327223<String, C_3327223<C_6158535<List<NE>, NbtEnd>, EC>>> list = ImmutableList.of(
                            C_3327223.m_4516495("entity", C_3327223.m_4516495(C_6158535.m_8444405(new NbtEnd()), c_33272232.m_2074969().m_2074969()))
                        );
                        Optional<?> optional = c_33272232.m_2074969().m_1278000().m_7921583();
                        if (!optional.isPresent()) {
                            return list.get(0);
                        }

                        c_33272232 = (C_3327223<String, C_3327223<C_6158535<OE, NbtEnd>, EC>>)optional.get();
                    }
                }
            ),
            this.m_0921830("player RootVehicle injecter", c_94753588, c_94753589, c_2062529 -> {
                NbtElement nbtElement = c_2062529.m_0909115(new NbtEnd());
                return c_94753589.m_9921340(nbtElement).m_2074969().orElseThrow(() -> new IllegalStateException("Could not parse new player type"));
            })
        );
    }
}

