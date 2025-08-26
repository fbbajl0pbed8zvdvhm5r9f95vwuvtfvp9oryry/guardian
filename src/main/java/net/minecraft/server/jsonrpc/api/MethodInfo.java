package net.minecraft.server.jsonrpc.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

public record MethodInfo(
    ResourceLocation name, String description, boolean runOnMainThread, boolean discoverable, List<ParamInfo> params, Optional<ResultInfo> result
) {
    public static final MapCodec<MethodInfo> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("name").forGetter(MethodInfo::name),
                Codec.STRING.fieldOf("description").forGetter(MethodInfo::description),
                Codec.list(ParamInfo.CODEC.codec()).fieldOf("params").forGetter(MethodInfo::params),
                ResultInfo.CODEC.codec().optionalFieldOf("result").forGetter(MethodInfo::result)
            )
            .apply(instance, MethodInfo::new)
    );

    public MethodInfo(ResourceLocation resourceLocation, String string, boolean bl, boolean bl2) {
        this(resourceLocation, string, bl2, bl, List.of(), Optional.empty());
    }

    public MethodInfo(ResourceLocation resourceLocation, String string, List<ParamInfo> list, Optional<ResultInfo> optional) {
        this(resourceLocation, string, true, true, list, optional);
    }

    public MethodInfo withParam(ParamInfo... paramInfos) {
        ArrayList<ParamInfo> arrayList = new ArrayList<>(this.params());
        arrayList.addAll(List.of(paramInfos));
        return new MethodInfo(this.name, this.description, this.runOnMainThread, this.discoverable, arrayList, this.result);
    }

    public MethodInfo withResult(ResultInfo resultInfo) {
        return new MethodInfo(this.name, this.description, this.runOnMainThread, this.discoverable, this.params, Optional.of(resultInfo));
    }
}

