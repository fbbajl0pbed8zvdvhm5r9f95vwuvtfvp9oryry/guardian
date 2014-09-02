package net.minecraft.entity.attribute;

import java.util.Collection;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityAttributes {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final EntityAttribute GENERIC_MAX_HEALTH = new ClampedEntityAttribute(null, "generic.maxHealth", 20.0, 0.0, Double.MAX_VALUE)
        .setName("Max Health")
        .setTracked(true);
    public static final EntityAttribute GENERIC_FOLLOW_RANGE = new ClampedEntityAttribute(null, "generic.followRange", 32.0, 0.0, 2048.0)
        .setName("Follow Range");
    public static final EntityAttribute GENERIC_KNOCKBACK_RESISTANCE = new ClampedEntityAttribute(null, "generic.knockbackResistance", 0.0, 0.0, 1.0)
        .setName("Knockback Resistance");
    public static final EntityAttribute GENERIC_MOVEMENT_SPEED = new ClampedEntityAttribute(null, "generic.movementSpeed", 0.7F, 0.0, Double.MAX_VALUE)
        .setName("Movement Speed")
        .setTracked(true);
    public static final EntityAttribute GENERIC_ATTACK_DAMAGE = new ClampedEntityAttribute(null, "generic.attackDamage", 2.0, 0.0, Double.MAX_VALUE);

    public static NbtList toNbt(AbstractEntityAttributeContainer var0) {
        NbtList var1 = new NbtList();

        for (EntityAttributeInstance var3 : var0.values()) {
            var1.add(toNbt(var3));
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
                    var4.add(toNbt(var6));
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

    public static void fromNbt(AbstractEntityAttributeContainer var0, NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = var1.getCompound(var2);
            EntityAttributeInstance var4 = var0.get(var3.getString("Name"));
            if (var4 != null) {
                fromNbt(var4, var3);
            } else {
                LOGGER.warn("Ignoring unknown attribute '" + var3.getString("Name") + "'");
            }
        }
    }

    private static void fromNbt(EntityAttributeInstance var0, NbtCompound var1) {
        var0.setBaseValue(var1.getDouble("Base"));
        if (var1.contains("Modifiers", 9)) {
            NbtList var2 = var1.getList("Modifiers", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                AttributeModifier var4 = fromNbt(var2.getCompound(var3));
                if (var4 != null) {
                    AttributeModifier var5 = var0.getByUuid(var4.getId());
                    if (var5 != null) {
                        var0.method_6193(var5);
                    }

                    var0.addModifier(var4);
                }
            }
        }
    }

    public static AttributeModifier fromNbt(NbtCompound var0) {
        UUID var1 = new UUID(var0.getLong("UUIDMost"), var0.getLong("UUIDLeast"));

        try {
            return new AttributeModifier(var1, var0.getString("Name"), var0.getDouble("Amount"), var0.getInt("Operation"));
        } catch (Exception var3) {
            LOGGER.warn("Unable to create attribute: " + var3.getMessage());
            return null;
        }
    }
}

