package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_6263063 extends C_0209968<LivingEntity> {
    private static final C_8688443 f_9856709 = new C_8688443().m_6070274(16.0).m_0961017().m_5465426().m_4720291();

    @Override
    public void m_6918443(ServerWorld serverWorld, LivingEntity livingEntity) {
        this.f_3951183 = serverWorld.getTime();
        List<LivingEntity> list = serverWorld.m_1263396(
            LivingEntity.class, livingEntity.getShape().grown(16.0, 16.0, 16.0), livingEntity2 -> livingEntity2 != livingEntity && livingEntity2.isAlive()
        );
        list.sort(Comparator.comparingDouble(livingEntity::squaredDistanceTo));
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        c_9009409.m_4814735(C_9625670.f_4905796, list);
        c_9009409.m_4814735(
            C_9625670.f_7030087,
            list.stream().filter(livingEntity2 -> f_9856709.m_8200193(livingEntity, livingEntity2)).filter(livingEntity::canSee).collect(Collectors.toList())
        );
    }

    @Override
    public Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_4905796, C_9625670.f_7030087);
    }
}

