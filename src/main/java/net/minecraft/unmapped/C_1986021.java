package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_1986021<T extends C_3095931> extends Goal {
    private final T f_9688929;

    public C_1986021(T c_3095931) {
        this.f_9688929 = c_3095931;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        return this.f_9688929.getAttackTarget() == null
            && !this.f_9688929.hasPassengers()
            && this.f_9688929.m_7319228()
            && !this.f_9688929.m_8653670().m_2915035()
            && !((ServerWorld)this.f_9688929.world).m_9130187(new BlockPos(this.f_9688929));
    }

    @Override
    public boolean shouldContinue() {
        return this.f_9688929.m_7319228()
            && !this.f_9688929.m_8653670().m_2915035()
            && this.f_9688929.world instanceof ServerWorld
            && !((ServerWorld)this.f_9688929.world).m_9130187(new BlockPos(this.f_9688929));
    }

    @Override
    public void tick() {
        if (this.f_9688929.m_7319228()) {
            C_1227692 c_1227692 = this.f_9688929.m_8653670();
            if (this.f_9688929.ticks % 20 == 0) {
                this.m_7816075(c_1227692);
            }

            if (!this.f_9688929.isNavigating()) {
                Vec3d vec3d = TargetFinder.getTargetAwayFromPosition(this.f_9688929, 15, 4, new Vec3d(c_1227692.m_7023110()));
                if (vec3d != null) {
                    this.f_9688929.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, 1.0);
                }
            }
        }
    }

    private void m_7816075(C_1227692 c_1227692) {
        if (c_1227692.m_4055726()) {
            Set<C_3095931> set = Sets.newHashSet();
            List<C_3095931> list = this.f_9688929
                .world
                .m_1263396(
                    C_3095931.class,
                    this.f_9688929.getShape().expand(16.0),
                    c_3095931x -> !c_3095931x.m_7319228() && C_9200083.m_9047128(c_3095931x, c_1227692)
                );
            set.addAll(list);

            for (C_3095931 c_3095931 : set) {
                c_1227692.m_1938151(c_1227692.m_3194036(), c_3095931, null, true);
            }
        }
    }
}

