package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_89296359 extends C_87953623<LivingEntity> {
    private final float f_78601666;
    private final int f_99559369;

    public C_89296359(float f, int i) {
        this.f_78601666 = f;
        this.f_99559369 = i;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT), Pair.of(C_72847347.LOOK_TARGET, C_10635490.VALUE_PRESENT));
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        C_85554347 c_85554347 = c_51222497.m_55745361(C_72847347.LOOK_TARGET).get();
        c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(c_85554347, this.f_78601666, this.f_99559369));
    }
}

