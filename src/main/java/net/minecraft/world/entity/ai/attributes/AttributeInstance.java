package net.minecraft.world.entity.ai.attributes;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface AttributeInstance {
    Attribute getAttribute();

    double getBaseValue();

    void setBaseValue(double var1);

    Set<AttributeModifier> getModifiers(AttributeModifier.Operation var1);

    Set<AttributeModifier> getModifiers();

    boolean hasModifier(AttributeModifier var1);

    @Nullable
    AttributeModifier getModifier(UUID var1);

    void addModifier(AttributeModifier var1);

    void removeModifier(AttributeModifier var1);

    void removeModifier(UUID var1);

    @Environment(EnvType.CLIENT)
    void removeModifiers();

    double getValue();

    @Environment(EnvType.CLIENT)
    default void copyFrom(AttributeInstance attributeInstance) {
        this.setBaseValue(attributeInstance.getBaseValue());
        Set<AttributeModifier> set = attributeInstance.getModifiers();
        Set<AttributeModifier> set2 = this.getModifiers();
        ImmutableSet<AttributeModifier> immutableSet = ImmutableSet.copyOf((Collection)Sets.difference(set, set2));
        ImmutableSet<AttributeModifier> immutableSet2 = ImmutableSet.copyOf((Collection)Sets.difference(set2, set));
        immutableSet.forEach(this::addModifier);
        immutableSet2.forEach(this::removeModifier);
    }
}

