package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_3576298 extends C_2956943<LivingEntity> {
    private final EntityType<?> f_1221706;
    private final int f_6106008;
    private final Predicate<LivingEntity> f_9312964;
    private final Predicate<LivingEntity> f_2789558;

    public C_3576298(EntityType<?> entityType, int i, Predicate<LivingEntity> predicate, Predicate<LivingEntity> predicate2) {
        this.f_1221706 = entityType;
        this.f_6106008 = i * i;
        this.f_9312964 = predicate2;
        this.f_2789558 = predicate;
    }

    public C_3576298(EntityType<?> entityType, int i) {
        this(entityType, i, livingEntity -> true, livingEntity -> true);
    }

    @Override
    public Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(
            Pair.of(C_9625670.f_9913996, C_6869777.f_5419773),
            Pair.of(C_9625670.f_6235287, C_6869777.f_9124570),
            Pair.of(C_9625670.f_7030087, C_6869777.f_0436064)
        );
    }

    @Override
    public boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        return this.f_2789558.test(livingEntity) && this.m_2133421(livingEntity).stream().anyMatch(this::m_4392166);
    }

    @Override
    public void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        super.m_2832564(serverWorld, livingEntity, l);
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        c_9009409.m_4635818(C_9625670.f_7030087)
            .ifPresent(
                list -> list.stream()
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= this.f_6106008)
                    .filter(this::m_4392166)
                    .findFirst()
                    .ifPresent(livingEntityxx -> {
                        c_9009409.m_4814735(C_9625670.f_6235287, livingEntityxx);
                        c_9009409.m_4814735(C_9625670.f_9913996, new C_1567809(livingEntityxx));
                    })
            );
    }

    private boolean m_4392166(LivingEntity livingEntity) {
        return this.f_1221706.equals(livingEntity.getType()) && this.f_9312964.test(livingEntity);
    }

    private List<LivingEntity> m_2133421(LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_4635818(C_9625670.f_7030087).get();
    }
}

