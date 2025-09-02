package net.minecraft.world.entity.player;

import io.netty.buffer.ByteBuf;
import javax.annotation.Nullable;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum PlayerModelType implements StringRepresentable {
    SLIM("slim"),
    WIDE("default");

    public static final StringRepresentable.EnumCodec<PlayerModelType> CODEC = StringRepresentable.fromEnum(PlayerModelType::values);
    public static final StreamCodec<ByteBuf, PlayerModelType> STREAM_CODEC = ByteBufCodecs.BOOL
        .map(boolean_ -> boolean_ ? SLIM : WIDE, playerModelType -> playerModelType == SLIM);
    private final String id;

    PlayerModelType(final String string) {
        this.id = string;
    }

    public static PlayerModelType byName(@Nullable String string) {
        return CODEC.byName(string, WIDE);
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }
}

