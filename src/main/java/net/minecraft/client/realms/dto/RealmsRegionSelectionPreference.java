package net.minecraft.client.realms.dto;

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
import net.minecraft.client.realms.CheckedGson;
import net.minecraft.client.realms.RealmsSerializable;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsRegionSelectionPreference extends ValueObject implements RealmsSerializable {
    public static final RealmsRegionSelectionPreference DEFAULT = new RealmsRegionSelectionPreference(
        RealmsRegionSelectionPreference.SelectionMethod.AUTOMATIC_OWNER, null
    );
    static final Logger LOGGER = LogUtils.getLogger();
    @SerializedName("regionSelectionPreference")
    @JsonAdapter(RealmsRegionSelectionPreference.SelectionMethodTypeAdapter.class)
    public RealmsRegionSelectionPreference.SelectionMethod selectionMethod;
    @SerializedName("preferredRegion")
    @JsonAdapter(RealmsRegion.RegionTypeAdapter.class)
    @Nullable
    public RealmsRegion preferredRegion;

    public RealmsRegionSelectionPreference(RealmsRegionSelectionPreference.SelectionMethod selectionMethod, @Nullable RealmsRegion preferredRegion) {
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

    @Environment(EnvType.CLIENT)
    public enum SelectionMethod {
        AUTOMATIC_OWNER(0, "realms.configuration.region_preference.automatic_owner"),
        AUTOMATIC_PLAYER(1, "realms.configuration.region_preference.automatic_player"),
        MANUAL(2, "");

        public static final RealmsRegionSelectionPreference.SelectionMethod DEFAULT = AUTOMATIC_PLAYER;
        public final int index;
        public final String translationKey;

        SelectionMethod(final int index, final String translationKey) {
            this.index = index;
            this.translationKey = translationKey;
        }
    }

    @Environment(EnvType.CLIENT)
    static class SelectionMethodTypeAdapter extends TypeAdapter<RealmsRegionSelectionPreference.SelectionMethod> {
        private SelectionMethodTypeAdapter() {
        }

        public void write(JsonWriter jsonWriter, RealmsRegionSelectionPreference.SelectionMethod selectionMethod) throws IOException {
            jsonWriter.value(selectionMethod.index);
        }

        public RealmsRegionSelectionPreference.SelectionMethod read(JsonReader jsonReader) throws IOException {
            int i = jsonReader.nextInt();

            for (RealmsRegionSelectionPreference.SelectionMethod selectionMethod : RealmsRegionSelectionPreference.SelectionMethod.values()) {
                if (selectionMethod.index == i) {
                    return selectionMethod;
                }
            }

            RealmsRegionSelectionPreference.LOGGER.warn("Unsupported RegionSelectionPreference {}", i);
            return RealmsRegionSelectionPreference.SelectionMethod.DEFAULT;
        }
    }
}

