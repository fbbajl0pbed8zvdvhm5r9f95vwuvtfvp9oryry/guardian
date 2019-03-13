package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

public class C_81686750 extends C_87953623<LivingEntity> {
    private final C_72847347<C_64984079> f_18426209;
    private final Predicate<C_99937716> f_23144430;

    public C_81686750(C_99937716 c_99937716, C_72847347<C_64984079> c_72847347) {
        this.f_23144430 = c_99937716.m_07288650();
        this.f_18426209 = c_72847347;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(this.f_18426209, C_10635490.SET));
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_64984079 c_64984079 = livingEntity.m_14073201().m_82945195(this.f_18426209).get();
        return Objects.equals(serverWorld.getDimension().getType(), c_64984079.m_23827134())
            && livingEntity.getSquaredDistanceTo(c_64984079.m_98408279()) <= 9.0;
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        MinecraftServer minecraftServer = serverWorld.getServer();
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        C_64984079 c_64984079 = c_51222497.m_82945195(this.f_18426209).get();
        if (!minecraftServer.getWorld(c_64984079.m_23827134()).m_57890485().m_11438261(c_64984079.m_98408279(), this.f_23144430)) {
            c_51222497.m_23697047(this.f_18426209);
        }
    }
}

