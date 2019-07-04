package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;

public class C_6833599 extends C_2956943<VillagerEntity> {
    private final float f_7281996;
    private final int f_3811159;

    public C_6833599(float f, int i) {
        super(ImmutableMap.of(C_9625670.f_4659237, C_6869777.f_9124570));
        this.f_7281996 = f;
        this.f_3811159 = i;
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return !serverWorld.m_9130187(new BlockPos(villagerEntity));
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_6863048 c_6863048 = serverWorld.m_4612032();
        int i = c_6863048.m_2247199(SectionPos.of(new BlockPos(villagerEntity)));
        Vec3d vec3d = null;

        for (int j = 0; j < 5; j++) {
            Vec3d vec3d2 = TargetFinder.m_6111688(villagerEntity, 15, 7, blockPos -> -serverWorld.m_9585678(SectionPos.of(blockPos)));
            if (vec3d2 != null) {
                int k = c_6863048.m_2247199(SectionPos.of(new BlockPos(vec3d2)));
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
            villagerEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(vec3d, this.f_7281996, this.f_3811159));
        }
    }
}

