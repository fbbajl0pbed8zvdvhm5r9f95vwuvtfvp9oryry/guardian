package net.minecraft.client.realms.dto;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.CheckedGson;
import net.minecraft.client.realms.RealmsSerializable;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsRegionSelectionPreference extends ValueObject implements RealmsSerializable {
    public static final RealmsRegionSelectionPreference DEFAULT = new RealmsRegionSelectionPreference(RegionSelectionMethod.AUTOMATIC_OWNER, null);
    private static final Logger LOGGER = LogUtils.getLogger();
    @SerializedName("regionSelectionPreference")
    @JsonAdapter(RegionSelectionMethod.SelectionMethodTypeAdapter.class)
    public RegionSelectionMethod selectionMethod;
    @SerializedName("preferredRegion")
    @JsonAdapter(RealmsRegion.RegionTypeAdapter.class)
    @Nullable
    public RealmsRegion preferredRegion;

    public RealmsRegionSelectionPreference(RegionSelectionMethod selectionMethod, @Nullable RealmsRegion preferredRegion) {
        this.selectionMethod = selectionMethod;
        this.preferredRegion = preferredRegion;
    }

    private RealmsRegionSelectionPreference() {
    }

    public static RealmsRegionSelectionPreference parse(CheckedGson gson, String json) {
        try {
            RealmsRegionSelectionPreference realmsRegionSelectionPreference = gson.fromJson(json, RealmsRegionSelectionPreference.class);
            if (realmsRegionSelectionPreference == null) {
                LOGGER.error("Could not parse RegionSelectionPreference: {}", json);
                return new RealmsRegionSelectionPreference();
            } else {
                return realmsRegionSelectionPreference;
            }
        } catch (Exception exception) {
            LOGGER.error("Could not parse RegionSelectionPreference: {}", exception.getMessage());
            return new RealmsRegionSelectionPreference();
        }
    }

    public RealmsRegionSelectionPreference clone() {
        return new RealmsRegionSelectionPreference(this.selectionMethod, this.preferredRegion);
    }
}

