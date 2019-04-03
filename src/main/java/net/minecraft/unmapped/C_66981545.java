package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_66981545 extends C_49935367<LivingEntity> {
    @Override
    public Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.VISIBLE_VILLAGER_BABIES);
    }

    @Override
    protected void m_18266863(ServerWorld serverWorld, LivingEntity livingEntity) {
        livingEntity.m_14073201().m_67864849(C_72847347.VISIBLE_VILLAGER_BABIES, this.m_90627677(livingEntity));
    }

    private List<LivingEntity> m_90627677(LivingEntity livingEntity) {
        return this.m_77127194(livingEntity).stream().filter(this::m_21975906).collect(Collectors.toList());
    }

    private boolean m_21975906(LivingEntity livingEntity) {
        return livingEntity.getType() == EntityType.VILLAGER && livingEntity.isBaby();
    }

    private List<LivingEntity> m_77127194(LivingEntity livingEntity) {
        return livingEntity.m_14073201().m_82945195(C_72847347.VISIBLE_MOBS).orElse(Lists.newArrayList());
    }
}

