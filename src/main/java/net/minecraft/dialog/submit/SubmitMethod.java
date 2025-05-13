package net.minecraft.dialog.submit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.registry.Registries;

public interface SubmitMethod {
    Codec<SubmitMethod> CODEC = Registries.SUBMIT_METHOD_TYPE.getCodec().dispatch(SubmitMethod::getCodec, mapCodec -> mapCodec);

    MapCodec<? extends SubmitMethod> getCodec();
}

