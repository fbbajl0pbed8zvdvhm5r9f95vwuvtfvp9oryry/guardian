package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;

public class C_65698714 extends C_87953623<PathFinderMobEntity> {
    private final C_72847347<C_64984079> f_03206941;
    private final int f_05089977;
    private final int f_45736992;
    private long f_61230237;

    public C_65698714(C_72847347<C_64984079> c_72847347, int i, int j) {
        this.f_03206941 = c_72847347;
        this.f_05089977 = i;
        this.f_45736992 = j;
    }

    protected boolean m_69231279(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        Optional<C_64984079> optional = pathFinderMobEntity.m_14073201().m_55745361(this.f_03206941);
        return optional.isPresent()
            && Objects.equals(serverWorld.getDimension().getType(), optional.get().m_23827134())
            && optional.get().m_98408279().m_69706092(pathFinderMobEntity.m_91583273(), this.f_45736992);
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.REGISTERED), Pair.of(this.f_03206941, C_10635490.VALUE_PRESENT));
    }

    protected void m_31464820(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        if (l > this.f_61230237) {
            C_51222497<?> c_51222497 = pathFinderMobEntity.m_14073201();
            Optional<C_64984079> optional = c_51222497.m_55745361(this.f_03206941);
            optional.ifPresent(c_64984079 -> c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(c_64984079.m_98408279(), 0.4F, this.f_05089977)));
            this.f_61230237 = l + 80L;
        }
    }
}

