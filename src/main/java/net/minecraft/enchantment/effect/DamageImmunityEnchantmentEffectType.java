package net.minecraft.enchantment.effect;

import com.mojang.serialization.Codec;

public record DamageImmunityEnchantmentEffectType() {
    public static final DamageImmunityEnchantmentEffectType INSTANCE = new DamageImmunityEnchantmentEffectType();
    public static final Codec<DamageImmunityEnchantmentEffectType> CODEC = Codec.unit(() -> INSTANCE);
}

