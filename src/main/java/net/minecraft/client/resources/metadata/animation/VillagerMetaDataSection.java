package net.minecraft.client.resources.metadata.animation;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VillagerMetaDataSection {
    public static final VillagerMetadataSectionSerializer SERIALIZER = new VillagerMetadataSectionSerializer();
    public static final String SECTION_NAME = "villager";
    private final VillagerMetaDataSection.Hat hat;

    public VillagerMetaDataSection(VillagerMetaDataSection.Hat hat) {
        this.hat = hat;
    }

    public VillagerMetaDataSection.Hat getHat() {
        return this.hat;
    }

    @Environment(EnvType.CLIENT)
    public enum Hat {
        NONE("none"),
        PARTIAL("partial"),
        FULL("full");

        private static final Map<String, VillagerMetaDataSection.Hat> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(VillagerMetaDataSection.Hat::getName, hat -> (VillagerMetaDataSection.Hat)hat));
        private final String name;

        Hat(final String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        public static VillagerMetaDataSection.Hat getByName(String string) {
            return BY_NAME.getOrDefault(string, NONE);
        }
    }
}

