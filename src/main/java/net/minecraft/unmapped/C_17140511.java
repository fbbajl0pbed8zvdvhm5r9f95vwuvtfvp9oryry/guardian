package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;

public class C_17140511 extends C_49935367<LivingEntity> {
    private static final ImmutableMap<EntityType<?>, Float> f_74546898 = ImmutableMap.<EntityType<?>, Float>builder()
        .put(EntityType.DROWNED, 8.0F)
        .put(EntityType.EVOCATION_ILLAGER, 12.0F)
        .put(EntityType.HUSK, 8.0F)
        .put(EntityType.ILLUSION_ILLAGER, 12.0F)
        .put(EntityType.PILLAGER, 15.0F)
        .put(EntityType.RAVAGER, 12.0F)
        .put(EntityType.VEX, 8.0F)
        .put(EntityType.VINDICATION_ILLAGER, 10.0F)
        .put(EntityType.ZOMBIE, 8.0F)
        .put(EntityType.ZOMBIE_VILLAGER, 8.0F)
        .build();

    @Override
    public Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.NEAREST_HOSTILE);
    }

    @Override
    protected void m_18266863(ServerWorld serverWorld, LivingEntity livingEntity) {
        livingEntity.m_14073201().m_08908582(C_72847347.NEAREST_HOSTILE, this.m_42882836(livingEntity));
    }

    private Optional<LivingEntity> m_42882836(LivingEntity livingEntity) {
        return this.m_37093542(livingEntity)
            .flatMap(
                list -> list.stream()
                    .filter(this::m_62990701)
                    .filter(livingEntity2 -> this.m_50819448(livingEntity, livingEntity2))
                    .min((livingEntity2, livingEntity3) -> this.m_71069365(livingEntity, livingEntity2, livingEntity3))
            );
    }

    private Optional<List<LivingEntity>> m_37093542(LivingEntity livingEntity) {
        return livingEntity.m_14073201().m_82945195(C_72847347.VISIBLE_MOBS);
    }

    private int m_71069365(LivingEntity livingEntity, LivingEntity livingEntity2, LivingEntity livingEntity3) {
        return MathHelper.floor(livingEntity2.squaredDistanceTo(livingEntity) - livingEntity3.squaredDistanceTo(livingEntity));
    }

    private boolean m_50819448(LivingEntity livingEntity, LivingEntity livingEntity2) {
        float f = f_74546898.get(livingEntity2.getType());
        return livingEntity2.squaredDistanceTo(livingEntity) <= f * f;
    }

    private boolean m_62990701(LivingEntity livingEntity) {
        return f_74546898.containsKey(livingEntity.getType());
    }
}

