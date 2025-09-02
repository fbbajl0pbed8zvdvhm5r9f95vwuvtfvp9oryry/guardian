package net.minecraft;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.client.util.Model;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Identifier;

public record class_11892(Identifier texture, Optional<Identifier> capeTexture, Optional<Identifier> elytraTexture, Model model) {
    public static final Codec<class_11892> field_62523 = RecordCodecBuilder.create(
        instance -> instance.group(
                Identifier.CODEC.fieldOf("texture").forGetter(class_11892::texture),
                Identifier.CODEC.optionalFieldOf("cape").forGetter(class_11892::capeTexture),
                Identifier.CODEC.optionalFieldOf("elytra").forGetter(class_11892::elytraTexture),
                Model.field_62533.optionalFieldOf("model", Model.WIDE).forGetter(class_11892::model)
            )
            .apply(instance, class_11892::new)
    );
    public static final PacketCodec<ByteBuf, class_11892> field_62524 = PacketCodec.tuple(
        Identifier.PACKET_CODEC,
        class_11892::texture,
        Identifier.PACKET_CODEC.collect(PacketCodecs::optional),
        class_11892::capeTexture,
        Identifier.PACKET_CODEC.collect(PacketCodecs::optional),
        class_11892::elytraTexture,
        Model.field_62534,
        class_11892::model,
        class_11892::new
    );
    public static final Codec<Either<class_11892, ProfileComponent>> field_62525 = Codec.either(field_62523, ProfileComponent.CODEC);
    public static final PacketCodec<ByteBuf, Either<class_11892, ProfileComponent>> field_62526 = PacketCodecs.either(
        field_62524, ProfileComponent.PACKET_CODEC
    );
}

