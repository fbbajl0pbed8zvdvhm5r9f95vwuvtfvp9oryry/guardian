package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_6038672<E extends LivingEntity, T extends LivingEntity> extends C_2956943<E> {
    private final int f_3889520;
    private final float f_6620868;
    private final EntityType<? extends T> f_3293644;
    private final int f_3721095;
    private final Predicate<T> f_7532747;
    private final Predicate<E> f_5029818;
    private final C_9625670<T> f_7143715;

    public C_6038672(EntityType<? extends T> entityType, int i, Predicate<E> predicate, Predicate<T> predicate2, C_9625670<T> c_9625670, float f, int j) {
        this.f_3293644 = entityType;
        this.f_6620868 = f;
        this.f_3721095 = i * i;
        this.f_3889520 = j;
        this.f_7532747 = predicate2;
        this.f_5029818 = predicate;
        this.f_7143715 = c_9625670;
    }

    public static <T extends LivingEntity> C_6038672<LivingEntity, T> m_6554076(
        EntityType<? extends T> entityType, int i, C_9625670<T> c_9625670, float f, int j
    ) {
        return new C_6038672<>(entityType, i, livingEntity -> true, livingEntity -> true, c_9625670, f, j);
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(
            Pair.of(C_9625670.f_9913996, C_6869777.f_5419773),
            Pair.of(C_9625670.f_4659237, C_6869777.f_9124570),
            Pair.of(this.f_7143715, C_6869777.f_9124570),
            Pair.of(C_9625670.f_7030087, C_6869777.f_0436064)
        );
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, E livingEntity) {
        return this.f_5029818.test(livingEntity)
            && livingEntity.m_2916169()
                .m_4635818(C_9625670.f_7030087)
                .get()
                .stream()
                .anyMatch(livingEntityx -> this.f_3293644.equals(livingEntityx.getType()) && this.f_7532747.test((T)livingEntityx));
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, E livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        c_9009409.m_4635818(C_9625670.f_7030087)
            .ifPresent(
                list -> list.stream()
                    .filter(livingEntityxx -> this.f_3293644.equals(livingEntityxx.getType()))
                    .map(livingEntityxx -> livingEntityxx)
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= this.f_3721095)
                    .filter(this.f_7532747)
                    .findFirst()
                    .ifPresent(livingEntityxx -> {
                        c_9009409.m_4814735(this.f_7143715, (T)livingEntityxx);
                        c_9009409.m_4814735(C_9625670.f_9913996, new C_1567809(livingEntityxx));
                        c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(new C_1567809(livingEntityxx), this.f_6620868, this.f_3889520));
                    })
            );
    }
}

