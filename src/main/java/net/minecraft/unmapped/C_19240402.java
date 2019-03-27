package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_19240402 extends C_87953623<LivingEntity> {
    private final float f_98916328;
    private final int f_02278279;
    private final int f_48814489;
    private final boolean f_14358390;
    private BlockPos f_83145264;
    private Optional<BlockPos> f_73302353 = Optional.empty();

    public C_19240402(int i, float f, int j, boolean bl) {
        this.f_02278279 = i;
        this.f_98916328 = f;
        this.f_48814489 = j;
        this.f_14358390 = bl;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT), Pair.of(C_72847347.HOME, C_10635490.REGISTERED));
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        Optional<BlockPos> optional = serverWorld.m_57890485()
            .m_72717661(
                c_99937716 -> c_99937716 == C_99937716.HOME, Objects::nonNull, new BlockPos(livingEntity), this.f_48814489 + 1, C_94545702.C_69834923.ANY
            );
        if (optional.isPresent() && optional.get().m_69706092(livingEntity.m_91583273(), this.f_48814489)) {
            this.f_73302353 = optional;
        } else {
            this.f_73302353 = Optional.empty();
        }

        return true;
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        Optional<BlockPos> optional = this.f_73302353;
        if (!optional.isPresent()) {
            optional = serverWorld.m_57890485()
                .m_60215660(
                    c_99937716 -> c_99937716 == C_99937716.HOME,
                    this::m_58240000,
                    C_94545702.C_69834923.ANY,
                    new BlockPos(livingEntity),
                    this.f_02278279,
                    livingEntity.getRandom()
                );
            if (!optional.isPresent()) {
                Optional<C_64984079> optional2 = c_51222497.m_55745361(C_72847347.HOME);
                if (optional2.isPresent()) {
                    optional = Optional.of(optional2.get().m_98408279());
                }
            }
        }

        if (optional.isPresent()) {
            BlockPos blockPos = optional.get();
            this.f_83145264 = blockPos;
            c_51222497.m_23697047(C_72847347.PATH);
            c_51222497.m_23697047(C_72847347.LOOK_TARGET);
            c_51222497.m_23697047(C_72847347.BREED_TARGET);
            c_51222497.m_23697047(C_72847347.INTERACTION_TARGET);
            c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(blockPos, this.f_98916328, this.f_48814489));
        } else {
            c_51222497.m_21673066(C_39532271.PANIC);
        }
    }

    private boolean m_58240000(BlockPos blockPos) {
        return this.f_14358390 && !Objects.equals(blockPos, this.f_83145264);
    }
}

