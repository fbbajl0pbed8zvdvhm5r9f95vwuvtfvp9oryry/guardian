package net.minecraft.entity.living.attribute;

import io.netty.util.internal.ThreadLocalRandom;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.Validate;

public class AttributeModifier {
    private final double value;
    private final int operation;
    private final Supplier<String> name;
    private final UUID id;
    private boolean serialized = true;

    public AttributeModifier(String string, double d, int i) {
        this(MathHelper.nextUuid(ThreadLocalRandom.current()), () -> string, d, i);
    }

    public AttributeModifier(UUID uUID, String string, double d, int i) {
        this(uUID, () -> string, d, i);
    }

    public AttributeModifier(UUID uUID, Supplier<String> supplier, double d, int i) {
        this.id = uUID;
        this.name = supplier;
        this.value = d;
        this.operation = i;
        Validate.inclusiveBetween(0L, 2L, i, "Invalid operation");
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name.get();
    }

    public int getOperation() {
        return this.operation;
    }

    public double get() {
        return this.value;
    }

    public boolean isSerialized() {
        return this.serialized;
    }

    public AttributeModifier setSerialized(boolean bl) {
        this.serialized = bl;
        return this;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            AttributeModifier attributeModifier = (AttributeModifier)object;
            return this.id != null ? this.id.equals(attributeModifier.id) : attributeModifier.id == null;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.id != null ? this.id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "AttributeModifier{amount="
            + this.value
            + ", operation="
            + this.operation
            + ", name='"
            + this.name.get()
            + '\''
            + ", id="
            + this.id
            + ", serialize="
            + this.serialized
            + '}';
    }
}

