package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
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
            Pair.of(C_72847347.LOOK_TARGET, C_10635490.ANY),
            Pair.of(C_72847347.INTERACTION_TARGET, C_10635490.UNSET),
            Pair.of(C_72847347.VISIBLE_MOBS, C_10635490.SET)
        );
    }

    @Override
    public boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        return this.f_61090352.test(livingEntity)
            && livingEntity.m_14073201()
                .m_82945195(C_72847347.VISIBLE_MOBS)
                .get()
                .stream()
                .anyMatch(livingEntityx -> this.f_29571933.equals(livingEntityx.getType()) && this.f_51068833.test(livingEntityx));
    }

    @Override
    public void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        super.m_71030287(serverWorld, livingEntity, l);
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_82945195(C_72847347.VISIBLE_MOBS)
            .ifPresent(
                list -> list.stream()
                    .filter(livingEntityxx -> this.f_29571933.equals(livingEntityxx.getType()))
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= this.f_18402543)
                    .filter(this.f_51068833)
                    .findFirst()
                    .ifPresent(livingEntityxx -> {
                        c_51222497.m_67864849(C_72847347.INTERACTION_TARGET, livingEntityxx);
                        c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntityxx));
                    })
            );
    }
}

