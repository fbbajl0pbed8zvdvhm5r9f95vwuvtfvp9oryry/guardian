package net.minecraft.server.dedicated.management;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record RpcMethodInfo(
    Identifier name, String description, boolean runOnMainThread, boolean discoverable, List<RpcRequestParameter> params, Optional<RpcResponseResult> result
) {
    public static final MapCodec<RpcMethodInfo> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Identifier.CODEC.fieldOf("name").forGetter(RpcMethodInfo::name),
                Codec.STRING.fieldOf("description").forGetter(RpcMethodInfo::description),
                Codec.list(RpcRequestParameter.CODEC.codec()).fieldOf("params").forGetter(RpcMethodInfo::params),
                RpcResponseResult.CODEC.codec().optionalFieldOf("result").forGetter(RpcMethodInfo::result)
            )
            .apply(instance, RpcMethodInfo::new)
    );

    public RpcMethodInfo(Identifier name, String description, boolean discoverable, boolean runOnMainThread) {
        this(name, description, runOnMainThread, discoverable, List.of(), Optional.empty());
    }

    public RpcMethodInfo(Identifier name, String description, List<RpcRequestParameter> params, Optional<RpcResponseResult> result) {
        this(name, description, true, true, params, result);
    }

    public RpcMethodInfo withParams(RpcRequestParameter... params) {
        ArrayList<RpcRequestParameter> arrayList = new ArrayList<>(this.params());
        arrayList.addAll(List.of(params));
        return new RpcMethodInfo(this.name, this.description, this.runOnMainThread, this.discoverable, arrayList, this.result);
    }

    public RpcMethodInfo withResult(RpcResponseResult result) {
        return new RpcMethodInfo(this.name, this.description, this.runOnMainThread, this.discoverable, this.params, Optional.of(result));
    }
}

