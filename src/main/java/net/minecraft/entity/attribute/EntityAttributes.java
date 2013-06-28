package net.minecraft.entity.attribute;

import java.util.Collection;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.logging.LogManager;

public class EntityAttributes {
    public static final EntityAttribute GENERIC_MAX_HEALTH = new ClampedEntityAttribute("generic.maxHealth", 20.0, 0.0, Double.MAX_VALUE)
        .setName("Max Health")
        .setTracked(true);
    public static final EntityAttribute GENERIC_FOLLOW_RANGE = new ClampedEntityAttribute("generic.followRange", 32.0, 0.0, 2048.0).setName("Follow Range");
    public static final EntityAttribute GENERIC_KNOCKBACK_RESISTANCE = new ClampedEntityAttribute("generic.knockbackResistance", 0.0, 0.0, 1.0)
        .setName("Knockback Resistance");
    public static final EntityAttribute GENERIC_MOVEMENT_SPEED = new ClampedEntityAttribute("generic.movementSpeed", 0.7F, 0.0, Double.MAX_VALUE)
        .setName("Movement Speed")
        .setTracked(true);
    public static final EntityAttribute GENERIC_ATTACK_DAMAGE = new ClampedEntityAttribute("generic.attackDamage", 2.0, 0.0, Double.MAX_VALUE);

    public static NbtList toNbt(AbstractEntityAttributeContainer var0) {
        NbtList var1 = new NbtList();

        for (EntityAttributeInstance var3 : var0.values()) {
            var1.addItem(toNbt(var3));
        }

        return var1;
    }

    private static NbtCompound toNbt(EntityAttributeInstance var0) {
        NbtCompound var1 = new NbtCompound();
        EntityAttribute var2 = var0.getAttribute();
        var1.putString("Name", var2.getId());
        var1.putDouble("Base", var0.getBaseValue());
        Collection var3 = var0.getModifiers();
        if (var3 != null && !var3.isEmpty()) {
            NbtList var4 = new NbtList();

            for (AttributeModifier var6 : var3) {
                if (var6.isSerialized()) {
                    var4.addItem(toNbt(var6));
                }
            }

            var1.put("Modifiers", var4);
        }

        return var1;
    }

    private static NbtCompound toNbt(AttributeModifier var0) {
        NbtCompound var1 = new NbtCompound();
        var1.putString("Name", var0.getName());
        var1.putDouble("Amount", var0.getAmount());
        var1.putInt("Operation", var0.getOperation());
        var1.putLong("UUIDMost", var0.getId().getMostSignificantBits());
        var1.putLong("UUIDLeast", var0.getId().getLeastSignificantBits());
        return var1;
    }

    public static void method_6314(AbstractEntityAttributeContainer var0, NbtList var1, LogManager var2) {
        for (int var3 = 0; var3 < var1.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var1.getItem(var3);
            EntityAttributeInstance var5 = var0.get(var4.getString("Name"));
            if (var5 != null) {
                fromNbt(var5, var4);
            } else if (var2 != null) {
                var2.warn("Ignoring unknown attribute '" + var4.getString("Name") + "'");
            }
        }
    }

    private static void fromNbt(EntityAttributeInstance var0, NbtCompound var1) {
        var0.setBaseValue(var1.getDouble("Base"));
        if (var1.contains("Modifiers")) {
            NbtList var2 = var1.getList("Modifiers");

            for (int var3 = 0; var3 < var2.size(); var3++) {
                AttributeModifier var4 = fromNbt((NbtCompound)var2.getItem(var3));
                AttributeModifier var5 = var0.getByUuid(var4.getId());
                if (var5 != null) {
                    var0.method_6193(var5);
                }

                var0.addModifier(var4);
            }
        }
    }

    public static AttributeModifier fromNbt(NbtCompound var0) {
        UUID var1 = new UUID(var0.getLong("UUIDMost"), var0.getLong("UUIDLeast"));
        return new AttributeModifier(var1, var0.getString("Name"), var0.getDouble("Amount"), var0.getInt("Operation"));
    }
}

