package net.minecraft.entity.living.attribute;

import java.util.Collection;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Logger;

public class EntityAttributes {
    public static final EntityAttribute MAX_HEALTH = new RangedEntityAttribute("Max Health", 20.0, 0.0, Double.MAX_VALUE);
    public static final EntityAttribute FOLLOW_RANGE = new RangedEntityAttribute("Follow Range", 32.0, 0.0, 2048.0);
    public static final EntityAttribute KNOCKBACK_RESISTANCE = new RangedEntityAttribute("Knockback Resistance", 0.0, 0.0, 1.0);

    public static NbtList toNbt(AbstractEntityAttributeContainer var0) {
        NbtList var1 = new NbtList();

        for (ModifiableEntityAttributeInstance var3 : var0.getAll()) {
            var1.addElement(toNbt(var3));
        }

        return var1;
    }

    private static NbtCompound toNbt(ModifiableEntityAttributeInstance var0) {
        NbtCompound var1 = new NbtCompound();
        EntityAttribute var2 = var0.getAttribute();
        var1.putString("Name", var2.getName());
        var1.putDouble("Base", var0.getBase());
        Collection var3 = var0.getModifiers();
        if (var3 != null && !var3.isEmpty()) {
            NbtList var4 = new NbtList();

            for (AttributeModifier var6 : var3) {
                var4.addElement(toNbt(var6));
            }

            var1.put("Modifiers", var4);
        }

        return var1;
    }

    private static NbtCompound toNbt(AttributeModifier var0) {
        NbtCompound var1 = new NbtCompound();
        var1.putString("Name", var0.getName());
        var1.putDouble("Amount", var0.get());
        var1.putInt("Operation", var0.getOperation());
        var1.putLong("UUIDMost", var0.getId().getMostSignificantBits());
        var1.putLong("UUIDLeast", var0.getId().getLeastSignificantBits());
        return var1;
    }

    public static void readNbt(AbstractEntityAttributeContainer var0, NbtList var1, Logger var2) {
        for (int var3 = 0; var3 < var1.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var1.get(var3);
            ModifiableEntityAttributeInstance var5 = var0.get(var4.getString("Name"));
            if (var5 != null) {
                readNbt(var5, var4);
            } else if (var2 != null) {
                var2.warning("Ignoring unknown attribute '" + var4.getString("Name") + "'");
            }
        }
    }

    private static void readNbt(ModifiableEntityAttributeInstance var0, NbtCompound var1) {
        var0.setBase(var1.getDouble("Base"));
        if (var1.contains("Modifiers")) {
            NbtList var2 = var1.getList("Modifiers");

            for (int var3 = 0; var3 < var2.size(); var3++) {
                fromNbt(var0, (NbtCompound)var2.get(var3));
            }
        }
    }

    private static void fromNbt(ModifiableEntityAttributeInstance var0, NbtCompound var1) {
        UUID var2 = new UUID(var1.getLong("UUIDMost"), var1.getLong("UUIDLeast"));
        AttributeModifier var3 = var0.getModifier(var2);
        if (var3 != null) {
            var0.removeModifier(var2);
        }

        var0.addModifier(new AttributeModifier(var2, var1.getString("Name"), var1.getDouble("Amount"), var1.getInt("Operation")));
    }
}

