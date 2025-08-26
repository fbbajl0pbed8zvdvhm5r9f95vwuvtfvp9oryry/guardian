package net.minecraft.server.dedicated.management;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.dedicated.management.schema.RpcSchema;

public record RpcResponseResult(String name, RpcSchema schema) {
    public static final MapCodec<RpcResponseResult> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.STRING.fieldOf("name").forGetter(RpcResponseResult::name), RpcSchema.CODEC.fieldOf("schema").forGetter(RpcResponseResult::schema)
            )
            .apply(instance, RpcResponseResult::new)
    );
}

