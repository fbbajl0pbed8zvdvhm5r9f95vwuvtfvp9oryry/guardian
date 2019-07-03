package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_8240015 extends C_2956943<VillagerEntity> {
    private List<ItemEntity> f_6977374 = new ArrayList<>();

    public C_8240015() {
        super(ImmutableMap.of(C_9625670.f_9913996, C_6869777.f_9124570, C_9625670.f_4659237, C_6869777.f_9124570));
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        this.f_6977374 = serverWorld.m_8025410(ItemEntity.class, villagerEntity.getShape().grown(4.0, 2.0, 4.0));
        return !this.f_6977374.isEmpty();
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        ItemEntity itemEntity = this.f_6977374.get(serverWorld.random.nextInt(this.f_6977374.size()));
        if (villagerEntity.m_8443290(itemEntity.getItem().getItem())) {
            Vec3d vec3d = itemEntity.m_1784731();
            villagerEntity.m_2916169().m_4814735(C_9625670.f_9913996, new C_9284621(new BlockPos(vec3d)));
            villagerEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(vec3d, 0.5F, 0));
        }
    }
}

