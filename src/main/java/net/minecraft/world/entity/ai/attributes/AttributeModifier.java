package net.minecraft.world.entity.ai.attributes;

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
    public static final Codec<AttributeModifier> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("UUID").forGetter(AttributeModifier::getId),
                Codec.STRING.fieldOf("Name").forGetter(attributeModifier -> attributeModifier.name),
                Codec.DOUBLE.fieldOf("Amount").forGetter(AttributeModifier::getAmount),
                AttributeModifier.Operation.CODEC.fieldOf("Operation").forGetter(AttributeModifier::getOperation)
            )
            .apply(instance, AttributeModifier::new)
    );
    private final double amount;
    private final AttributeModifier.Operation operation;
    private final String name;
    private final UUID id;

    public AttributeModifier(String name, double amount, AttributeModifier.Operation operation) {
        this(Mth.createInsecureUUID(RandomSource.createNewThreadLocalInstance()), name, amount, operation);
    }

    public AttributeModifier(UUID id, String name, double amount, AttributeModifier.Operation operation) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.operation = operation;
    }

    public UUID getId() {
        return this.id;
    }

    public AttributeModifier.Operation getOperation() {
        return this.operation;
    }

    public double getAmount() {
        return this.amount;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (other != null && this.getClass() == other.getClass()) {
            AttributeModifier attributeModifier = (AttributeModifier)other;
            return Objects.equals(this.id, attributeModifier.id);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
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
    public static AttributeModifier load(CompoundTag nbt) {
        try {
            UUID uUID = nbt.getUUID("UUID");
            AttributeModifier.Operation operation = AttributeModifier.Operation.fromValue(nbt.getInt("Operation"));
            return new AttributeModifier(uUID, nbt.getString("Name"), nbt.getDouble("Amount"), operation);
        } catch (Exception exception) {
            LOGGER.warn("Unable to create attribute: {}", exception.getMessage());
            return null;
        }
    }

    public enum Operation implements StringRepresentable {
        ADDITION("addition", 0),
        MULTIPLY_BASE("multiply_base", 1),
        MULTIPLY_TOTAL("multiply_total", 2);

        private static final AttributeModifier.Operation[] OPERATIONS = new AttributeModifier.Operation[]{ADDITION, MULTIPLY_BASE, MULTIPLY_TOTAL};
        public static final Codec<AttributeModifier.Operation> CODEC = StringRepresentable.fromEnum(AttributeModifier.Operation::values);
        private final String name;
        private final int value;

        Operation(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public int toValue() {
            return this.value;
        }

        public static AttributeModifier.Operation fromValue(int id) {
            if (id >= 0 && id < OPERATIONS.length) {
                return OPERATIONS[id];
            } else {
                throw new IllegalArgumentException("No operation with value " + id);
            }
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}

