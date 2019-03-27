package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;

public class C_24374794<E extends LivingEntity> extends C_07149230<E> {
    public C_24374794(List<Pair<C_87953623<? super E>, Integer>> list) {
        this(ImmutableSet.of(), list);
    }

    public C_24374794(Set<Pair<C_72847347<?>, C_10635490>> set, List<Pair<C_87953623<? super E>, Integer>> list) {
        super(set, ImmutableSet.of(), C_07149230.C_61213305.SHUFFLED, C_07149230.C_49069379.RUN_ONE, list);
    }
}

