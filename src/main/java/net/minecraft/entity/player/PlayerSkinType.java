package net.minecraft.entity.player;

import io.netty.buffer.ByteBuf;
import javax.annotation.Nullable;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.StringIdentifiable;

public enum PlayerSkinType implements StringIdentifiable {
    SLIM("slim"),
    WIDE("default");

    public static final StringIdentifiable.EnumCodec<PlayerSkinType> CODEC = StringIdentifiable.createCodec(PlayerSkinType::values);
    public static final PacketCodec<ByteBuf, PlayerSkinType> PACKET_CODEC = PacketCodecs.BOOLEAN.xmap(slim -> slim ? SLIM : WIDE, model -> model == SLIM);
    private final String name;

    PlayerSkinType(final String name) {
        this.name = name;
    }

    public static PlayerSkinType fromName(@Nullable String name) {
        return CODEC.byId(name, WIDE);
    }

    @Override
    public String asString() {
        return this.name;
    }
}

