package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;

public class C_32166921 extends C_87953623<VillagerEntity> {
    private final float f_48685891;
    private final int f_25870313;

    public C_32166921(float f, int i) {
        super(ImmutableMap.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT));
        this.f_48685891 = f;
        this.f_25870313 = i;
    }

    protected boolean m_48555867(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return !serverWorld.m_26091050(new BlockPos(villagerEntity));
    }

    protected void m_23739233(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_94545702 c_94545702 = serverWorld.m_57890485();
        int i = c_94545702.m_31903998(SectionPos.of(new BlockPos(villagerEntity)));
        Vec3d vec3d = null;

        for (int j = 0; j < 5; j++) {
            Vec3d vec3d2 = TargetFinder.m_98601697(villagerEntity, 15, 7, blockPos -> -serverWorld.m_33207607(SectionPos.of(blockPos)));
            if (vec3d2 != null) {
                int k = c_94545702.m_31903998(SectionPos.of(new BlockPos(vec3d2)));
                if (k < i) {
                    vec3d = vec3d2;
                    break;
                }

                if (k == i) {
                    vec3d = vec3d2;
                }
            }
        }

        if (vec3d != null) {
            villagerEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(vec3d, this.f_48685891, this.f_25870313));
        }
    }
}

