package net.minecraft.world.level.levelgen.structure.pools.alias;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;

public class PoolAliasBindings {
    public static Codec<? extends PoolAliasBinding> bootstrap(Registry<Codec<? extends PoolAliasBinding>> registry) {
        Registry.register(registry, (String)"random", Random.CODEC);
        Registry.register(registry, (String)"random_group", RandomGroup.CODEC);
        return (Codec)Registry.register(registry, (String)"direct", Direct.CODEC);
    }
}

