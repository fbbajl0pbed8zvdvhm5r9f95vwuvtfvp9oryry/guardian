package net.minecraft.util.datafix.fixes;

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

public class MobSpawnerEntityIdFix extends C_78351241 {
    public MobSpawnerEntityIdFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    private C_22499196<?> m_75042083(C_22499196<?> c_22499196) {
        if (!"MobSpawner".equals(c_22499196.m_54032749("id"))) {
            return c_22499196;
        }

        Optional<String> optional = c_22499196.m_58132698("EntityId").flatMap(C_22499196::m_14072185);
        if (optional.isPresent()) {
            C_22499196<?> c_224991962 = c_22499196.m_01189493("SpawnData");
            c_224991962 = c_224991962.m_19569765("id", c_224991962.m_87124683(optional.get().isEmpty() ? "Pig" : optional.get()));
            c_22499196 = c_22499196.m_19569765("SpawnData", c_224991962);
            c_22499196 = c_22499196.m_02104771("EntityId");
        }

        Optional<? extends Stream<? extends C_22499196<?>>> optional2 = c_22499196.m_58132698("SpawnPotentials").flatMap(C_22499196::m_65668453);
        if (optional2.isPresent()) {
            c_22499196 = c_22499196.m_19569765("SpawnPotentials", c_22499196.m_24652055(optional2.get().map(c_22499196x -> {
                Optional<String> optionalx = c_22499196x.m_58132698("Type").flatMap(C_22499196::m_14072185);
                if (optionalx.isPresent()) {
                    C_22499196<?> c_224991962 = c_22499196x.m_01189493("Properties").m_19569765("id", c_22499196x.m_87124683(optionalx.get()));
                    return c_22499196x.m_19569765("Entity", c_224991962).m_02104771("Type").m_02104771("Properties");
                } else {
                    return c_22499196x;
                }
            })));
        }

        return c_22499196;
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_25473915().m_12844247(C_17592268.f_72103131);
        return this.m_17688254("MobSpawnerEntityIdentifiersFix", this.m_72622138().m_12844247(C_17592268.f_72103131), c_50967849, c_32811432 -> {
            C_22499196<?> c_22499196 = c_32811432.m_13619890(C_17592268.m_72489512());
            c_22499196 = c_22499196.m_19569765("id", c_22499196.m_87124683("MobSpawner"));
            C_16692459<?, ? extends Optional<? extends C_32811432<?>>> c_16692459 = c_50967849.m_50411663(this.m_75042083(c_22499196));
            return !c_16692459.m_43755248().isPresent() ? c_32811432 : c_16692459.m_43755248().get();
        });
    }
}

