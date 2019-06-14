package net.minecraft.client.render.entity.feature;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VillagerResourceMetadata {
    public static final VillagerResourceMetadataReader field_17158 = new VillagerResourceMetadataReader();
    private final VillagerResourceMetadata.HatType hatType;

    public VillagerResourceMetadata(VillagerResourceMetadata.HatType hatType) {
        this.hatType = hatType;
    }

    public VillagerResourceMetadata.HatType getHatType() {
        return this.hatType;
    }

    @Environment(EnvType.CLIENT)
    public enum HatType {
        field_17160("none"),
        field_17161("partial"),
        field_17162("full");

        private static final Map<String, VillagerResourceMetadata.HatType> byName = Arrays.stream(values())
            .collect(Collectors.toMap(VillagerResourceMetadata.HatType::getName, hatType -> (VillagerResourceMetadata.HatType)hatType));
        private final String name;

        HatType(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        public static VillagerResourceMetadata.HatType from(String string) {
            return byName.getOrDefault(string, field_17160);
        }
    }
}

