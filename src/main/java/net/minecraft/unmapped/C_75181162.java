package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.village.Village;

public class C_75181162<T extends C_53420757> extends Goal {
    private final T f_86336119;

    public C_75181162(T c_53420757) {
        this.f_86336119 = c_53420757;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        return this.f_86336119.getAttackTarget() == null && !this.f_86336119.hasPassengers() && this.f_86336119.m_68664768();
    }

    @Override
    public boolean shouldContinue() {
        Village village = this.f_86336119.world.getVillages().getNearestVillage(new BlockPos(this.f_86336119), 0);
        return village == null;
    }

    @Override
    public void tick() {
        if (this.f_86336119.m_68664768()) {
            C_08779115 c_08779115 = this.f_86336119.m_69952107();
            if (this.f_86336119.m_02004831()) {
                this.f_86336119.m_84937317(c_08779115.m_31539408());
            } else {
                C_53420757 c_53420757 = c_08779115.m_71231646(this.f_86336119.m_41289701());
                if (c_53420757 != null && c_53420757.m_21469609()) {
                    this.f_86336119.m_84937317(c_53420757.m_07892902());
                }
            }

            this.m_87520796(c_08779115);
        }

        if (!this.f_86336119.isNavigating() && this.f_86336119.m_21469609()) {
            Vec3d vec3d = new Vec3d(this.f_86336119.m_07892902());
            Vec3d vec3d2 = new Vec3d(this.f_86336119.x, this.f_86336119.y, this.f_86336119.z);
            Vec3d vec3d3 = vec3d2.subtract(vec3d);
            vec3d = vec3d3.scale(0.4).add(vec3d);
            Vec3d vec3d4 = vec3d.subtract(vec3d2).normalize().scale(10.0).add(vec3d2);
            BlockPos blockPos = new BlockPos((int)vec3d4.x, (int)vec3d4.y, (int)vec3d4.z);
            blockPos = this.f_86336119.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, blockPos);
            if (!this.f_86336119.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0)) {
                this.m_49904967();
            }
        }
    }

    private void m_87520796(C_08779115 c_08779115) {
        Set<C_53420757> set = Sets.newHashSet();
        Village village = c_08779115.m_09141564();
        Box box = c_08779115.m_54992180();
        if (village != null) {
            List<C_53420757> list = this.f_86336119
                .world
                .getEntities(
                    C_53420757.class,
                    box == null ? this.f_86336119.getShape().expand(16.0) : box,
                    c_53420757x -> !c_53420757x.m_68664768() && C_21270082.m_99861624(c_53420757x, c_08779115)
                );
            set.addAll(list);

            for (C_53420757 c_53420757 : set) {
                c_08779115.m_87564583(c_08779115.m_75460739(), c_53420757, null, true);
            }
        }
    }

    private void m_49904967() {
        Random random = this.f_86336119.getRandom();
        BlockPos blockPos = this.f_86336119
            .world
            .getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(this.f_86336119).add(-8 + random.nextInt(16), 0, -8 + random.nextInt(16)));
        this.f_86336119.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0);
    }
}

