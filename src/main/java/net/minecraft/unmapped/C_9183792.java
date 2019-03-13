package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_9183792 extends C_0209968<LivingEntity> {
    private static final ImmutableMap<EntityType<?>, Float> f_7763797 = ImmutableMap.<EntityType<?>, Float>builder()
        .put(EntityType.ZOMBIE, 8.0F)
        .put(EntityType.EVOCATION_ILLAGER, 12.0F)
        .put(EntityType.VINDICATION_ILLAGER, 8.0F)
        .put(EntityType.VEX, 8.0F)
        .put(EntityType.f_8352723, 15.0F)
        .put(EntityType.ILLUSION_ILLAGER, 12.0F)
        .build();

    @Override
    public void m_6918443(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        c_9009409.m_4635818(C_9625670.f_7030087)
            .ifPresent(
                list -> list.stream()
                    .filter(livingEntityxx -> f_7763797.containsKey(livingEntityxx.getType()))
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= f_7763797.get(livingEntity2.getType()).floatValue())
                    .findFirst()
                    .ifPresent(livingEntityxx -> c_9009409.m_4814735(C_9625670.f_8129931, livingEntityxx))
            );
    }

    @Override
    protected Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_8129931);
    }
}

