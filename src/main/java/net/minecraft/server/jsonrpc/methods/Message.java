package net.minecraft.server.jsonrpc.methods;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;

public record Message(Optional<String> literal, Optional<String> translatable, Optional<List<String>> translatableParams) {
    public static final Codec<Message> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.STRING.optionalFieldOf("literal").forGetter(Message::literal),
                Codec.STRING.optionalFieldOf("translatable").forGetter(Message::translatable),
                Codec.STRING.listOf().lenientOptionalFieldOf("translatableParams").forGetter(Message::translatableParams)
            )
            .apply(instance, Message::new)
    );
}

