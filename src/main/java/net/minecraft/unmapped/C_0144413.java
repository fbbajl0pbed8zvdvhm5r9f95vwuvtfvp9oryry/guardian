package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_0144413 extends C_0209968<LivingEntity> {
    @Override
    public Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_2495080);
    }

    @Override
    protected void m_6918443(ServerWorld serverWorld, LivingEntity livingEntity) {
        livingEntity.m_2916169().m_4814735(C_9625670.f_2495080, this.m_6675510(livingEntity));
    }

    private List<LivingEntity> m_6675510(LivingEntity livingEntity) {
        return this.m_9945064(livingEntity).stream().filter(this::m_6729541).collect(Collectors.toList());
    }

    private boolean m_6729541(LivingEntity livingEntity) {
        return livingEntity.getType() == EntityType.VILLAGER && livingEntity.isBaby();
    }

    private List<LivingEntity> m_9945064(LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_4635818(C_9625670.f_7030087).orElse(Lists.newArrayList());
    }
}

