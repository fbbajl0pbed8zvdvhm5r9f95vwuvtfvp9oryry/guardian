package net.minecraft.server.dedicated.management;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;

public record RpcKickReason(Optional<String> literal, Optional<String> translatable, Optional<List<String>> translatableParams) {
    public static final Codec<RpcKickReason> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.STRING.optionalFieldOf("literal").forGetter(RpcKickReason::literal),
                Codec.STRING.optionalFieldOf("translatable").forGetter(RpcKickReason::translatable),
                Codec.STRING.listOf().lenientOptionalFieldOf("translatableParams").forGetter(RpcKickReason::translatableParams)
            )
            .apply(instance, RpcKickReason::new)
    );
}

