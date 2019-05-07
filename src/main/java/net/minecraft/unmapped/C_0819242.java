package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.living.LivingEntity;

public class C_0819242<E extends LivingEntity> extends C_0985670<E> {
    public C_0819242(List<Pair<C_2956943<? super E>, Integer>> list) {
        this(ImmutableMap.of(), list);
    }

    public C_0819242(Map<C_9625670<?>, C_6869777> map, List<Pair<C_2956943<? super E>, Integer>> list) {
        super(map, ImmutableSet.of(), C_0985670.C_3436528.f_8944939, C_0985670.C_6528513.f_4927915, list);
    }
}

