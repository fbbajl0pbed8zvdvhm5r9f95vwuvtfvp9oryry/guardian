package net.minecraft.entity.decoration;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Identifier;

public record MannequinInfo(Identifier texture, Optional<Identifier> capeTexture, Optional<Identifier> elytraTexture, PlayerSkinType model) {
    public static final Codec<MannequinInfo> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Identifier.CODEC.fieldOf("texture").forGetter(MannequinInfo::texture),
                Identifier.CODEC.optionalFieldOf("cape").forGetter(MannequinInfo::capeTexture),
                Identifier.CODEC.optionalFieldOf("elytra").forGetter(MannequinInfo::elytraTexture),
                PlayerSkinType.CODEC.optionalFieldOf("model", PlayerSkinType.WIDE).forGetter(MannequinInfo::model)
            )
            .apply(instance, MannequinInfo::new)
    );
    public static final PacketCodec<ByteBuf, MannequinInfo> PACKET_CODEC = PacketCodec.tuple(
        Identifier.PACKET_CODEC,
        MannequinInfo::texture,
        Identifier.PACKET_CODEC.collect(PacketCodecs::optional),
        MannequinInfo::capeTexture,
        Identifier.PACKET_CODEC.collect(PacketCodecs::optional),
        MannequinInfo::elytraTexture,
        PlayerSkinType.PACKET_CODEC,
        MannequinInfo::model,
        MannequinInfo::new
    );
    public static final Codec<Either<MannequinInfo, ProfileComponent>> OR_PROFILE_CODEC = Codec.either(CODEC, ProfileComponent.CODEC);
    public static final PacketCodec<ByteBuf, Either<MannequinInfo, ProfileComponent>> OR_PROFILE_PACKET_CODEC = PacketCodecs.either(
        PACKET_CODEC, ProfileComponent.PACKET_CODEC
    );
}

