package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;

public class C_7559461 extends C_2956943<PathFinderMobEntity> {
    private final C_9625670<C_9000156> f_9345742;
    private final int f_5381653;
    private final int f_8478421;
    private long f_9045068;

    public C_7559461(C_9625670<C_9000156> c_9625670, int i, int j) {
        this.f_9345742 = c_9625670;
        this.f_5381653 = i;
        this.f_8478421 = j;
    }

    protected boolean m_0488171(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        Optional<C_9000156> optional = pathFinderMobEntity.m_2916169().m_5688486(this.f_9345742);
        return optional.isPresent()
            && Objects.equals(serverWorld.getDimension().getType(), optional.get().m_2762688())
            && optional.get().m_3536034().m_6350174(pathFinderMobEntity.m_1784731(), this.f_8478421);
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_5419773), Pair.of(this.f_9345742, C_6869777.f_0436064));
    }

    protected void m_2832564(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        if (l > this.f_9045068) {
            C_9009409<?> c_9009409 = pathFinderMobEntity.m_2916169();
            Optional<C_9000156> optional = c_9009409.m_5688486(this.f_9345742);
            optional.ifPresent(c_9000156 -> c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(c_9000156.m_3536034(), 0.4F, this.f_5381653)));
            this.f_9045068 = l + 80L;
        }
    }
}

