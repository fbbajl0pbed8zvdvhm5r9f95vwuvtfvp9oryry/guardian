package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_89870476 extends C_87953623<VillagerEntity> {
    private final C_72847347<C_64984079> f_51917923;
    private final float f_90319153;
    private final int f_34077609;
    private final int f_08694372;
    private final int f_36552616;

    public C_89870476(C_72847347<C_64984079> c_72847347, float f, int i, int j, int k) {
        super(
            ImmutableMap.of(
                C_72847347.CANT_REACH_WALK_TARGET_SINCE,
                C_10635490.REGISTERED,
                C_72847347.WALK_TARGET,
                C_10635490.VALUE_ABSENT,
                c_72847347,
                C_10635490.VALUE_PRESENT
            )
        );
        this.f_51917923 = c_72847347;
        this.f_90319153 = f;
        this.f_34077609 = i;
        this.f_08694372 = j;
        this.f_36552616 = k;
    }

    private void m_87744342(VillagerEntity villagerEntity, long l) {
        C_51222497<?> c_51222497 = villagerEntity.m_14073201();
        villagerEntity.m_68296443(this.f_51917923);
        c_51222497.m_23697047(this.f_51917923);
        c_51222497.m_67864849(C_72847347.CANT_REACH_WALK_TARGET_SINCE, l);
    }

    protected void m_85237502(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_51222497<?> c_51222497 = villagerEntity.m_14073201();
        c_51222497.m_82945195(this.f_51917923)
            .ifPresent(
                c_64984079 -> {
                    if (this.m_79790481(serverWorld, villagerEntity)) {
                        this.m_87744342(villagerEntity, l);
                    } else if (this.m_49081134(serverWorld, villagerEntity, c_64984079)) {
                        Vec3d vec3d = null;
                        int i = 0;
                        int j = 1000;

                        while (
                            i < 1000
                                && (
                                    vec3d == null
                                        || this.m_49081134(serverWorld, villagerEntity, C_64984079.m_49106864(villagerEntity.dimension, new BlockPos(vec3d)))
                                )
                        ) {
                            vec3d = TargetFinder.getTargetAwayFromPosition(villagerEntity, 15, 7, new Vec3d(c_64984079.m_98408279()));
                            i++;
                        }

                        if (i == 1000) {
                            this.m_87744342(villagerEntity, l);
                            return;
                        }

                        c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(vec3d, this.f_90319153, this.f_34077609));
                    } else if (!this.m_40189327(serverWorld, villagerEntity, c_64984079)) {
                        c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(c_64984079.m_98408279(), this.f_90319153, this.f_34077609));
                    }
                }
            );
    }

    private boolean m_79790481(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        Optional<Long> optional = villagerEntity.m_14073201().m_82945195(C_72847347.CANT_REACH_WALK_TARGET_SINCE);
        return optional.isPresent() ? serverWorld.getTime() - optional.get() > this.f_36552616 : false;
    }

    private boolean m_49081134(ServerWorld serverWorld, VillagerEntity villagerEntity, C_64984079 c_64984079) {
        return c_64984079.m_23827134() != serverWorld.getDimension().getType()
            || c_64984079.m_98408279().m_48374946(new BlockPos(villagerEntity)) > this.f_08694372;
    }

    private boolean m_40189327(ServerWorld serverWorld, VillagerEntity villagerEntity, C_64984079 c_64984079) {
        return c_64984079.m_23827134() == serverWorld.getDimension().getType()
            && c_64984079.m_98408279().m_48374946(new BlockPos(villagerEntity)) <= this.f_34077609;
    }
}

