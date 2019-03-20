package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_23380547 extends C_87953623<LivingEntity> {
    private final EntityType<?> f_29571933;
    private final int f_18402543;
    private final Predicate<LivingEntity> f_51068833;
    private final Predicate<LivingEntity> f_61090352;

    public C_23380547(EntityType<?> entityType, int i, Predicate<LivingEntity> predicate, Predicate<LivingEntity> predicate2) {
        this.f_29571933 = entityType;
        this.f_18402543 = i * i;
        this.f_51068833 = predicate2;
        this.f_61090352 = predicate;
    }

    public C_23380547(EntityType<?> entityType, int i) {
        this(entityType, i, livingEntity -> true, livingEntity -> true);
    }

    @Override
    public Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(
            Pair.of(C_72847347.LOOK_TARGET, C_10635490.REGISTERED),
            Pair.of(C_72847347.INTERACTION_TARGET, C_10635490.VALUE_ABSENT),
            Pair.of(C_72847347.VISIBLE_MOBS, C_10635490.VALUE_PRESENT)
        );
    }

    @Override
    public boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        return this.f_61090352.test(livingEntity) && this.m_68372711(livingEntity).stream().anyMatch(this::m_27377867);
    }

    @Override
    public void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        super.m_71030287(serverWorld, livingEntity, l);
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_55745361(C_72847347.VISIBLE_MOBS)
            .ifPresent(
                list -> list.stream()
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= this.f_18402543)
                    .filter(this::m_27377867)
                    .findFirst()
                    .ifPresent(livingEntityxx -> {
                        c_51222497.m_67864849(C_72847347.INTERACTION_TARGET, livingEntityxx);
                        c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntityxx));
                    })
            );
    }

    private boolean m_27377867(LivingEntity livingEntity) {
        return this.f_29571933.equals(livingEntity.getType()) && this.f_51068833.test(livingEntity);
    }

    private List<LivingEntity> m_68372711(LivingEntity livingEntity) {
        return livingEntity.m_14073201().m_55745361(C_72847347.VISIBLE_MOBS).get();
    }
}

