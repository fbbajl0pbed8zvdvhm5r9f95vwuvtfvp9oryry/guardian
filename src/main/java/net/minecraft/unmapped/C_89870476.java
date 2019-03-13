package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_89870476 extends C_87953623<LivingEntity> {
    private final C_72847347<C_64984079> f_51917923;
    private final float f_90319153;
    private final int f_34077609;
    private final int f_08694372;

    public C_89870476(C_72847347<C_64984079> c_72847347, float f, int i, int j) {
        this.f_51917923 = c_72847347;
        this.f_90319153 = f;
        this.f_34077609 = i;
        this.f_08694372 = j;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.UNSET), Pair.of(this.f_51917923, C_10635490.SET));
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        MinecraftServer minecraftServer = serverWorld.getServer();
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_82945195(this.f_51917923).ifPresent(c_64984079 -> {
            boolean bl;
            if (!Objects.equals(c_64984079.m_23827134(), serverWorld.getDimension().getType())) {
                bl = true;
            } else {
                int i = c_64984079.m_98408279().m_48374946(new BlockPos(livingEntity));
                bl = i >= this.f_08694372;
            }

            if (bl) {
                minecraftServer.getWorld(c_64984079.m_23827134()).m_57890485().m_06617955(c_64984079.m_98408279());
                c_51222497.m_23697047(this.f_51917923);
            } else {
                c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(c_64984079.m_98408279(), this.f_90319153, this.f_34077609));
            }
        });
    }
}

