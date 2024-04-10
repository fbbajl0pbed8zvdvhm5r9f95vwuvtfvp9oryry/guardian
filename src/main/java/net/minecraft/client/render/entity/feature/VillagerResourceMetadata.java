package net.minecraft.client.render.entity.feature;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VillagerResourceMetadata {
    public static final VillagerResourceMetadataReader READER = new VillagerResourceMetadataReader();
    public static final String KEY = "villager";
    private final VillagerResourceMetadata.HatType hatType;

    public VillagerResourceMetadata(VillagerResourceMetadata.HatType hatType) {
        this.hatType = hatType;
    }

    public VillagerResourceMetadata.HatType getHatType() {
        return this.hatType;
    }

    @Environment(EnvType.CLIENT)
    public enum HatType {
        NONE("none"),
        PARTIAL("partial"),
        FULL("full");

        private static final Map<String, VillagerResourceMetadata.HatType> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(VillagerResourceMetadata.HatType::getName, hatType -> (VillagerResourceMetadata.HatType)hatType));
        private final String name;

        HatType(final String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        public static VillagerResourceMetadata.HatType from(String name) {
            return BY_NAME.getOrDefault(name, NONE);
        }
    }
}

