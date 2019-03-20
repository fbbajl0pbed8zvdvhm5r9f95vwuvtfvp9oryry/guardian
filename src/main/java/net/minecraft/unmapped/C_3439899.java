package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_3439899 extends C_2956943<LivingEntity> {
    private final C_9625670<C_9000156> f_7266071;
    private final Predicate<C_4402181> f_3009966;

    public C_3439899(C_4402181 c_4402181, C_9625670<C_9000156> c_9625670) {
        this.f_3009966 = c_4402181.m_8988515();
        this.f_7266071 = c_9625670;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(this.f_7266071, C_6869777.f_0436064));
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_9000156 c_9000156 = livingEntity.m_2916169().m_5688486(this.f_7266071).get();
        return Objects.equals(serverWorld.getDimension().getType(), c_9000156.m_2762688()) && c_9000156.m_3536034().m_6350174(livingEntity.m_1784731(), 3.0);
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        C_9000156 c_9000156 = c_9009409.m_5688486(this.f_7266071).get();
        ServerWorld serverWorld2 = serverWorld.getServer().getWorld(c_9000156.m_2762688());
        if (!serverWorld2.m_4612032().m_7176299(c_9000156.m_3536034(), this.f_3009966)) {
            c_9009409.m_7753808(this.f_7266071);
        }
    }
}

