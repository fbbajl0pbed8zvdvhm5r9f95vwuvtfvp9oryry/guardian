package net.minecraft.entity;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Util;
import net.minecraft.util.dynamic.Codecs;

public record EquipmentDropChances(Map<EquipmentSlot, Float> byEquipment) {
    public static final float DEFAULT_CHANCE = 0.085F;
    public static final float UNHARMED_DROP_THRESHOLD = 1.0F;
    public static final int GUARANTEED_DROP_CHANCE = 2;
    public static final EquipmentDropChances DEFAULT = new EquipmentDropChances(Util.mapEnum(EquipmentSlot.class, slot -> 0.085F));
    public static final Codec<EquipmentDropChances> CODEC = Codec.unboundedMap(EquipmentSlot.CODEC, Codecs.NON_NEGATIVE_FLOAT)
        .xmap(EquipmentDropChances::fillDefaultChances, EquipmentDropChances::removeDefaultChances)
        .xmap(EquipmentDropChances::new, EquipmentDropChances::byEquipment);

    private static Map<EquipmentSlot, Float> removeDefaultChances(Map<EquipmentSlot, Float> byEquipment) {
        Map<EquipmentSlot, Float> map = new HashMap<>(byEquipment);
        map.values().removeIf(chance -> chance == 0.085F);
        return map;
    }

    private static Map<EquipmentSlot, Float> fillDefaultChances(Map<EquipmentSlot, Float> byEquipment) {
        return Util.mapEnum(EquipmentSlot.class, slot -> byEquipment.getOrDefault(slot, 0.085F));
    }

    public EquipmentDropChances setGuaranteed(EquipmentSlot slot) {
        return this.setChance(slot, 2.0F);
    }

    public EquipmentDropChances setChance(EquipmentSlot slot, float chance) {
        if (chance < 0.0F) {
            throw new IllegalArgumentException("Tried to set invalid equipment chance " + chance + " for " + slot);
        } else {
            return this.get(slot) == chance
                ? this
                : new EquipmentDropChances(Util.mapEnum(EquipmentSlot.class, slotx -> slotx == slot ? chance : this.get(slotx)));
        }
    }

    public float get(EquipmentSlot slot) {
        return this.byEquipment.getOrDefault(slot, 0.085F);
    }

    public boolean dropsUnharmed(EquipmentSlot slot) {
        return this.get(slot) > 1.0F;
    }
}

