package net.minecraft.potion;

import com.google.common.collect.ImmutableList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class Potion {
    private final String name;
    private final ImmutableList<StatusEffectInstance> effects;

    public static Potion get(String string) {
        return Registry.POTION.getOrDefault(Identifier.parse(string));
    }

    public Potion(StatusEffectInstance... statusEffectInstances) {
        this(null, statusEffectInstances);
    }

    public Potion(@Nullable String string, StatusEffectInstance... statusEffectInstances) {
        this.name = string;
        this.effects = ImmutableList.copyOf(statusEffectInstances);
    }

    public String getName(String string) {
        return string + (this.name == null ? Registry.POTION.getKey(this).getPath() : this.name);
    }

    public List<StatusEffectInstance> getEffects() {
        return this.effects;
    }

    public boolean hasInstantEffects() {
        if (!this.effects.isEmpty()) {
            for (StatusEffectInstance statusEffectInstance : this.effects) {
                if (statusEffectInstance.getEffect().isInstant()) {
                    return true;
                }
            }
        }

        return false;
    }
}

