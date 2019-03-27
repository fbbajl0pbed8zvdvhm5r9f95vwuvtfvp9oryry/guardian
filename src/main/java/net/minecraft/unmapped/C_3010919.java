package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_3010919 extends C_2956943<LivingEntity> {
    private final float f_3572528;
    private final int f_7668759;
    private final int f_4151159;
    private final boolean f_2168228;
    private BlockPos f_6704544;
    private Optional<BlockPos> f_9153912 = Optional.empty();

    public C_3010919(int i, float f, int j, boolean bl) {
        this.f_7668759 = i;
        this.f_3572528 = f;
        this.f_4151159 = j;
        this.f_2168228 = bl;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_9124570), Pair.of(C_9625670.f_7187062, C_6869777.f_5419773));
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        Optional<BlockPos> optional = serverWorld.m_4612032()
            .m_0509194(
                c_4402181 -> c_4402181 == C_4402181.f_5473632, Objects::nonNull, new BlockPos(livingEntity), this.f_4151159 + 1, C_6863048.C_8566788.f_1782613
            );
        if (optional.isPresent() && optional.get().m_6350174(livingEntity.m_1784731(), this.f_4151159)) {
            this.f_9153912 = optional;
        } else {
            this.f_9153912 = Optional.empty();
        }

        return true;
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        Optional<BlockPos> optional = this.f_9153912;
        if (!optional.isPresent()) {
            optional = serverWorld.m_4612032()
                .m_2937799(
                    c_4402181 -> c_4402181 == C_4402181.f_5473632,
                    this::m_4784688,
                    C_6863048.C_8566788.f_1782613,
                    new BlockPos(livingEntity),
                    this.f_7668759,
                    livingEntity.getRandom()
                );
            if (!optional.isPresent()) {
                Optional<C_9000156> optional2 = c_9009409.m_5688486(C_9625670.f_7187062);
                if (optional2.isPresent()) {
                    optional = Optional.of(optional2.get().m_3536034());
                }
            }
        }

        if (optional.isPresent()) {
            BlockPos blockPos = optional.get();
            this.f_6704544 = blockPos;
            c_9009409.m_7753808(C_9625670.f_7398453);
            c_9009409.m_7753808(C_9625670.f_9913996);
            c_9009409.m_7753808(C_9625670.f_8181158);
            c_9009409.m_7753808(C_9625670.f_6235287);
            c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(blockPos, this.f_3572528, this.f_4151159));
        } else {
            c_9009409.m_1050966(C_2900586.f_5347650);
        }
    }

    private boolean m_4784688(BlockPos blockPos) {
        return this.f_2168228 && !Objects.equals(blockPos, this.f_6704544);
    }
}

