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

public class C_9421690 extends C_2956943<MobEntity> {
    @Nullable
    private Path f_7653449;
    @Nullable
    private BlockPos f_3034647;
    private float f_5890501;
    private int f_2775718;

    public C_9421690(int i) {
        super(ImmutableMap.of(C_9625670.f_7398453, C_6869777.f_9124570, C_9625670.f_4659237, C_6869777.f_0436064), i);
    }

    protected boolean m_0488171(ServerWorld serverWorld, MobEntity mobEntity) {
        C_9009409<?> c_9009409 = mobEntity.m_2916169();
        C_8555533 c_8555533 = c_9009409.m_4635818(C_9625670.f_4659237).get();
        if (!this.m_4275715(mobEntity, c_8555533) && this.m_6504963(mobEntity, c_8555533, serverWorld.getTime())) {
            this.f_3034647 = c_8555533.m_7668747().m_3781350();
            return true;
        } else {
            c_9009409.m_7753808(C_9625670.f_4659237);
            return false;
        }
    }

    protected boolean m_8716717(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        if (this.f_7653449 != null && this.f_3034647 != null) {
            Optional<C_8555533> optional = mobEntity.m_2916169().m_4635818(C_9625670.f_4659237);
            PathNavigation pathNavigation = mobEntity.getNavigation();
            return !pathNavigation.isDone() && optional.isPresent() && !this.m_4275715(mobEntity, optional.get());
        } else {
            return false;
        }
    }

    protected void m_9888843(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        mobEntity.getNavigation().stop();
        mobEntity.m_2916169().m_7753808(C_9625670.f_4659237);
        mobEntity.m_2916169().m_7753808(C_9625670.f_7398453);
        this.f_7653449 = null;
    }

    protected void m_2832564(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        mobEntity.m_2916169().m_4814735(C_9625670.f_7398453, this.f_7653449);
        mobEntity.getNavigation().moveAlong(this.f_7653449, this.f_5890501);
        this.f_2775718 = serverWorld.getRandom().nextInt(10);
    }

    protected void m_0616353(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        this.f_2775718--;
        if (this.f_2775718 <= 0) {
            Path path = mobEntity.getNavigation().getPath();
            C_9009409<?> c_9009409 = mobEntity.m_2916169();
            if (this.f_7653449 != path) {
                this.f_7653449 = path;
                c_9009409.m_4814735(C_9625670.f_7398453, path);
            }

            if (path != null && this.f_3034647 != null) {
                C_8555533 c_8555533 = c_9009409.m_4635818(C_9625670.f_4659237).get();
                if (c_8555533.m_7668747().m_3781350().squaredDistanceTo(this.f_3034647) > 4.0 && this.m_6504963(mobEntity, c_8555533, serverWorld.getTime())) {
                    this.f_3034647 = c_8555533.m_7668747().m_3781350();
                    this.m_2832564(serverWorld, mobEntity, l);
                }
            }
        }
    }

    private boolean m_6504963(MobEntity mobEntity, C_8555533 c_8555533, long l) {
        BlockPos blockPos = c_8555533.m_7668747().m_3781350();
        this.f_7653449 = mobEntity.getNavigation().findPath(blockPos);
        this.f_5890501 = c_8555533.m_5161526();
        if (!this.m_4275715(mobEntity, c_8555533)) {
            C_9009409<?> c_9009409 = mobEntity.m_2916169();
            boolean bl = this.f_7653449 != null && this.f_7653449.m_7154564(c_8555533.m_7668747().m_3781350());
            if (bl) {
                c_9009409.m_5713492(C_9625670.f_2674530, Optional.empty());
            } else if (!c_9009409.m_4613318(C_9625670.f_2674530)) {
                c_9009409.m_4814735(C_9625670.f_2674530, l);
            }

            if (this.f_7653449 != null) {
                return true;
            }

            Vec3d vec3d = TargetFinder.getTargetAwayFromPosition((PathFinderMobEntity)mobEntity, 10, 7, new Vec3d(blockPos));
            if (vec3d != null) {
                this.f_7653449 = mobEntity.getNavigation().findPath(vec3d.x, vec3d.y, vec3d.z);
                return this.f_7653449 != null;
            }
        }

        return false;
    }

    private boolean m_4275715(MobEntity mobEntity, C_8555533 c_8555533) {
        return c_8555533.m_7668747().m_3781350().m_8908606(new BlockPos(mobEntity)) <= c_8555533.m_1537062();
    }
}

