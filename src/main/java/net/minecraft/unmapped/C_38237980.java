package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.world.ServerWorld;

public class C_38237980 extends C_87953623<LivingEntity> {
    private final Predicate<LivingEntity> f_11104854;
    private final float f_11943888;

    public C_38237980(MobCategory mobCategory, float f) {
        this(livingEntity -> mobCategory.equals(livingEntity.getType().getType()), f);
    }

    public C_38237980(EntityType<?> entityType, float f) {
        this(livingEntity -> entityType.equals(livingEntity.getType()), f);
    }

    public C_38237980(Predicate<LivingEntity> predicate, float f) {
        this.f_11104854 = predicate;
        this.f_11943888 = f * f;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.LOOK_TARGET, C_10635490.VALUE_ABSENT), Pair.of(C_72847347.VISIBLE_MOBS, C_10635490.VALUE_PRESENT));
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        return livingEntity.m_14073201().m_82945195(C_72847347.VISIBLE_MOBS).get().stream().anyMatch(this.f_11104854);
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_82945195(C_72847347.VISIBLE_MOBS)
            .ifPresent(
                list -> list.stream()
                    .filter(this.f_11104854)
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= this.f_11943888)
                    .findFirst()
                    .ifPresent(livingEntityxx -> c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntityxx)))
            );
    }
}

