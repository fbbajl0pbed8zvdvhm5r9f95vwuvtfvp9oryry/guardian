package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_57575521<E extends LivingEntity, T extends LivingEntity> extends C_87953623<E> {
    private final int f_23936220;
    private final float f_43945670;
    private final EntityType<? extends T> f_56367583;
    private final int f_06393567;
    private final Predicate<T> f_82863143;
    private final Predicate<E> f_17456073;
    private final C_72847347<T> f_59140425;

    public C_57575521(EntityType<? extends T> entityType, int i, Predicate<E> predicate, Predicate<T> predicate2, C_72847347<T> c_72847347, float f, int j) {
        this.f_56367583 = entityType;
        this.f_43945670 = f;
        this.f_06393567 = i * i;
        this.f_23936220 = j;
        this.f_82863143 = predicate2;
        this.f_17456073 = predicate;
        this.f_59140425 = c_72847347;
    }

    public static <T extends LivingEntity> C_57575521<LivingEntity, T> m_07176830(
        EntityType<? extends T> entityType, int i, C_72847347<T> c_72847347, float f, int j
    ) {
        return new C_57575521<>(entityType, i, livingEntity -> true, livingEntity -> true, c_72847347, f, j);
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(
            Pair.of(C_72847347.LOOK_TARGET, C_10635490.REGISTERED),
            Pair.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT),
            Pair.of(this.f_59140425, C_10635490.VALUE_ABSENT),
            Pair.of(C_72847347.VISIBLE_MOBS, C_10635490.VALUE_PRESENT)
        );
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, E livingEntity) {
        return this.f_17456073.test(livingEntity)
            && livingEntity.m_14073201()
                .m_82945195(C_72847347.VISIBLE_MOBS)
                .get()
                .stream()
                .anyMatch(livingEntityx -> this.f_56367583.equals(livingEntityx.getType()) && this.f_82863143.test((T)livingEntityx));
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, E livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_82945195(C_72847347.VISIBLE_MOBS)
            .ifPresent(
                list -> list.stream()
                    .filter(livingEntityxx -> this.f_56367583.equals(livingEntityxx.getType()))
                    .map(livingEntityxx -> livingEntityxx)
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= this.f_06393567)
                    .filter(this.f_82863143)
                    .findFirst()
                    .ifPresent(livingEntityxx -> {
                        c_51222497.m_67864849(this.f_59140425, (T)livingEntityxx);
                        c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntityxx));
                        c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(new C_12775526(livingEntityxx), this.f_43945670, this.f_23936220));
                    })
            );
    }
}

