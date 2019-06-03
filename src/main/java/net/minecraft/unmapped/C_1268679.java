package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_1268679 extends C_0209968<LivingEntity> {
    public C_1268679() {
        this(200);
    }

    public C_1268679(int i) {
        super(i);
    }

    @Override
    protected void m_6918443(ServerWorld serverWorld, LivingEntity livingEntity) {
        m_0707921(serverWorld.getTime(), livingEntity);
    }

    @Override
    public Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_4905796);
    }

    public static void m_0707921(long l, LivingEntity livingEntity) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        Optional<List<LivingEntity>> optional = c_9009409.m_4635818(C_9625670.f_4905796);
        if (optional.isPresent()) {
            boolean bl = optional.get().stream().anyMatch(livingEntityx -> livingEntityx.getType().equals(EntityType.IRON_GOLEM));
            if (bl) {
                c_9009409.m_4814735(C_9625670.f_2786363, l);
            }
        }
    }
}

