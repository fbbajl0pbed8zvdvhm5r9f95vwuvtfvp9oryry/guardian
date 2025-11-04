package net.minecraft.util;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.Text;
import net.minecraft.util.function.ValueLists;

/**
 * An enum representing an entity's arm.
 * 
 * @see Hand
 */
public enum Arm implements StringIdentifiable {
    LEFT(0, "left", "options.mainHand.left"),
    RIGHT(1, "right", "options.mainHand.right");

    public static final Codec<Arm> CODEC = StringIdentifiable.createCodec(Arm::values);
    private static final IntFunction<Arm> BY_ID = ValueLists.createIndexToValueFunction(arm -> arm.id, values(), ValueLists.OutOfBoundsHandling.ZERO);
    public static final PacketCodec<ByteBuf, Arm> field_64359 = PacketCodecs.indexed(BY_ID, arm -> arm.id);
    private final int id;
    private final String name;
    private final Text field_64360;

    Arm(final int id, final String name, final String translationKey) {
        this.id = id;
        this.name = name;
        this.field_64360 = Text.translatable(translationKey);
    }

    /**
     * {@return the arm on the opposite side}
     */
    public Arm getOpposite() {
        return switch (this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }

    public Text method_76442() {
        return this.field_64360;
    }

    @Override
    public String asString() {
        return this.name;
    }
}

