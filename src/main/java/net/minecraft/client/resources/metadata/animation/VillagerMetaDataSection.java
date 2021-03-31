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
    private final Hat hat;

    public VillagerMetaDataSection(Hat hat) {
        this.hat = hat;
    }

    public Hat getHat() {
        return this.hat;
    }

    @Environment(EnvType.CLIENT)
    public static enum Hat {
        NONE("none"),
        PARTIAL("partial"),
        FULL("full");

        private static final Map<String, Hat> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(Hat::getName, (hat) -> {
            return hat;
        }));
        private final String name;

        private Hat(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        public static Hat getByName(String string) {
            return (Hat)BY_NAME.getOrDefault(string, NONE);
        }
    }
}

