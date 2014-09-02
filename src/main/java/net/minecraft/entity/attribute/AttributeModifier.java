package net.minecraft.entity.attribute;

import io.netty.util.internal.ThreadLocalRandom;
import java.util.UUID;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.Validate;

public class AttributeModifier {
    private final double amount;
    private final int operation;
    private final String name;
    private final UUID id;
    private boolean serialized = true;

    public AttributeModifier(String var1, double var2, int var4) {
        this(MathHelper.randomUuid(ThreadLocalRandom.current()), var1, var2, var4);
    }

    public AttributeModifier(UUID var1, String var2, double var3, int var5) {
        this.id = var1;
        this.name = var2;
        this.amount = var3;
        this.operation = var5;
        Validate.notEmpty(var2, "Modifier name cannot be empty");
        Validate.inclusiveBetween(0L, 2L, var5, "Invalid operation");
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public int getOperation() {
        return this.operation;
    }

    public double getAmount() {
        return this.amount;
    }

    public boolean isSerialized() {
        return this.serialized;
    }

    public AttributeModifier setSerialized(boolean var1) {
        this.serialized = var1;
        return this;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            AttributeModifier var2 = (AttributeModifier)var1;
            return this.id != null ? this.id.equals(var2.id) : var2.id == null;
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
            + this.amount
            + ", operation="
            + this.operation
            + ", name='"
            + this.name
            + '\''
            + ", id="
            + this.id
            + ", serialize="
            + this.serialized
            + '}';
    }
}

