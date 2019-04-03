package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_2813196 extends C_2956943<VillagerEntity> {
    private final float f_5295489;

    public C_2813196(float f) {
        super(Integer.MAX_VALUE);
        this.f_5295489 = f;
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        PlayerEntity playerEntity = villagerEntity.getCustomer();
        return villagerEntity.isAlive()
            && playerEntity != null
            && !villagerEntity.isInWater()
            && !villagerEntity.damaged
            && villagerEntity.squaredDistanceTo(playerEntity) <= 16.0
            && playerEntity.menu != null;
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.m_0488171(serverWorld, villagerEntity);
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.m_8524384(villagerEntity);
    }

    protected void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_8465635();
        C_9009409<?> c_9009409 = villagerEntity.m_2916169();
        c_9009409.m_7753808(C_9625670.f_4659237);
        c_9009409.m_7753808(C_9625670.f_9913996);
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.m_8524384(villagerEntity);
    }

    @Override
    protected boolean m_7346737(long l) {
        return false;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_5419773), Pair.of(C_9625670.f_9913996, C_6869777.f_5419773));
    }

    private void m_8524384(VillagerEntity villagerEntity) {
        C_1567809 c_1567809 = new C_1567809(villagerEntity.getCustomer());
        C_9009409<?> c_9009409 = villagerEntity.m_2916169();
        c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(c_1567809, this.f_5295489, 2));
        c_9009409.m_4814735(C_9625670.f_9913996, c_1567809);
    }
}

