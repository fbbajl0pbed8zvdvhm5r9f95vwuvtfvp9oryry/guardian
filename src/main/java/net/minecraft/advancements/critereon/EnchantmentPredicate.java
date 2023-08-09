package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.enchantment.Enchantment;

public record EnchantmentPredicate(Optional<Holder<Enchantment>> enchantment, MinMaxBounds.Ints level) {
    public static final Codec<EnchantmentPredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(BuiltInRegistries.ENCHANTMENT.holderByNameCodec(), "enchantment").forGetter(EnchantmentPredicate::enchantment), ExtraCodecs.strictOptionalField(MinMaxBounds.Ints.CODEC, "levels", MinMaxBounds.Ints.ANY).forGetter(EnchantmentPredicate::level)).apply(instance, (BiFunction)(EnchantmentPredicate::new));
    });

    public EnchantmentPredicate(Enchantment enchantment, MinMaxBounds.Ints ints) {
        this(Optional.of(enchantment.builtInRegistryHolder()), ints);
    }

    public EnchantmentPredicate(Optional<Holder<Enchantment>> optional, MinMaxBounds.Ints ints) {
        this.enchantment = optional;
        this.level = ints;
    }

    public boolean containedIn(Map<Enchantment, Integer> map) {
        if (this.enchantment.isPresent()) {
            Enchantment enchantment = (Enchantment)((Holder)this.enchantment.get()).value();
            if (!map.containsKey(enchantment)) {
                return false;
            }

            int i = (Integer)map.get(enchantment);
            if (this.level != MinMaxBounds.Ints.ANY && !this.level.matches(i)) {
                return false;
            }
        } else if (this.level != MinMaxBounds.Ints.ANY) {
            Iterator var4 = map.values().iterator();

            Integer integer;
            do {
                if (!var4.hasNext()) {
                    return false;
                }

                integer = (Integer)var4.next();
            } while(!this.level.matches(integer));

            return true;
        }

        return true;
    }

    public Optional<Holder<Enchantment>> enchantment() {
        return this.enchantment;
    }

    public MinMaxBounds.Ints level() {
        return this.level;
    }
}

