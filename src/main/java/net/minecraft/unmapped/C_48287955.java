package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_48287955 extends C_49935367<LivingEntity> {
    @Override
    public void m_18266863(ServerWorld serverWorld, LivingEntity livingEntity) {
        this.f_81753025 = serverWorld.getTime();
        List<LivingEntity> list = serverWorld.m_07436051(
            LivingEntity.class, livingEntity.getShape().grown(16.0, 16.0, 16.0), livingEntity2 -> livingEntity2 != livingEntity && livingEntity2.isAlive()
        );
        list.sort(Comparator.comparingDouble(livingEntity::squaredDistanceTo));
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_67864849(C_72847347.MOBS, list);
        c_51222497.m_67864849(C_72847347.VISIBLE_MOBS, list.stream().filter(livingEntity::canSee).collect(Collectors.toList()));
    }

    @Override
    protected Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.MOBS, C_72847347.VISIBLE_MOBS);
    }
}

