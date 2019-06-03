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

public class C_9183792 extends C_0209968<LivingEntity> {
    private static final ImmutableMap<EntityType<?>, Float> f_7763797 = ImmutableMap.<EntityType<?>, Float>builder()
        .put(EntityType.DROWNED, 8.0F)
        .put(EntityType.EVOCATION_ILLAGER, 12.0F)
        .put(EntityType.HUSK, 8.0F)
        .put(EntityType.ILLUSION_ILLAGER, 12.0F)
        .put(EntityType.f_8352723, 15.0F)
        .put(EntityType.f_1709052, 12.0F)
        .put(EntityType.VEX, 8.0F)
        .put(EntityType.VINDICATION_ILLAGER, 10.0F)
        .put(EntityType.ZOMBIE, 8.0F)
        .put(EntityType.ZOMBIE_VILLAGER, 8.0F)
        .build();

    @Override
    public Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_8129931);
    }

    @Override
    protected void m_6918443(ServerWorld serverWorld, LivingEntity livingEntity) {
        livingEntity.m_2916169().m_5713492(C_9625670.f_8129931, this.m_9504725(livingEntity));
    }

    private Optional<LivingEntity> m_9504725(LivingEntity livingEntity) {
        return this.m_8469265(livingEntity)
            .flatMap(
                list -> list.stream()
                    .filter(this::m_0567063)
                    .filter(livingEntity2 -> this.m_0829727(livingEntity, livingEntity2))
                    .min((livingEntity2, livingEntity3) -> this.m_2807745(livingEntity, livingEntity2, livingEntity3))
            );
    }

    private Optional<List<LivingEntity>> m_8469265(LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_4635818(C_9625670.f_7030087);
    }

    private int m_2807745(LivingEntity livingEntity, LivingEntity livingEntity2, LivingEntity livingEntity3) {
        return MathHelper.floor(livingEntity2.squaredDistanceTo(livingEntity) - livingEntity3.squaredDistanceTo(livingEntity));
    }

    private boolean m_0829727(LivingEntity livingEntity, LivingEntity livingEntity2) {
        float f = f_7763797.get(livingEntity2.getType());
        return livingEntity2.squaredDistanceTo(livingEntity) <= f * f;
    }

    private boolean m_0567063(LivingEntity livingEntity) {
        return f_7763797.containsKey(livingEntity.getType());
    }
}

