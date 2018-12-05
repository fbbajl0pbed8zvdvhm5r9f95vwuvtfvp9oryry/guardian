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

public class C_1986021<T extends C_3095931> extends Goal {
    private final T f_9688929;

    public C_1986021(T c_3095931) {
        this.f_9688929 = c_3095931;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        return this.f_9688929.getAttackTarget() == null && !this.f_9688929.hasPassengers() && this.f_9688929.m_7319228();
    }

    @Override
    public boolean shouldContinue() {
        Village village = this.f_9688929.world.getVillages().getNearestVillage(new BlockPos(this.f_9688929), 0);
        return village == null;
    }

    @Override
    public void tick() {
        if (this.f_9688929.m_7319228()) {
            C_1227692 c_1227692 = this.f_9688929.m_8653670();
            if (this.f_9688929.m_5702226()) {
                this.f_9688929.m_9822580(c_1227692.m_7023110());
            } else {
                C_3095931 c_3095931 = c_1227692.m_5038015(this.f_9688929.m_0438403());
                if (c_3095931 != null && c_3095931.m_9493832()) {
                    this.f_9688929.m_9822580(c_3095931.m_2967308());
                }
            }

            this.m_7816075(c_1227692);
        }

        if (!this.f_9688929.isNavigating() && this.f_9688929.m_9493832()) {
            Vec3d vec3d = new Vec3d(this.f_9688929.m_2967308());
            Vec3d vec3d2 = new Vec3d(this.f_9688929.x, this.f_9688929.y, this.f_9688929.z);
            Vec3d vec3d3 = vec3d2.subtract(vec3d);
            vec3d = vec3d3.scale(0.4).add(vec3d);
            Vec3d vec3d4 = vec3d.subtract(vec3d2).normalize().scale(10.0).add(vec3d2);
            BlockPos blockPos = new BlockPos((int)vec3d4.x, (int)vec3d4.y, (int)vec3d4.z);
            blockPos = this.f_9688929.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, blockPos);
            if (!this.f_9688929.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0)) {
                this.m_1252932();
            }
        }
    }

    private void m_7816075(C_1227692 c_1227692) {
        Set<C_3095931> set = Sets.newHashSet();
        Village village = c_1227692.m_4126644();
        Box box = c_1227692.m_0328656();
        if (village != null) {
            List<C_3095931> list = this.f_9688929
                .world
                .getEntities(
                    C_3095931.class,
                    box == null ? this.f_9688929.getShape().expand(16.0) : box,
                    c_3095931x -> !c_3095931x.m_7319228() && C_9200083.m_9047128(c_3095931x, c_1227692)
                );
            set.addAll(list);

            for (C_3095931 c_3095931 : set) {
                c_1227692.m_1938151(c_1227692.m_3194036(), c_3095931, null, true);
            }
        }
    }

    private void m_1252932() {
        Random random = this.f_9688929.getRandom();
        BlockPos blockPos = this.f_9688929
            .world
            .getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(this.f_9688929).add(-8 + random.nextInt(16), 0, -8 + random.nextInt(16)));
        this.f_9688929.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0);
    }
}

