package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_0986195 extends C_2956943<LivingEntity> {
    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        Optional<C_9000156> optional = c_9009409.m_4635818(C_9625670.f_0223361);
        return serverWorld.getRandom().nextInt(100) == 0
            && optional.isPresent()
            && Objects.equals(serverWorld.getDimension().getType(), optional.get().m_2762688())
            && livingEntity.getSquaredDistanceTo(optional.get().m_3536034()) <= 16.0
            && c_9009409.m_4635818(C_9625670.f_7030087).get().stream().anyMatch(livingEntityx -> EntityType.VILLAGER.equals(livingEntityx.getType()));
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(
            Pair.of(C_9625670.f_4659237, C_6869777.f_5419773),
            Pair.of(C_9625670.f_9913996, C_6869777.f_5419773),
            Pair.of(C_9625670.f_0223361, C_6869777.f_0436064),
            Pair.of(C_9625670.f_7030087, C_6869777.f_0436064),
            Pair.of(C_9625670.f_6235287, C_6869777.f_9124570)
        );
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        c_9009409.m_4635818(C_9625670.f_7030087)
            .ifPresent(
                list -> list.stream()
                    .filter(livingEntityxx -> EntityType.VILLAGER.equals(livingEntityxx.getType()))
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= 32.0)
                    .findFirst()
                    .ifPresent(livingEntityxx -> {
                        c_9009409.m_4814735(C_9625670.f_6235287, livingEntityxx);
                        c_9009409.m_4814735(C_9625670.f_9913996, new C_1567809(livingEntityxx));
                        c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(new C_1567809(livingEntityxx), 0.3F, 1));
                    })
            );
    }
}

