package net.minecraft.world.attribute;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class EnvironmentAttributeSystem implements EnvironmentAttributeReader {
    private final EnvironmentAttributeMap dimensionAttributes;
    private final BiomeManager biomeManager;
    private final Set<EnvironmentAttribute<?>> attributesProvidedByBiomes;

    public EnvironmentAttributeSystem(Holder<DimensionType> holder, RegistryAccess registryAccess, BiomeManager biomeManager) {
        this.dimensionAttributes = holder.value().attributes();
        this.biomeManager = biomeManager;
        this.attributesProvidedByBiomes = registryAccess.lookupOrThrow(Registries.BIOME)
            .listElements()
            .flatMap(reference -> reference.value().getAttributes().keySet().stream())
            .collect(Collectors.toCollection(ReferenceOpenHashSet::new));
    }

    @Override
    public <Value> Value getDimensionValue(EnvironmentAttribute<Value> environmentAttribute) {
        if (SharedConstants.IS_RUNNING_IN_IDE && environmentAttribute.isPositional()) {
            throw new IllegalArgumentException("Position must always be provided for positional attribute " + environmentAttribute);
        } else {
            return this.getNotPositionalValue(environmentAttribute);
        }
    }

    @Override
    public <Value> Value getValue(
        EnvironmentAttribute<Value> environmentAttribute, Vec3 vec3, @Nullable SpatialAttributeInterpolator spatialAttributeInterpolator
    ) {
        return this.attributesProvidedByBiomes.contains(environmentAttribute)
            ? this.getPositionalValue(environmentAttribute, vec3, spatialAttributeInterpolator)
            : this.getNotPositionalValue(environmentAttribute);
    }

    private <Value> Value getPositionalValue(
        EnvironmentAttribute<Value> environmentAttribute, Vec3 vec3, @Nullable SpatialAttributeInterpolator spatialAttributeInterpolator
    ) {
        Value object = environmentAttribute.defaultValue();
        object = this.applyDimensionLayer(environmentAttribute, object);
        object = this.applyBiomeLayer(environmentAttribute, vec3, spatialAttributeInterpolator, object);
        return environmentAttribute.sanitizeValue(object);
    }

    private <Value> Value getNotPositionalValue(EnvironmentAttribute<Value> environmentAttribute) {
        Value object = environmentAttribute.defaultValue();
        object = this.applyDimensionLayer(environmentAttribute, object);
        return environmentAttribute.sanitizeValue(object);
    }

    private <Value> Value applyDimensionLayer(EnvironmentAttribute<Value> environmentAttribute, Value object) {
        return this.dimensionAttributes.applyModifier(environmentAttribute, object);
    }

    private <Value> Value applyBiomeLayer(
        EnvironmentAttribute<Value> environmentAttribute, Vec3 vec3, @Nullable SpatialAttributeInterpolator spatialAttributeInterpolator, Value object
    ) {
        if (spatialAttributeInterpolator != null && environmentAttribute.isSpatiallyInterpolated()) {
            return spatialAttributeInterpolator.applyAttributeLayer(environmentAttribute, object);
        }

        Holder<Biome> holder = this.biomeManager.getNoiseBiomeAtPosition(vec3.x, vec3.y, vec3.z);
        return holder.value().getAttributes().applyModifier(environmentAttribute, object);
    }
}

