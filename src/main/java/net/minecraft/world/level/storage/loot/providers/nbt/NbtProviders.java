package net.minecraft.world.level.storage.loot.providers.nbt;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

public class NbtProviders {
    private static final Codec<NbtProvider> TYPED_CODEC;
    public static final Codec<NbtProvider> CODEC;
    public static final LootNbtProviderType STORAGE;
    public static final LootNbtProviderType CONTEXT;

    private static LootNbtProviderType register(String string, Codec<? extends NbtProvider> codec) {
        return (LootNbtProviderType)Registry.register(BuiltInRegistries.LOOT_NBT_PROVIDER_TYPE, (ResourceLocation)(new ResourceLocation(string)), new LootNbtProviderType(codec));
    }

    static {
        TYPED_CODEC = BuiltInRegistries.LOOT_NBT_PROVIDER_TYPE.byNameCodec().dispatch(NbtProvider::getType, LootNbtProviderType::codec);
        CODEC = ExtraCodecs.lazyInitializedCodec(() -> {
            return Codec.either(ContextNbtProvider.INLINE_CODEC, TYPED_CODEC).xmap((either) -> {
                return (NbtProvider)either.map(Function.identity(), Function.identity());
            }, (nbtProvider) -> {
                Either var10000;
                if (nbtProvider instanceof ContextNbtProvider contextNbtProvider) {
                    var10000 = Either.left(contextNbtProvider);
                } else {
                    var10000 = Either.right(nbtProvider);
                }

                return var10000;
            });
        });
        STORAGE = register("storage", StorageNbtProvider.CODEC);
        CONTEXT = register("context", ContextNbtProvider.CODEC);
    }
}

