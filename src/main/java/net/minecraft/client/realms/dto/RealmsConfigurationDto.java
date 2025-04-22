package net.minecraft.client.realms.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsSerializable;

@Environment(EnvType.CLIENT)
public record RealmsConfigurationDto(
    @SerializedName("options") RealmsOptionsDto options,
    @SerializedName("settings") List<RealmsSettingDto> settings,
    @Nullable @SerializedName("regionSelectionPreference") RealmsRegionSelectionPreference regionSelectionPreference,
    @Nullable @SerializedName("description") RealmsDescriptionDto description
) implements RealmsSerializable {
}

