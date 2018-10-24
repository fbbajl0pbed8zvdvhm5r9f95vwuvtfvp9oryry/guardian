package net.minecraft.entity.living.attribute;

import io.netty.util.internal.ThreadLocalRandom;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.util.math.MathHelper;

public class AttributeModifier {
    private final double value;
    private final AttributeModifier.C_7000130 operation;
    private final Supplier<String> name;
    private final UUID id;
    private boolean serialized = true;

    public AttributeModifier(String string, double d, AttributeModifier.C_7000130 c_7000130) {
        this(MathHelper.nextUuid(ThreadLocalRandom.current()), () -> string, d, c_7000130);
    }

    public AttributeModifier(UUID uUID, String string, double d, AttributeModifier.C_7000130 c_7000130) {
        this(uUID, () -> string, d, c_7000130);
    }

    public AttributeModifier(UUID uUID, Supplier<String> supplier, double d, AttributeModifier.C_7000130 c_7000130) {
        this.id = uUID;
        this.name = supplier;
        this.value = d;
        this.operation = c_7000130;
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name.get();
    }

    public AttributeModifier.C_7000130 getOperation() {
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

    public enum C_7000130 {
        f_2317834(0),
        f_6981478(1),
        f_4395526(2);

        private static final AttributeModifier.C_7000130[] f_1966709 = new AttributeModifier.C_7000130[]{f_2317834, f_6981478, f_4395526};
        private final int f_1848777;

        C_7000130(int i) {
            this.f_1848777 = i;
        }

        public int m_1092888() {
            return this.f_1848777;
        }

        public static AttributeModifier.C_7000130 m_9303325(int i) {
            if (i >= 0 && i < f_1966709.length) {
                return f_1966709[i];
            } else {
                throw new IllegalArgumentException("No operation with value " + i);
            }
        }
    }
}

