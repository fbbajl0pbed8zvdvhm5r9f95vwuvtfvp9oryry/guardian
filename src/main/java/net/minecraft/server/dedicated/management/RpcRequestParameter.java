package net.minecraft.server.dedicated.management;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.dedicated.management.schema.RpcSchema;

public record RpcRequestParameter(String name, RpcSchema schema, boolean required) {
    public static final MapCodec<RpcRequestParameter> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.STRING.fieldOf("name").forGetter(RpcRequestParameter::name),
                RpcSchema.CODEC.fieldOf("schema").forGetter(RpcRequestParameter::schema),
                Codec.BOOL.fieldOf("required").forGetter(RpcRequestParameter::required)
            )
            .apply(instance, RpcRequestParameter::new)
    );

    public RpcRequestParameter(String name, RpcSchema schema) {
        this(name, schema, true);
    }
}

