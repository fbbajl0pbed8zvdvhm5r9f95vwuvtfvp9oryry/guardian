package com.mojang.realmsclient.dto;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.mojang.util.UUIDTypeAdapter;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OutboundPlayer implements ReflectionBasedSerialization {
    @Nullable
    @SerializedName("name")
    public String name;
    @Nullable
    @SerializedName("uuid")
    @JsonAdapter(UUIDTypeAdapter.class)
    public UUID uuid;
}

