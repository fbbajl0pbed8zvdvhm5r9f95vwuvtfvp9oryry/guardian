package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.dimension.DimensionType;

public class C_96745917 extends C_49935367<VillagerEntity> {
    public C_96745917() {
        super(40);
    }

    protected void m_89904012(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        DimensionType dimensionType = serverWorld.getDimension().getType();
        BlockPos blockPos = new BlockPos(villagerEntity);
        List<C_64984079> list = Lists.newArrayList();
        int i = 4;

        for (int j = -4; j <= 4; j++) {
            for (int k = -2; k <= 2; k++) {
                for (int l = -4; l <= 4; l++) {
                    BlockPos blockPos2 = blockPos.add(j, k, l);
                    if (villagerEntity.m_18826860().m_90064816().m_29275362().contains(serverWorld.getBlockState(blockPos2).getBlock())) {
                        list.add(C_64984079.m_49106864(dimensionType, blockPos2));
                    }
                }
            }
        }

        C_51222497<?> c_51222497 = villagerEntity.m_14073201();
        if (!list.isEmpty()) {
            c_51222497.m_67864849(C_72847347.SECONDARY_JOB_SITE, list);
        } else {
            c_51222497.m_23697047(C_72847347.SECONDARY_JOB_SITE);
        }
    }

    @Override
    public Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.SECONDARY_JOB_SITE);
    }
}

