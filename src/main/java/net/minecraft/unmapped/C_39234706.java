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

public class C_39234706 extends C_49935367<LivingEntity> {
    @Override
    public void m_18266863(ServerWorld serverWorld, LivingEntity livingEntity) {
        this.f_81753025 = serverWorld.getTime();
        List<PlayerEntity> list = serverWorld.m_82008136()
            .stream()
            .filter(EntityFilter.NOT_SPECTATOR)
            .filter(serverPlayerEntity -> livingEntity.squaredDistanceTo(serverPlayerEntity) < 256.0)
            .sorted(Comparator.comparingDouble(livingEntity::squaredDistanceTo))
            .collect(Collectors.toList());
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_67864849(C_72847347.NEAREST_PLAYERS, list);
        c_51222497.m_08908582(C_72847347.NEAREST_VISIBLE_PLAYER, list.stream().filter(livingEntity::canSee).findFirst());
    }

    @Override
    protected Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.NEAREST_PLAYERS, C_72847347.NEAREST_VISIBLE_PLAYER);
    }
}

