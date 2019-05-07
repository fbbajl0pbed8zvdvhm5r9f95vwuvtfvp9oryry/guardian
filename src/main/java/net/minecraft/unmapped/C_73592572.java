package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_73592572 extends C_87953623<MobEntity> {
    @Nullable
    private Path f_98359384;
    @Nullable
    private BlockPos f_39054925;
    private float f_76103785;
    private int f_17213879;

    public C_73592572(int i) {
        super(ImmutableMap.of(C_72847347.PATH, C_10635490.VALUE_ABSENT, C_72847347.WALK_TARGET, C_10635490.VALUE_PRESENT), i);
    }

    protected boolean m_80931655(ServerWorld serverWorld, MobEntity mobEntity) {
        C_51222497<?> c_51222497 = mobEntity.m_14073201();
        C_13556111 c_13556111 = c_51222497.m_82945195(C_72847347.WALK_TARGET).get();
        if (!this.m_51798988(mobEntity, c_13556111) && this.m_11983167(mobEntity, c_13556111, serverWorld.getTime())) {
            this.f_39054925 = c_13556111.m_22040720().m_52161289();
            return true;
        } else {
            c_51222497.m_23697047(C_72847347.WALK_TARGET);
            return false;
        }
    }

    protected boolean m_96642746(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        if (this.f_98359384 != null && this.f_39054925 != null) {
            Optional<C_13556111> optional = mobEntity.m_14073201().m_82945195(C_72847347.WALK_TARGET);
            PathNavigation pathNavigation = mobEntity.getNavigation();
            return !pathNavigation.isDone() && optional.isPresent() && !this.m_51798988(mobEntity, optional.get());
        } else {
            return false;
        }
    }

    protected void m_24410427(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        mobEntity.getNavigation().stop();
        mobEntity.m_14073201().m_23697047(C_72847347.WALK_TARGET);
        mobEntity.m_14073201().m_23697047(C_72847347.PATH);
        this.f_98359384 = null;
    }

    protected void m_94271254(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        mobEntity.m_14073201().m_67864849(C_72847347.PATH, this.f_98359384);
        mobEntity.getNavigation().moveAlong(this.f_98359384, this.f_76103785);
        this.f_17213879 = serverWorld.getRandom().nextInt(10);
    }

    protected void m_41601476(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        this.f_17213879--;
        if (this.f_17213879 <= 0) {
            Path path = mobEntity.getNavigation().getPath();
            C_51222497<?> c_51222497 = mobEntity.m_14073201();
            if (this.f_98359384 != path) {
                this.f_98359384 = path;
                c_51222497.m_67864849(C_72847347.PATH, path);
            }

            if (path != null && this.f_39054925 != null) {
                C_13556111 c_13556111 = c_51222497.m_82945195(C_72847347.WALK_TARGET).get();
                if (c_13556111.m_22040720().m_52161289().squaredDistanceTo(this.f_39054925) > 4.0
                    && this.m_11983167(mobEntity, c_13556111, serverWorld.getTime())) {
                    this.f_39054925 = c_13556111.m_22040720().m_52161289();
                    this.m_94271254(serverWorld, mobEntity, l);
                }
            }
        }
    }

    private boolean m_11983167(MobEntity mobEntity, C_13556111 c_13556111, long l) {
        BlockPos blockPos = c_13556111.m_22040720().m_52161289();
        this.f_98359384 = mobEntity.getNavigation().findPath(blockPos);
        this.f_76103785 = c_13556111.m_39056169();
        if (!this.m_51798988(mobEntity, c_13556111)) {
            C_51222497<?> c_51222497 = mobEntity.m_14073201();
            boolean bl = this.f_98359384 != null && this.f_98359384.m_29569285(c_13556111.m_22040720().m_52161289());
            if (bl) {
                c_51222497.m_08908582(C_72847347.CANT_REACH_WALK_TARGET_SINCE, Optional.empty());
            } else if (!c_51222497.m_04079643(C_72847347.CANT_REACH_WALK_TARGET_SINCE)) {
                c_51222497.m_67864849(C_72847347.CANT_REACH_WALK_TARGET_SINCE, l);
            }

            if (this.f_98359384 != null) {
                return true;
            }

            Vec3d vec3d = TargetFinder.getTargetAwayFromPosition((PathFinderMobEntity)mobEntity, 10, 7, new Vec3d(blockPos));
            if (vec3d != null) {
                this.f_98359384 = mobEntity.getNavigation().findPath(vec3d.x, vec3d.y, vec3d.z);
                return this.f_98359384 != null;
            }
        }

        return false;
    }

    private boolean m_51798988(MobEntity mobEntity, C_13556111 c_13556111) {
        return c_13556111.m_22040720().m_52161289().m_48374946(new BlockPos(mobEntity)) <= c_13556111.m_30415766();
    }
}

