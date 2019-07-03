package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_21432200 extends C_87953623<VillagerEntity> {
    private List<ItemEntity> f_30024327 = new ArrayList<>();

    public C_21432200() {
        super(ImmutableMap.of(C_72847347.LOOK_TARGET, C_10635490.VALUE_ABSENT, C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT));
    }

    protected boolean m_36217917(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        this.f_30024327 = serverWorld.m_64906942(ItemEntity.class, villagerEntity.getShape().grown(4.0, 2.0, 4.0));
        return !this.f_30024327.isEmpty();
    }

    protected void m_68812442(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        ItemEntity itemEntity = this.f_30024327.get(serverWorld.random.nextInt(this.f_30024327.size()));
        if (villagerEntity.m_69471694(itemEntity.getItem().getItem())) {
            Vec3d vec3d = itemEntity.m_91583273();
            villagerEntity.m_14073201().m_67864849(C_72847347.LOOK_TARGET, new C_86404415(new BlockPos(vec3d)));
            villagerEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(vec3d, 0.5F, 0));
        }
    }
}

