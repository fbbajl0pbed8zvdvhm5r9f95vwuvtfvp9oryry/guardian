package net.minecraft.world.entity.ai.attributes;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import org.slf4j.Logger;

public class AttributeModifier {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final double amount;
    private final Operation operation;
    private final Supplier<String> nameGetter;
    private final UUID id;

    public AttributeModifier(String string, double d, Operation operation) {
        this(Mth.createInsecureUUID(RandomSource.createNewThreadLocalInstance()), () -> {
            return string;
        }, d, operation);
    }

    public AttributeModifier(UUID uUID, String string, double d, Operation operation) {
        this(uUID, () -> {
            return string;
        }, d, operation);
    }

    public AttributeModifier(UUID uUID, Supplier<String> supplier, double d, Operation operation) {
        this.id = uUID;
        this.nameGetter = supplier;
        this.amount = d;
        this.operation = operation;
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return (String)this.nameGetter.get();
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
        double var10000 = this.amount;
        return "AttributeModifier{amount=" + var10000 + ", operation=" + this.operation + ", name='" + (String)this.nameGetter.get() + "', id=" + this.id + "}";
    }

    public CompoundTag save() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", this.getName());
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

