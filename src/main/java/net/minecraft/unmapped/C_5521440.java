package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.world.ServerWorld;

public class C_5521440 extends C_2956943<LivingEntity> {
    private final Predicate<LivingEntity> f_8864020;
    private final float f_4202310;

    public C_5521440(MobCategory mobCategory, float f) {
        this(livingEntity -> mobCategory.equals(livingEntity.getType().getType()), f);
    }

    public C_5521440(EntityType<?> entityType, float f) {
        this(livingEntity -> entityType.equals(livingEntity.getType()), f);
    }

    public C_5521440(Predicate<LivingEntity> predicate, float f) {
        this.f_8864020 = predicate;
        this.f_4202310 = f * f;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_9913996, C_6869777.f_9124570), Pair.of(C_9625670.f_7030087, C_6869777.f_0436064));
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_4635818(C_9625670.f_7030087).get().stream().anyMatch(this.f_8864020);
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        c_9009409.m_4635818(C_9625670.f_7030087)
            .ifPresent(
                list -> list.stream()
                    .filter(this.f_8864020)
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= this.f_4202310)
                    .findFirst()
                    .ifPresent(livingEntityxx -> c_9009409.m_4814735(C_9625670.f_9913996, new C_1567809(livingEntityxx)))
            );
    }
}

