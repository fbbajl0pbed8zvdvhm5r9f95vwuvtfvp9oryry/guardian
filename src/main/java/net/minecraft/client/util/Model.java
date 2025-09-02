package net.minecraft.client.util;

import io.netty.buffer.ByteBuf;
import javax.annotation.Nullable;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.StringIdentifiable;

public enum Model implements StringIdentifiable {
    SLIM("slim"),
    WIDE("default");

    public static final StringIdentifiable.EnumCodec<Model> field_62533 = StringIdentifiable.createCodec(Model::values);
    public static final PacketCodec<ByteBuf, Model> field_62534 = PacketCodecs.BOOLEAN.xmap(boolean_ -> boolean_ ? SLIM : WIDE, model -> model == SLIM);
    private final String name;

    Model(final String name) {
        this.name = name;
    }

    public static Model fromName(@Nullable String name) {
        return field_62533.byId(name, WIDE);
    }

    @Override
    public String asString() {
        return this.name;
    }
}

