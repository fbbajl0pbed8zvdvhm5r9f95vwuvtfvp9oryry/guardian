package net.minecraft.entity.living.attribute;

import java.util.Collection;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityAttributes {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final EntityAttribute MAX_HEALTH = new RangedEntityAttribute(null, "generic.maxHealth", 20.0, 0.0, Double.MAX_VALUE)
        .setDisplayName("Max Health")
        .setTrackable(true);
    public static final EntityAttribute FOLLOW_RANGE = new RangedEntityAttribute(null, "generic.followRange", 32.0, 0.0, 2048.0).setDisplayName("Follow Range");
    public static final EntityAttribute KNOCKBACK_RESISTANCE = new RangedEntityAttribute(null, "generic.knockbackResistance", 0.0, 0.0, 1.0)
        .setDisplayName("Knockback Resistance");
    public static final EntityAttribute MOVEMENT_SPEED = new RangedEntityAttribute(null, "generic.movementSpeed", 0.7F, 0.0, Double.MAX_VALUE)
        .setDisplayName("Movement Speed")
        .setTrackable(true);
    public static final EntityAttribute ATTACK_DAMAGE = new RangedEntityAttribute(null, "generic.attackDamage", 2.0, 0.0, Double.MAX_VALUE);

    public static NbtList toNbt(AbstractEntityAttributeContainer abstractEntityAttributeContainer) {
        NbtList nbtList = new NbtList();

        for (EntityAttributeInstance entityAttributeInstance : abstractEntityAttributeContainer.getAll()) {
            nbtList.addElement(toNbt(entityAttributeInstance));
        }

        return nbtList;
    }

    private static NbtCompound toNbt(EntityAttributeInstance entityAttributeInstance) {
        NbtCompound nbtCompound = new NbtCompound();
        EntityAttribute entityAttribute = entityAttributeInstance.getAttribute();
        nbtCompound.putString("Name", entityAttribute.getName());
        nbtCompound.putDouble("Base", entityAttributeInstance.getBase());
        Collection<AttributeModifier> collection = entityAttributeInstance.getModifiers();
        if (collection != null && !collection.isEmpty()) {
            NbtList nbtList = new NbtList();

            for (AttributeModifier attributeModifier : collection) {
                if (attributeModifier.isSerialized()) {
                    nbtList.addElement(toNbt(attributeModifier));
                }
            }

            nbtCompound.put("Modifiers", nbtList);
        }

        return nbtCompound;
    }

    private static NbtCompound toNbt(AttributeModifier attributeModifier) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("Name", attributeModifier.getName());
        nbtCompound.putDouble("Amount", attributeModifier.get());
        nbtCompound.putInt("Operation", attributeModifier.getOperation());
        nbtCompound.putLong("UUIDMost", attributeModifier.getId().getMostSignificantBits());
        nbtCompound.putLong("UUIDLeast", attributeModifier.getId().getLeastSignificantBits());
        return nbtCompound;
    }

    public static void readNbt(AbstractEntityAttributeContainer abstractEntityAttributeContainer, NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            EntityAttributeInstance entityAttributeInstance = abstractEntityAttributeContainer.get(nbtCompound.getString("Name"));
            if (entityAttributeInstance != null) {
                readNbt(entityAttributeInstance, nbtCompound);
            } else {
                LOGGER.warn("Ignoring unknown attribute '" + nbtCompound.getString("Name") + "'");
            }
        }
    }

    private static void readNbt(EntityAttributeInstance entityAttributeInstance, NbtCompound nbtCompound) {
        entityAttributeInstance.setBase(nbtCompound.getDouble("Base"));
        if (nbtCompound.contains("Modifiers", 9)) {
            NbtList nbtList = nbtCompound.getList("Modifiers", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                AttributeModifier attributeModifier = fromNbt(nbtList.getCompound(i));
                if (attributeModifier != null) {
                    AttributeModifier attributeModifier2 = entityAttributeInstance.getModifier(attributeModifier.getId());
                    if (attributeModifier2 != null) {
                        entityAttributeInstance.removeModifier(attributeModifier2);
                    }

                    entityAttributeInstance.addModifier(attributeModifier);
                }
            }
        }
    }

    public static AttributeModifier fromNbt(NbtCompound nbtCompound) {
        UUID uUID = new UUID(nbtCompound.getLong("UUIDMost"), nbtCompound.getLong("UUIDLeast"));

        try {
            return new AttributeModifier(uUID, nbtCompound.getString("Name"), nbtCompound.getDouble("Amount"), nbtCompound.getInt("Operation"));
        } catch (Exception exception) {
            LOGGER.warn("Unable to create attribute: " + exception.getMessage());
            return null;
        }
    }
}

