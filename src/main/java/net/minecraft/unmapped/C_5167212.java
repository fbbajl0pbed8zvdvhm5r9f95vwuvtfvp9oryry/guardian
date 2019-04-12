package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_5167212 extends C_2956943<VillagerEntity> {
    private final C_9625670<List<C_9000156>> f_4369709;
    private final C_9625670<C_9000156> f_9586977;
    private final float f_3852670;
    private final int f_1126767;
    private final int f_1057197;
    private long f_6574523;
    @Nullable
    private C_9000156 f_4428429;

    public C_5167212(C_9625670<List<C_9000156>> c_9625670, float f, int i, int j, C_9625670<C_9000156> c_96256702) {
        this.f_4369709 = c_9625670;
        this.f_3852670 = f;
        this.f_1126767 = i;
        this.f_1057197 = j;
        this.f_9586977 = c_96256702;
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        Optional<List<C_9000156>> optional = villagerEntity.m_2916169().m_4635818(this.f_4369709);
        Optional<C_9000156> optional2 = villagerEntity.m_2916169().m_4635818(this.f_9586977);
        if (optional.isPresent() && optional2.isPresent()) {
            List<C_9000156> list = optional.get();
            if (!list.isEmpty()) {
                this.f_4428429 = list.get(serverWorld.getRandom().nextInt(list.size()));
                return this.f_4428429 != null
                    && Objects.equals(serverWorld.getDimension().getType(), this.f_4428429.m_2762688())
                    && optional2.get().m_3536034().m_6350174(villagerEntity.m_1784731(), this.f_1057197);
            }
        }

        return false;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(
            Pair.of(C_9625670.f_4659237, C_6869777.f_5419773), Pair.of(this.f_4369709, C_6869777.f_0436064), Pair.of(this.f_9586977, C_6869777.f_0436064)
        );
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (l > this.f_6574523 && this.f_4428429 != null) {
            villagerEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(this.f_4428429.m_3536034(), this.f_3852670, this.f_1126767));
            this.f_6574523 = l + 100L;
        }
    }
}

