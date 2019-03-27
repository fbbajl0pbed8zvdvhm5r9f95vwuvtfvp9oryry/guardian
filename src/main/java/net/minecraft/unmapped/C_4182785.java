package net.minecraft.unmapped;

import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_4182785 extends C_8549158 {
    public C_4182785(float f) {
        super(f);
    }

    protected boolean m_0488171(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        C_1227692 c_1227692 = serverWorld.m_9692470(new BlockPos(pathFinderMobEntity));
        return c_1227692 != null && c_1227692.m_4752282() && super.m_0488171(serverWorld, pathFinderMobEntity);
    }
}

