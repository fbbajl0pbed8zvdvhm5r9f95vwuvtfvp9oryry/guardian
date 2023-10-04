package net.minecraft.world.entity.ai.attributes;

import com.mojang.datafixers.util.Function4;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import org.slf4j.Logger;

public class AttributeModifier {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<AttributeModifier> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(UUIDUtil.CODEC.fieldOf("UUID").forGetter(AttributeModifier::getId), Codec.STRING.fieldOf("Name").forGetter((attributeModifier) -> {
            return attributeModifier.name;
        }), Codec.DOUBLE.fieldOf("Amount").forGetter(AttributeModifier::getAmount), AttributeModifier.Operation.CODEC.fieldOf("Operation").forGetter(AttributeModifier::getOperation)).apply(instance, (Function4)(AttributeModifier::new));
    });
    private final double amount;
    private final Operation operation;
    private final String name;
    private final UUID id;

    public AttributeModifier(String string, double d, Operation operation) {
        this(Mth.createInsecureUUID(RandomSource.createNewThreadLocalInstance()), string, d, operation);
    }

    public AttributeModifier(UUID uUID, String string, double d, Operation operation) {
        this.id = uUID;
        this.name = string;
        this.amount = d;
        this.operation = operation;
    }

    public UUID getId() {
        return this.id;
    }

    public Operation getOperation() {
        return this.operation;
    }

    public double getAmount() {
        return this.amount;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            AttributeModifier attributeModifier = (AttributeModifier)object;
            return Objects.equals(this.id, attributeModifier.id);
        } else {
            return false;
        }
    }

    public int hashCode() {
        return this.id.hashCode();
    }

    public String toString() {
        return "AttributeModifier{amount=" + this.amount + ", operation=" + this.operation + ", name='" + this.name + "', id=" + this.id + "}";
    }

    public CompoundTag save() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", this.name);
        compoundTag.putDouble("Amount", this.amount);
        compoundTag.putInt("Operation", this.operation.toValue());
        compoundTag.putUUID("UUID", this.id);
        return compoundTag;
    }

    @Nullable
    public static AttributeModifier load(CompoundTag compoundTag) {
        try {
            UUID uUID = compoundTag.getUUID("UUID");
            Operation operation = AttributeModifier.Operation.fromValue(compoundTag.getInt("Operation"));
            return new AttributeModifier(uUID, compoundTag.getString("Name"), compoundTag.getDouble("Amount"), operation);
        } catch (Exception var3) {
            LOGGER.warn((String)"Unable to create attribute: {}", (Object)var3.getMessage());
            return null;
        }
    }

    public static enum Operation implements StringRepresentable {
        ADDITION("addition", 0),
        MULTIPLY_BASE("multiply_base", 1),
        MULTIPLY_TOTAL("multiply_total", 2);

        private static final Operation[] OPERATIONS = new Operation[]{ADDITION, MULTIPLY_BASE, MULTIPLY_TOTAL};
        public static final Codec<Operation> CODEC = StringRepresentable.fromEnum(Operation::values);
        private final String name;
        private final int value;

        private Operation(String string, int i) {
            this.name = string;
            this.value = i;
        }

        public int toValue() {
            return this.value;
        }

        public static Operation fromValue(int i) {
            if (i >= 0 && i < OPERATIONS.length) {
                return OPERATIONS[i];
            } else {
                throw new IllegalArgumentException("No operation with value " + i);
            }
        }

        public String getSerializedName() {
            return this.name;
        }
    }
}

