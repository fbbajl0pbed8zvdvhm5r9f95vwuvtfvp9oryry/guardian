package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.unmapped.C_2062529;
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
import net.minecraft.util.Utils;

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

    private <OldEntityTree, NewEntityTree, Entity> C_6383824 m_9319900(
        C_2367458 c_2367458, C_2367458 c_23674582, C_9475358<OldEntityTree> c_9475358, C_9475358<NewEntityTree> c_94753582, C_9475358<Entity> c_94753583
    ) {
        C_9475358<C_3327223<String, C_3327223<C_6158535<OldEntityTree, C_4633796>, Entity>>> c_94753584 = C_3580359.m_5125751(
            C_3580359.f_5351318.typeName(), C_3580359.m_3054816(C_3580359.m_6667790(C_3580359.m_6752539("Riding", c_9475358)), c_94753583)
        );
        C_9475358<C_3327223<String, C_3327223<C_6158535<List<NewEntityTree>, C_4633796>, Entity>>> c_94753585 = C_3580359.m_5125751(
            C_3580359.f_5351318.typeName(),
            C_3580359.m_3054816(C_3580359.m_6667790(C_3580359.m_6752539("Passengers", C_3580359.m_5294473(c_94753582))), c_94753583)
        );
        C_9475358<?> c_94753586 = c_2367458.m_2073957(C_3580359.f_5351318);
        C_9475358<?> c_94753587 = c_23674582.m_2073957(C_3580359.f_5351318);
        if (!Objects.equals(c_94753586, c_94753584)) {
            throw new IllegalStateException("Old entity type is not what was expected.");
        }

        if (!c_94753587.m_4705506(c_94753585, true)) {
            throw new IllegalStateException("New entity type is not what was expected.");
        }

        C_4742812<C_3327223<String, C_3327223<C_6158535<OldEntityTree, C_4633796>, Entity>>> c_4742812 = C_3580359.m_5371591(c_94753584);
        C_4742812<C_3327223<String, C_3327223<C_6158535<List<NewEntityTree>, C_4633796>, Entity>>> c_47428122 = C_3580359.m_5371591(c_94753585);
        C_4742812<NewEntityTree> c_47428123 = C_3580359.m_5371591(c_94753582);
        C_9475358<?> c_94753588 = c_2367458.m_2073957(C_3580359.f_4002796);
        C_9475358<?> c_94753589 = c_23674582.m_2073957(C_3580359.f_4002796);
        return C_6383824.m_1918997(
            this.m_8592687(
                "EntityRidingToPassengerFix",
                c_94753584,
                c_94753585,
                c_8785082 -> c_3327223 -> {
                    Optional<C_3327223<String, C_3327223<C_6158535<List<NewEntityTree>, C_4633796>, Entity>>> optional = Optional.empty();
                    C_3327223<String, C_3327223<C_6158535<OldEntityTree, C_4633796>, Entity>> c_33272232 = c_3327223;

                    while (true) {
                        C_6158535<List<NewEntityTree>, C_4633796> c_6158535 = Utils.m_3498235(
                            optional.map(
                                c_3327223x -> {
                                    C_2062529<NewEntityTree> c_2062529 = c_94753582.m_2938451(c_8785082)
                                        .orElseThrow(() -> new IllegalStateException("Could not create new entity tree"));
                                    NewEntityTree object = c_2062529.m_1112527(c_47428122, c_3327223x)
                                        .m_3064709(c_47428123)
                                        .orElseThrow(() -> new IllegalStateException("Should always have an entity tree here"));
                                    return C_6158535.m_2008699(ImmutableList.of(object));
                                }
                            ),
                            C_6158535.m_8444405(C_3580359.m_6335308())
                        );
                        optional = Optional.of(
                            C_3327223.m_4516495(C_3580359.f_5351318.typeName(), C_3327223.m_4516495(c_6158535, c_33272232.m_2074969().m_2074969()))
                        );
                        Optional<OldEntityTree> optional2 = c_33272232.m_2074969().m_1278000().m_7921583();
                        if (!optional2.isPresent()) {
                            return optional.orElseThrow(() -> new IllegalStateException("Should always have an entity tree here"));
                        }

                        c_33272232 = new C_2062529<>(c_9475358, c_8785082, optional2.get())
                            .m_3064709(c_4742812)
                            .orElseThrow(() -> new IllegalStateException("Should always have an entity here"));
                    }
                }
            ),
            this.m_0921830("player RootVehicle injecter", c_94753588, c_94753589, c_2062529 -> {
                C_8215692<?> c_8215692 = c_2062529.m_0909115();
                return c_94753589.m_6462567(c_8215692).m_2074969().orElseThrow(() -> new IllegalStateException("Could not parse new player type"));
            })
        );
    }
}

