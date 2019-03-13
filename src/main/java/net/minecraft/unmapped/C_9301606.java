package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.registry.Registry;

public class C_9301606 extends C_2956943<VillagerEntity> {
    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_0201124, C_6869777.f_0436064));
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return villagerEntity.m_4252004().m_9965113() == C_2686800.f_1799754;
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_9000156 c_9000156 = villagerEntity.m_2916169().m_4635818(C_9625670.f_0201124).get();
        MinecraftServer minecraftServer = serverWorld.getServer();
        minecraftServer.getWorld(c_9000156.m_2762688())
            .m_4612032()
            .m_3584198(c_9000156.m_3536034())
            .ifPresent(c_4402181 -> Registry.f_6709405.stream().filter(c_2686800 -> c_2686800.m_6946054() == c_4402181).findFirst().ifPresent(c_2686800 -> {
                villagerEntity.setProfession(villagerEntity.m_4252004().m_7252422(c_2686800));
                villagerEntity.m_6054394(serverWorld);
            }));
    }
}

