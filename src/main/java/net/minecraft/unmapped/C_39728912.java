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

public class C_39728912 extends C_87953623<VillagerEntity> {
    private final C_72847347<List<C_64984079>> f_48860905;
    private final C_72847347<C_64984079> f_71801923;
    private final float f_96945307;
    private final int f_61226631;
    private final int f_90353439;
    private long f_93452115;
    @Nullable
    private C_64984079 f_78756345;

    public C_39728912(C_72847347<List<C_64984079>> c_72847347, float f, int i, int j, C_72847347<C_64984079> c_728473472) {
        this.f_48860905 = c_72847347;
        this.f_96945307 = f;
        this.f_61226631 = i;
        this.f_90353439 = j;
        this.f_71801923 = c_728473472;
    }

    protected boolean m_78955052(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        Optional<List<C_64984079>> optional = villagerEntity.m_14073201().m_82945195(this.f_48860905);
        Optional<C_64984079> optional2 = villagerEntity.m_14073201().m_82945195(this.f_71801923);
        if (optional.isPresent() && optional2.isPresent()) {
            List<C_64984079> list = optional.get();
            if (!list.isEmpty()) {
                this.f_78756345 = list.get(serverWorld.getRandom().nextInt(list.size()));
                return this.f_78756345 != null
                    && Objects.equals(serverWorld.getDimension().getType(), this.f_78756345.m_23827134())
                    && optional2.get().m_98408279().m_69706092(villagerEntity.m_91583273(), this.f_90353439);
            }
        }

        return false;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(
            Pair.of(C_72847347.WALK_TARGET, C_10635490.REGISTERED),
            Pair.of(this.f_48860905, C_10635490.VALUE_PRESENT),
            Pair.of(this.f_71801923, C_10635490.VALUE_PRESENT)
        );
    }

    protected void m_17899987(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (l > this.f_93452115 && this.f_78756345 != null) {
            villagerEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(this.f_78756345.m_98408279(), this.f_96945307, this.f_61226631));
            this.f_93452115 = l + 100L;
        }
    }
}

