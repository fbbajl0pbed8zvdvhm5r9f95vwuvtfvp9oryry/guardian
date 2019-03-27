package net.minecraft.unmapped;

import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_77361942 extends C_73431503 {
    public C_77361942(float f) {
        super(f);
    }

    protected boolean m_47098887(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        C_08779115 c_08779115 = serverWorld.m_94621343(new BlockPos(pathFinderMobEntity));
        return c_08779115 != null && c_08779115.m_96431520() && super.m_97526978(serverWorld, pathFinderMobEntity);
    }
}

