package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record RealmsDescriptionDto(@Nullable @SerializedName("name") String name, @SerializedName("description") String description)
    implements ReflectionBasedSerialization {
}

