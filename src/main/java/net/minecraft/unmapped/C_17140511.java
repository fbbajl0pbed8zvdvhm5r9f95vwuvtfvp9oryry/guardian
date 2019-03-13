package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_17140511 extends C_49935367<LivingEntity> {
    private static final ImmutableMap<EntityType<?>, Float> f_74546898 = ImmutableMap.<EntityType<?>, Float>builder()
        .put(EntityType.ZOMBIE, 8.0F)
        .put(EntityType.EVOCATION_ILLAGER, 12.0F)
        .put(EntityType.VINDICATION_ILLAGER, 8.0F)
        .put(EntityType.VEX, 8.0F)
        .put(EntityType.PILLAGER, 15.0F)
        .put(EntityType.ILLUSION_ILLAGER, 12.0F)
        .build();

    @Override
    public void m_18266863(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_82945195(C_72847347.VISIBLE_MOBS)
            .ifPresent(
                list -> list.stream()
                    .filter(livingEntityxx -> f_74546898.containsKey(livingEntityxx.getType()))
                    .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= f_74546898.get(livingEntity2.getType()).floatValue())
                    .findFirst()
                    .ifPresent(livingEntityxx -> c_51222497.m_67864849(C_72847347.NEAREST_HOSTILE, livingEntityxx))
            );
    }

    @Override
    protected Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.NEAREST_HOSTILE);
    }
}

