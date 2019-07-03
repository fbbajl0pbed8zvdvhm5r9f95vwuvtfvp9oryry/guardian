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

public class C_75181162<T extends C_53420757> extends Goal {
    private final T f_86336119;

    public C_75181162(T c_53420757) {
        this.f_86336119 = c_53420757;
        this.setControls(EnumSet.of(Goal.C_33472295.MOVE));
    }

    @Override
    public boolean canStart() {
        return this.f_86336119.getAttackTarget() == null
            && !this.f_86336119.hasPassengers()
            && this.f_86336119.m_68664768()
            && !this.f_86336119.m_69952107().m_28392676()
            && !((ServerWorld)this.f_86336119.world).m_26091050(new BlockPos(this.f_86336119));
    }

    @Override
    public boolean shouldContinue() {
        return this.f_86336119.m_68664768()
            && !this.f_86336119.m_69952107().m_28392676()
            && this.f_86336119.world instanceof ServerWorld
            && !((ServerWorld)this.f_86336119.world).m_26091050(new BlockPos(this.f_86336119));
    }

    @Override
    public void tick() {
        if (this.f_86336119.m_68664768()) {
            C_08779115 c_08779115 = this.f_86336119.m_69952107();
            if (this.f_86336119.ticks % 20 == 0) {
                this.m_87520796(c_08779115);
            }

            if (!this.f_86336119.isNavigating()) {
                Vec3d vec3d = TargetFinder.getTargetAwayFromPosition(this.f_86336119, 15, 4, new Vec3d(c_08779115.m_31539408()));
                if (vec3d != null) {
                    this.f_86336119.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, 1.0);
                }
            }
        }
    }

    private void m_87520796(C_08779115 c_08779115) {
        if (c_08779115.m_91540410()) {
            Set<C_53420757> set = Sets.newHashSet();
            List<C_53420757> list = this.f_86336119
                .world
                .m_07436051(
                    C_53420757.class,
                    this.f_86336119.getShape().expand(16.0),
                    c_53420757x -> !c_53420757x.m_68664768() && C_21270082.m_99861624(c_53420757x, c_08779115)
                );
            set.addAll(list);

            for (C_53420757 c_53420757 : set) {
                c_08779115.m_87564583(c_08779115.m_75460739(), c_53420757, null, true);
            }
        }
    }
}

