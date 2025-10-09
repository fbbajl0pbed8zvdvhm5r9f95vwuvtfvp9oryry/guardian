package net.minecraft.client.realms.dto;

import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsSerializable;

@Environment(EnvType.CLIENT)
public record RealmsDescriptionDto(@Nullable @SerializedName("name") String name, @SerializedName("description") String description)
    implements RealmsSerializable {
}

