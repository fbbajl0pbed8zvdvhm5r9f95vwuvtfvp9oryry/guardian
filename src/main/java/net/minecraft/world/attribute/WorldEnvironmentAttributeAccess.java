package net.minecraft.world.attribute;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.dimension.DimensionType;
import org.jspecify.annotations.Nullable;

public class WorldEnvironmentAttributeAccess implements EnvironmentAttributeAccess {
    private final EnvironmentAttributeMap dimensionAttributes;
    private final BiomeAccess biomeAccess;
    private final Set<EnvironmentAttribute<?>> biomeModifiedAttributes;

    public WorldEnvironmentAttributeAccess(RegistryEntry<DimensionType> dimensionType, DynamicRegistryManager dynamicRegistryManager, BiomeAccess biomeAccess) {
        this.dimensionAttributes = dimensionType.value().attributes();
        this.biomeAccess = biomeAccess;
        this.biomeModifiedAttributes = dynamicRegistryManager.getOrThrow(RegistryKeys.BIOME)
            .streamEntries()
            .flatMap(e -> e.value().getEnvironmentAttributes().keySet().stream())
            .collect(Collectors.toCollection(ReferenceOpenHashSet::new));
    }

    @Override
    public <Value> Value getAttributeValue(EnvironmentAttribute<Value> attribute) {
        if (SharedConstants.isDevelopment && attribute.isPositional()) {
            throw new IllegalArgumentException("Position must always be provided for positional attribute " + attribute);
        } else {
            return this.getDimensionAttributeValue(attribute);
        }
    }

    @Override
    public <Value> Value getAttributeValue(EnvironmentAttribute<Value> attribute, Vec3d pos, @Nullable WeightedAttributeList pool) {
        return this.biomeModifiedAttributes.contains(attribute)
            ? this.getPositionalAttributeValue(attribute, pos, pool)
            : this.getDimensionAttributeValue(attribute);
    }

    private <Value> Value getPositionalAttributeValue(EnvironmentAttribute<Value> attribute, Vec3d pos, @Nullable WeightedAttributeList pool) {
        Value object = attribute.getDefaultValue();
        object = this.getDimensionAttributeValue(attribute, object);
        object = this.getInternal(attribute, pos, pool, object);
        return attribute.clamp(object);
    }

    private <Value> Value getDimensionAttributeValue(EnvironmentAttribute<Value> attribute) {
        Value object = attribute.getDefaultValue();
        object = this.getDimensionAttributeValue(attribute, object);
        return attribute.clamp(object);
    }

    private <Value> Value getDimensionAttributeValue(EnvironmentAttribute<Value> attribute, Value defaultValue) {
        return this.dimensionAttributes.apply(attribute, defaultValue);
    }

    private <Value> Value getInternal(EnvironmentAttribute<Value> attribute, Vec3d pos, @Nullable WeightedAttributeList pool, Value defaultValue) {
        if (pool != null && attribute.isInterpolated()) {
            return pool.interpolate(attribute, defaultValue);
        }

        RegistryEntry<Biome> registryEntry = this.biomeAccess.getBiomeForNoiseGen(pos.x, pos.y, pos.z);
        return registryEntry.value().getEnvironmentAttributes().apply(attribute, defaultValue);
    }
}

