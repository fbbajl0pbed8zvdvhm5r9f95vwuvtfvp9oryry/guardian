package net.minecraft.nbt;

import java.util.Optional;
import net.minecraft.class_10899;

/**
 * Represents an NBT number.
 * <p>
 * The type {@link NbtElement#NUMBER_TYPE NUMBER_TYPE} can be used to
 * {@linkplain NbtCompound#contains check for the existence of any numeric element in a NBT compound object}.
 */
public sealed interface AbstractNbtNumber extends class_10899 permits NbtByte, NbtShort, NbtInt, NbtLong, NbtFloat, NbtDouble {
    /**
     * Gets the value as an 8-bit integer.
     * 
     * @return the value as a byte
     */
    byte byteValue();

    /**
     * Gets the value as a 16-bit integer.
     * 
     * @return the value as a short
     */
    short shortValue();

    /**
     * Gets the value as a 32-bit integer.
     * 
     * @return the value as an int
     */
    int intValue();

    /**
     * Gets the value as a 64-bit integer.
     * 
     * @return the value as a long
     */
    long longValue();

    /**
     * Gets the value as a 32-bit floating-point number.
     * 
     * @return the value as a float
     */
    float floatValue();

    /**
     * Gets the value as a 64-bit floating-point number.
     * 
     * @return the value as a double
     */
    double doubleValue();

    /**
     * Gets the value as a generic number.
     * 
     * @return the value as a {@link Number}
     */
    Number numberValue();

    @Override
    default Optional<Number> method_68599() {
        return Optional.of(this.numberValue());
    }

    @Override
    default Optional<Byte> method_68600() {
        return Optional.of(this.byteValue());
    }

    @Override
    default Optional<Short> method_68601() {
        return Optional.of(this.shortValue());
    }

    @Override
    default Optional<Integer> method_68602() {
        return Optional.of(this.intValue());
    }

    @Override
    default Optional<Long> method_68603() {
        return Optional.of(this.longValue());
    }

    @Override
    default Optional<Float> method_68604() {
        return Optional.of(this.floatValue());
    }

    @Override
    default Optional<Double> method_68605() {
        return Optional.of(this.doubleValue());
    }

    @Override
    default Optional<Boolean> method_68606() {
        return Optional.of(this.byteValue() != 0);
    }
}

