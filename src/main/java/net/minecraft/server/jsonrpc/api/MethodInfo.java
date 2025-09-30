package net.minecraft.server.jsonrpc.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

public record MethodInfo(String description, Optional<ParamInfo> params, Optional<ResultInfo> result) {
    public static final Codec<Optional<ParamInfo>> PARAMS_CODEC = ParamInfo.CODEC
        .codec()
        .listOf()
        .xmap(list -> list.stream().findAny(), optional -> optional.map(List::of).orElse(List.of()));
    public static final MapCodec<MethodInfo> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.STRING.fieldOf("description").forGetter(MethodInfo::description),
                PARAMS_CODEC.fieldOf("params").forGetter(MethodInfo::params),
                ResultInfo.CODEC.codec().optionalFieldOf("result").forGetter(MethodInfo::result)
            )
            .apply(instance, MethodInfo::new)
    );

    public MethodInfo(String description, @Nullable ParamInfo param, @Nullable ResultInfo result) {
        this(description, Optional.ofNullable(param), Optional.ofNullable(result));
    }

    public MethodInfo.Named named(ResourceLocation name) {
        return new MethodInfo.Named(name, this);
    }

    public record Named(ResourceLocation name, MethodInfo contents) {
        public static final Codec<MethodInfo.Named> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ResourceLocation.CODEC.fieldOf("name").forGetter(MethodInfo.Named::name), MethodInfo.MAP_CODEC.forGetter(MethodInfo.Named::contents)
                )
                .apply(instance, MethodInfo.Named::new)
        );
    }
}

