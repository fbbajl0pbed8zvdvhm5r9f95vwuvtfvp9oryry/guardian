package com.mojang.realmsclient.dto;

import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RegionSelectionPreferenceDto extends ValueObject implements ReflectionBasedSerialization {
    public static final RegionSelectionPreferenceDto DEFAULT = new RegionSelectionPreferenceDto(
        RegionSelectionPreferenceDto.RegionSelectionPreference.AUTOMATIC_OWNER, null
    );
    static final Logger LOGGER = LogUtils.getLogger();
    @SerializedName("regionSelectionPreference")
    @JsonAdapter(RegionSelectionPreferenceDto.RegionSelectionPreferenceJsonAdapter.class)
    public RegionSelectionPreferenceDto.RegionSelectionPreference regionSelectionPreference;
    @SerializedName("preferredRegion")
    @JsonAdapter(RealmsRegion.RealmsRegionJsonAdapter.class)
    @Nullable
    public RealmsRegion preferredRegion;

    public RegionSelectionPreferenceDto(RegionSelectionPreferenceDto.RegionSelectionPreference regionSelectionPreference, @Nullable RealmsRegion realmsRegion) {
        this.regionSelectionPreference = regionSelectionPreference;
        this.preferredRegion = realmsRegion;
    }

    private RegionSelectionPreferenceDto() {
    }

    public static RegionSelectionPreferenceDto parse(GuardedSerializer guardedSerializer, String string) {
        try {
            RegionSelectionPreferenceDto regionSelectionPreferenceDto = guardedSerializer.fromJson(string, RegionSelectionPreferenceDto.class);
            if (regionSelectionPreferenceDto == null) {
                LOGGER.error("Could not parse RegionSelectionPreference: {}", string);
                return new RegionSelectionPreferenceDto();
            } else {
                return regionSelectionPreferenceDto;
            }
        } catch (Exception exception) {
            LOGGER.error("Could not parse RegionSelectionPreference: {}", exception.getMessage());
            return new RegionSelectionPreferenceDto();
        }
    }

    public RegionSelectionPreferenceDto clone() {
        return new RegionSelectionPreferenceDto(this.regionSelectionPreference, this.preferredRegion);
    }

    @Environment(EnvType.CLIENT)
    public enum RegionSelectionPreference {
        AUTOMATIC_OWNER(0, "realms.configuration.region_preference.automatic_owner"),
        AUTOMATIC_PLAYER(1, "realms.configuration.region_preference.automatic_player"),
        MANUAL(2, "");

        public static final RegionSelectionPreferenceDto.RegionSelectionPreference DEFAULT_SELECTION = AUTOMATIC_PLAYER;
        public final int id;
        public final String translationKey;

        RegionSelectionPreference(final int i, final String string) {
            this.id = i;
            this.translationKey = string;
        }
    }

    @Environment(EnvType.CLIENT)
    static class RegionSelectionPreferenceJsonAdapter extends TypeAdapter<RegionSelectionPreferenceDto.RegionSelectionPreference> {
        private RegionSelectionPreferenceJsonAdapter() {
        }

        public void write(JsonWriter jsonWriter, RegionSelectionPreferenceDto.RegionSelectionPreference regionSelectionPreference) throws IOException {
            jsonWriter.value(regionSelectionPreference.id);
        }

        public RegionSelectionPreferenceDto.RegionSelectionPreference read(JsonReader jsonReader) throws IOException {
            int i = jsonReader.nextInt();

            for (RegionSelectionPreferenceDto.RegionSelectionPreference regionSelectionPreference : RegionSelectionPreferenceDto.RegionSelectionPreference.values()) {
                if (regionSelectionPreference.id == i) {
                    return regionSelectionPreference;
                }
            }

            RegionSelectionPreferenceDto.LOGGER.warn("Unsupported RegionSelectionPreference {}", i);
            return RegionSelectionPreferenceDto.RegionSelectionPreference.DEFAULT_SELECTION;
        }
    }
}

