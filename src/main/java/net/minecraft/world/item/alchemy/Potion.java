package net.minecraft.world.item.alchemy;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;

public class Potion {
    @Nullable
    private final String name;
    private final ImmutableList<MobEffectInstance> effects;
    private final Holder.Reference<Potion> builtInRegistryHolder;

    public static Potion byName(String string) {
        return (Potion)BuiltInRegistries.POTION.get(ResourceLocation.tryParse(string));
    }

    public Potion(MobEffectInstance... mobEffectInstances) {
        this((String)null, mobEffectInstances);
    }

    public Potion(@Nullable String string, MobEffectInstance... mobEffectInstances) {
        this.builtInRegistryHolder = BuiltInRegistries.POTION.createIntrusiveHolder(this);
        this.name = string;
        this.effects = ImmutableList.copyOf((Object[])mobEffectInstances);
    }

    public String getName(String string) {
        return string + (this.name == null ? BuiltInRegistries.POTION.getKey(this).getPath() : this.name);
    }

    public List<MobEffectInstance> getEffects() {
        return this.effects;
    }

    public boolean hasInstantEffects() {
        if (!this.effects.isEmpty()) {
            UnmodifiableIterator var1 = this.effects.iterator();

            while(var1.hasNext()) {
                MobEffectInstance mobEffectInstance = (MobEffectInstance)var1.next();
                if (mobEffectInstance.getEffect().isInstantenous()) {
                    return true;
                }
            }
        }

        return false;
    }

    /** @deprecated */
    @Deprecated
    public Holder.Reference<Potion> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }
}

