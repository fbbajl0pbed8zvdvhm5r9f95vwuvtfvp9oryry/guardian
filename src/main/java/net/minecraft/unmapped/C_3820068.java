package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_3820068 extends C_0209968<LivingEntity> {
    @Override
    public void m_6918443(ServerWorld serverWorld, LivingEntity livingEntity) {
        this.f_3951183 = serverWorld.getTime();
        List<PlayerEntity> list = serverWorld.m_2450655()
            .stream()
            .filter(EntityFilter.NOT_SPECTATOR)
            .filter(serverPlayerEntity -> livingEntity.squaredDistanceTo(serverPlayerEntity) < 256.0)
            .sorted(Comparator.comparingDouble(livingEntity::squaredDistanceTo))
            .collect(Collectors.toList());
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        c_9009409.m_4814735(C_9625670.f_0372329, list);
        c_9009409.m_5713492(C_9625670.f_1632940, list.stream().filter(livingEntity::canSee).findFirst());
    }

    @Override
    protected Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_0372329, C_9625670.f_1632940);
    }
}

