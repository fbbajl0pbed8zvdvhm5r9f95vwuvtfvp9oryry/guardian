package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_41104820 extends C_87953623<LivingEntity> {
    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        Optional<C_64984079> optional = c_51222497.m_55745361(C_72847347.MEETING_POINT);
        return serverWorld.getRandom().nextInt(100) == 0
            && optional.isPresent()
            && Objects.equals(serverWorld.getDimension().getType(), optional.get().m_23827134())
            && optional.get().m_98408279().m_69706092(livingEntity.m_91583273(), 4.0)
            && c_51222497.m_55745361(C_72847347.VISIBLE_MOBS).get().stream().anyMatch(livingEntityx -> EntityType.VILLAGER.equals(livingEntityx.getType()));
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(
            Pair.of(C_72847347.WALK_TARGET, C_10635490.REGISTERED),
            Pair.of(C_72847347.LOOK_TARGET, C_10635490.REGISTERED),
            Pair.of(C_72847347.MEETING_POINT, C_10635490.VALUE_PRESENT),
            Pair.of(C_72847347.VISIBLE_MOBS, C_10635490.VALUE_PRESENT),
            Pair.of(C_72847347.INTERACTION_TARGET, C_10635490.VALUE_ABSENT)
        );
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_55745361(C_72847347.VISIBLE_MOBS)
            .ifPresent(
                list -> list.stream()
                    .filter(livingEntityxx -> EntityType.VILLAGER.equals(livingEntityxx.getType()))
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= 32.0)
                    .findFirst()
                    .ifPresent(livingEntityxx -> {
                        c_51222497.m_67864849(C_72847347.INTERACTION_TARGET, livingEntityxx);
                        c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntityxx));
                        c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(new C_12775526(livingEntityxx), 0.3F, 1));
                    })
            );
    }
}

