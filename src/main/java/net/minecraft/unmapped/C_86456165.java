package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_86456165 extends C_49935367<LivingEntity> {
    public C_86456165() {
        this(200);
    }

    public C_86456165(int i) {
        super(i);
    }

    @Override
    protected void m_18266863(ServerWorld serverWorld, LivingEntity livingEntity) {
        m_31628037(serverWorld.getTime(), livingEntity);
    }

    @Override
    public Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.MOBS);
    }

    public static void m_31628037(long l, LivingEntity livingEntity) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        Optional<List<LivingEntity>> optional = c_51222497.m_82945195(C_72847347.MOBS);
        if (optional.isPresent()) {
            boolean bl = optional.get().stream().anyMatch(livingEntityx -> livingEntityx.getType().equals(EntityType.IRON_GOLEM));
            if (bl) {
                c_51222497.m_67864849(C_72847347.GOLEM_LAST_SEEN_TIME, l);
            }
        }
    }
}

