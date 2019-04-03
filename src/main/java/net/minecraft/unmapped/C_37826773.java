package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_37826773 extends C_87953623<VillagerEntity> {
    private final float f_22795481;

    public C_37826773(float f) {
        super(Integer.MAX_VALUE);
        this.f_22795481 = f;
    }

    protected boolean m_98475871(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        PlayerEntity playerEntity = villagerEntity.getCustomer();
        return villagerEntity.isAlive()
            && playerEntity != null
            && !villagerEntity.isInWater()
            && !villagerEntity.damaged
            && villagerEntity.squaredDistanceTo(playerEntity) <= 16.0
            && playerEntity.menu != null;
    }

    protected boolean m_21677678(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.m_98475871(serverWorld, villagerEntity);
    }

    protected void m_26360659(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.m_64259599(villagerEntity);
    }

    protected void m_35645293(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_29193269();
        C_51222497<?> c_51222497 = villagerEntity.m_14073201();
        c_51222497.m_23697047(C_72847347.WALK_TARGET);
        c_51222497.m_23697047(C_72847347.LOOK_TARGET);
    }

    protected void m_03462800(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.m_64259599(villagerEntity);
    }

    @Override
    protected boolean m_34518382(long l) {
        return false;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.REGISTERED), Pair.of(C_72847347.LOOK_TARGET, C_10635490.REGISTERED));
    }

    private void m_64259599(VillagerEntity villagerEntity) {
        C_12775526 c_12775526 = new C_12775526(villagerEntity.getCustomer());
        C_51222497<?> c_51222497 = villagerEntity.m_14073201();
        c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(c_12775526, this.f_22795481, 2));
        c_51222497.m_67864849(C_72847347.LOOK_TARGET, c_12775526);
    }
}

