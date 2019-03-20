package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.registry.Registry;

public class C_24973314 extends C_87953623<VillagerEntity> {
    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.JOB_SITE, C_10635490.VALUE_PRESENT));
    }

    protected boolean m_30913235(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return villagerEntity.m_18826860().m_90064816() == C_12106340.NONE;
    }

    protected void m_52956427(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_64984079 c_64984079 = villagerEntity.m_14073201().m_55745361(C_72847347.JOB_SITE).get();
        MinecraftServer minecraftServer = serverWorld.getServer();
        minecraftServer.getWorld(c_64984079.m_23827134())
            .m_57890485()
            .m_45447779(c_64984079.m_98408279())
            .ifPresent(
                c_99937716 -> Registry.f_54084131.stream().filter(c_12106340 -> c_12106340.m_64651906() == c_99937716).findFirst().ifPresent(c_12106340 -> {
                    villagerEntity.setProfession(villagerEntity.m_18826860().m_68879866(c_12106340));
                    villagerEntity.m_81978877(serverWorld);
                })
            );
    }
}

