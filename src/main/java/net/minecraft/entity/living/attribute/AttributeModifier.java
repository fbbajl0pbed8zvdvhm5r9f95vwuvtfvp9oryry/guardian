package net.minecraft.entity.living.attribute;

import io.netty.util.internal.ThreadLocalRandom;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.util.math.MathHelper;

public class AttributeModifier {
    private final double value;
    private final AttributeModifier.C_61314145 operation;
    private final Supplier<String> name;
    private final UUID id;
    private boolean serialized = true;

    public AttributeModifier(String string, double d, AttributeModifier.C_61314145 c_61314145) {
        this(MathHelper.nextUuid(ThreadLocalRandom.current()), () -> string, d, c_61314145);
    }

    public AttributeModifier(UUID uUID, String string, double d, AttributeModifier.C_61314145 c_61314145) {
        this(uUID, () -> string, d, c_61314145);
    }

    public AttributeModifier(UUID uUID, Supplier<String> supplier, double d, AttributeModifier.C_61314145 c_61314145) {
        this.id = uUID;
        this.name = supplier;
        this.value = d;
        this.operation = c_61314145;
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name.get();
    }

    public AttributeModifier.C_61314145 getOperation() {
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
            return Objects.equals(this.id, attributeModifier.id);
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

    public enum C_61314145 {
        ADDITION(0),
        MULTIPLY_BASE(1),
        MULTIPLY_TOTAL(2);

        private static final AttributeModifier.C_61314145[] f_79163820 = new AttributeModifier.C_61314145[]{ADDITION, MULTIPLY_BASE, MULTIPLY_TOTAL};
        private final int f_08445889;

        C_61314145(int i) {
            this.f_08445889 = i;
        }

        public int m_90750444() {
            return this.f_08445889;
        }

        public static AttributeModifier.C_61314145 m_35395144(int i) {
            if (i >= 0 && i < f_79163820.length) {
                return f_79163820[i];
            } else {
                throw new IllegalArgumentException("No operation with value " + i);
            }
        }
    }
}

