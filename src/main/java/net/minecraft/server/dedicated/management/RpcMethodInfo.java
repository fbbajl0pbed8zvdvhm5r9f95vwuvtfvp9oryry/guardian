package net.minecraft.server.dedicated.management;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.util.Identifier;

public record RpcMethodInfo(String description, Optional<RpcRequestParameter> params, Optional<RpcResponseResult> result) {
    public static final Codec<Optional<RpcRequestParameter>> PARAMETER_LIST_CODEC = RpcRequestParameter.CODEC
        .codec()
        .listOf()
        .xmap(params -> params.stream().findAny(), param -> param.map(List::of).orElse(List.of()));
    public static final MapCodec<RpcMethodInfo> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.STRING.fieldOf("description").forGetter(RpcMethodInfo::description),
                PARAMETER_LIST_CODEC.fieldOf("params").forGetter(RpcMethodInfo::params),
                RpcResponseResult.CODEC.codec().optionalFieldOf("result").forGetter(RpcMethodInfo::result)
            )
            .apply(instance, RpcMethodInfo::new)
    );

    public RpcMethodInfo(String description, @Nullable RpcRequestParameter param, @Nullable RpcResponseResult result) {
        this(description, Optional.ofNullable(param), Optional.ofNullable(result));
    }

    public RpcMethodInfo.Entry toEntry(Identifier name) {
        return new RpcMethodInfo.Entry(name, this);
    }

    public record Entry(Identifier name, RpcMethodInfo contents) {
        public static final Codec<RpcMethodInfo.Entry> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Identifier.CODEC.fieldOf("name").forGetter(RpcMethodInfo.Entry::name), RpcMethodInfo.CODEC.forGetter(RpcMethodInfo.Entry::contents)
                )
                .apply(instance, RpcMethodInfo.Entry::new)
        );
    }
}

