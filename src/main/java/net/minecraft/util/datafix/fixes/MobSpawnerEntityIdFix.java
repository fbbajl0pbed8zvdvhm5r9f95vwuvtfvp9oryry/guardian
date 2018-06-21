package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.unmapped.C_9475358;

public class MobSpawnerEntityIdFix extends C_2182729 {
    public MobSpawnerEntityIdFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    private C_8215692<?> m_7571232(C_8215692<?> c_8215692) {
        if (!"MobSpawner".equals(c_8215692.m_6577351("id"))) {
            return c_8215692;
        }

        Optional<String> optional = c_8215692.m_4434135("EntityId").flatMap(C_8215692::m_4405949);
        if (optional.isPresent()) {
            C_8215692<?> c_82156922 = c_8215692.m_9719591("SpawnData");
            c_82156922 = c_82156922.m_8354728("id", c_82156922.m_7591689(optional.get().isEmpty() ? "Pig" : optional.get()));
            c_8215692 = c_8215692.m_8354728("SpawnData", c_82156922);
            c_8215692 = c_8215692.m_4282120("EntityId");
        }

        Optional<? extends Stream<? extends C_8215692<?>>> optional2 = c_8215692.m_4434135("SpawnPotentials").flatMap(C_8215692::m_3199031);
        if (optional2.isPresent()) {
            c_8215692 = c_8215692.m_8354728("SpawnPotentials", c_8215692.m_9862181(optional2.get().map(c_8215692x -> {
                Optional<String> optionalx = c_8215692x.m_4434135("Type").flatMap(C_8215692::m_4405949);
                if (optionalx.isPresent()) {
                    C_8215692<?> c_82156922 = c_8215692x.m_9719591("Properties").m_8354728("id", c_8215692x.m_7591689(optionalx.get()));
                    return c_8215692x.m_8354728("Entity", c_82156922).m_4282120("Type").m_4282120("Properties");
                } else {
                    return c_8215692x;
                }
            })));
        }

        return c_8215692;
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_5723448().m_2073957(C_3580359.f_4822976);
        return this.m_0921830("MobSpawnerEntityIdentifiersFix", this.m_6724949().m_2073957(C_3580359.f_4822976), c_9475358, c_2062529 -> {
            C_8215692<?> c_8215692 = c_2062529.m_9099615(C_3580359.m_4619061());
            c_8215692 = c_8215692.m_8354728("id", c_8215692.m_7591689("MobSpawner"));
            C_3327223<?, ? extends Optional<? extends C_2062529<?>>> c_3327223 = c_9475358.m_6462567(this.m_7571232(c_8215692));
            return !c_3327223.m_2074969().isPresent() ? c_2062529 : c_3327223.m_2074969().get();
        });
    }
}

