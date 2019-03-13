package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_89296359 extends C_87953623<LivingEntity> {
    private final float f_78601666;
    private final float f_35267891;

    public C_89296359(float f, float g) {
        this.f_78601666 = f;
        this.f_35267891 = g;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.UNSET), Pair.of(C_72847347.LOOK_TARGET, C_10635490.SET));
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(c_51222497.m_82945195(C_72847347.LOOK_TARGET).get(), this.f_78601666, 0));
    }
}

