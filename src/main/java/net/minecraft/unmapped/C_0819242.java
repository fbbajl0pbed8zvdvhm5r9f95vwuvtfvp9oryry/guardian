package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;

public class C_0819242<E extends LivingEntity> extends C_0985670<E> {
    public C_0819242(List<Pair<C_2956943<? super E>, Integer>> list) {
        this(ImmutableSet.of(), list);
    }

    public C_0819242(Set<Pair<C_9625670<?>, C_6869777>> set, List<Pair<C_2956943<? super E>, Integer>> list) {
        super(set, ImmutableSet.of(), C_0985670.C_3436528.f_8944939, C_0985670.C_6528513.f_4927915, list);
    }
}

