package net.minecraft.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.DimensionType;

public interface RegistryAccess {
    @Environment(EnvType.CLIENT)
    Registry<DimensionType> dimensionTypes();

    @Environment(EnvType.CLIENT)
    static RegistryHolder builtin() {
        return DimensionType.registerBuiltin(new RegistryHolder());
    }

    public static final class RegistryHolder implements RegistryAccess {
        public static final Codec<RegistryHolder> CODEC;
        private final MappedRegistry<DimensionType> dimensionTypes;

        public RegistryHolder() {
            this(new MappedRegistry(Registry.DIMENSION_TYPE_REGISTRY, Lifecycle.experimental()));
        }

        private RegistryHolder(MappedRegistry<DimensionType> mappedRegistry) {
            this.dimensionTypes = mappedRegistry;
        }

        public void registerDimension(ResourceKey<DimensionType> resourceKey, DimensionType dimensionType) {
            this.dimensionTypes.register(resourceKey, dimensionType);
        }

        @Environment(EnvType.CLIENT)
        public Registry<DimensionType> dimensionTypes() {
            return this.dimensionTypes;
        }

        static {
            CODEC = MappedRegistry.codec(Registry.DIMENSION_TYPE_REGISTRY, Lifecycle.experimental(), DimensionType.CODEC).xmap(RegistryHolder::new, (registryHolder) -> {
                return registryHolder.dimensionTypes;
            }).fieldOf("dimension").codec();
        }
    }
}

