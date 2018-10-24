package net.minecraft.entity.living.attribute;

import java.util.Collection;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityAttributes {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final EntityAttribute MAX_HEALTH = new RangedEntityAttribute(null, "generic.maxHealth", 20.0, 0.0, 1024.0)
        .setDisplayName("Max Health")
        .setTrackable(true);
    public static final EntityAttribute FOLLOW_RANGE = new RangedEntityAttribute(null, "generic.followRange", 32.0, 0.0, 2048.0).setDisplayName("Follow Range");
    public static final EntityAttribute KNOCKBACK_RESISTANCE = new RangedEntityAttribute(null, "generic.knockbackResistance", 0.0, 0.0, 1.0)
        .setDisplayName("Knockback Resistance");
    public static final EntityAttribute MOVEMENT_SPEED = new RangedEntityAttribute(null, "generic.movementSpeed", 0.7F, 0.0, 1024.0)
        .setDisplayName("Movement Speed")
        .setTrackable(true);
    public static final EntityAttribute FLYING_SPEED = new RangedEntityAttribute(null, "generic.flyingSpeed", 0.4F, 0.0, 1024.0)
        .setDisplayName("Flying Speed")
        .setTrackable(true);
    public static final EntityAttribute ATTACK_DAMAGE = new RangedEntityAttribute(null, "generic.attackDamage", 2.0, 0.0, 2048.0);
    public static final EntityAttribute f_35907874 = new RangedEntityAttribute(null, "generic.attackKnockback", 0.0, 0.0, 5.0);
    public static final EntityAttribute ATTACK_SPEED = new RangedEntityAttribute(null, "generic.attackSpeed", 4.0, 0.0, 1024.0).setTrackable(true);
    public static final EntityAttribute ARMOR = new RangedEntityAttribute(null, "generic.armor", 0.0, 0.0, 30.0).setTrackable(true);
    public static final EntityAttribute ARMOR_TOUGHNESS = new RangedEntityAttribute(null, "generic.armorToughness", 0.0, 0.0, 20.0).setTrackable(true);
    public static final EntityAttribute LUCK = new RangedEntityAttribute(null, "generic.luck", 0.0, -1024.0, 1024.0).setTrackable(true);

    public static NbtList toNbt(AbstractEntityAttributeContainer abstractEntityAttributeContainer) {
        NbtList nbtList = new NbtList();

        for (EntityAttributeInstance entityAttributeInstance : abstractEntityAttributeContainer.getAll()) {
            nbtList.add(toNbt(entityAttributeInstance));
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
                    nbtList.add(toNbt(attributeModifier));
                }
            }

            nbtCompound.put("Modifiers", nbtList);
        }

        return nbtCompound;
    }

    public static NbtCompound toNbt(AttributeModifier attributeModifier) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("Name", attributeModifier.getName());
        nbtCompound.putDouble("Amount", attributeModifier.get());
        nbtCompound.putInt("Operation", attributeModifier.getOperation().m_90750444());
        nbtCompound.putUuid("UUID", attributeModifier.getId());
        return nbtCompound;
    }

    public static void readNbt(AbstractEntityAttributeContainer abstractEntityAttributeContainer, NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            EntityAttributeInstance entityAttributeInstance = abstractEntityAttributeContainer.get(nbtCompound.getString("Name"));
            if (entityAttributeInstance == null) {
                LOGGER.warn("Ignoring unknown attribute '{}'", nbtCompound.getString("Name"));
            } else {
                readNbt(entityAttributeInstance, nbtCompound);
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

    @Nullable
    public static AttributeModifier fromNbt(NbtCompound nbtCompound) {
        UUID uUID = nbtCompound.getUuid("UUID");

        try {
            AttributeModifier.C_61314145 c_61314145 = AttributeModifier.C_61314145.m_35395144(nbtCompound.getInt("Operation"));
            return new AttributeModifier(uUID, nbtCompound.getString("Name"), nbtCompound.getDouble("Amount"), c_61314145);
        } catch (Exception exception) {
            LOGGER.warn("Unable to create attribute: {}", exception.getMessage());
            return null;
        }
    }
}

