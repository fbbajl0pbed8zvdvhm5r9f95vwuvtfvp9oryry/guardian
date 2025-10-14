package net.minecraft.client.realms.dto;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.mojang.util.UUIDTypeAdapter;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsSerializable;

@Environment(EnvType.CLIENT)
public class SentInvite implements RealmsSerializable {
    @Nullable
    @SerializedName("name")
    public String profileName;
    @Nullable
    @SerializedName("uuid")
    @JsonAdapter(UUIDTypeAdapter.class)
    public UUID uuid;
}

