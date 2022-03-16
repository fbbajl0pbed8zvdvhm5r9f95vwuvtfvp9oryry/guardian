package net.minecraft.server.packs.resources;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.util.ExtraCodecs;
import org.slf4j.Logger;

public class ResourceFilterSection {
    static final Logger LOGGER = LogUtils.getLogger();
    static final Codec<ResourceFilterSection> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.list(ResourceFilterSection.ResourceLocationPattern.CODEC).fieldOf("block").forGetter((resourceFilterSection) -> {
            return resourceFilterSection.blockList;
        })).apply(instance, (Function)(ResourceFilterSection::new));
    });
    public static final MetadataSectionSerializer<ResourceFilterSection> SERIALIZER = new MetadataSectionSerializer<ResourceFilterSection>() {
        public String getMetadataSectionName() {
            return "filter";
        }

        public ResourceFilterSection fromJson(JsonObject jsonObject) {
            DataResult var10000 = ResourceFilterSection.CODEC.parse(JsonOps.INSTANCE, jsonObject);
            Logger var10002 = ResourceFilterSection.LOGGER;
            Objects.requireNonNull(var10002);
            return (ResourceFilterSection)var10000.getOrThrow(false, var10002::error);
        }
    };
    private final List<ResourceLocationPattern> blockList;

    public ResourceFilterSection(List<ResourceLocationPattern> list) {
        this.blockList = List.copyOf(list);
    }

    public boolean isNamespaceFiltered(String string) {
        return this.blockList.stream().anyMatch((resourceLocationPattern) -> {
            return resourceLocationPattern.namespacePredicate.test(string);
        });
    }

    public boolean isPathFiltered(String string) {
        return this.blockList.stream().anyMatch((resourceLocationPattern) -> {
            return resourceLocationPattern.pathPredicate.test(string);
        });
    }

    static class ResourceLocationPattern implements Predicate<ResourceLocation> {
        static final Codec<ResourceLocationPattern> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.PATTERN.optionalFieldOf("namespace").forGetter((resourceLocationPattern) -> {
                return resourceLocationPattern.namespacePattern;
            }), ExtraCodecs.PATTERN.optionalFieldOf("path").forGetter((resourceLocationPattern) -> {
                return resourceLocationPattern.pathPattern;
            })).apply(instance, (BiFunction)(ResourceLocationPattern::new));
        });
        private final Optional<Pattern> namespacePattern;
        final Predicate<String> namespacePredicate;
        private final Optional<Pattern> pathPattern;
        final Predicate<String> pathPredicate;

        private ResourceLocationPattern(Optional<Pattern> optional, Optional<Pattern> optional2) {
            this.namespacePattern = optional;
            this.namespacePredicate = (Predicate)optional.map(Pattern::asPredicate).orElse((string) -> {
                return true;
            });
            this.pathPattern = optional2;
            this.pathPredicate = (Predicate)optional2.map(Pattern::asPredicate).orElse((string) -> {
                return true;
            });
        }

        public boolean test(ResourceLocation resourceLocation) {
            return this.namespacePredicate.test(resourceLocation.getNamespace()) && this.pathPredicate.test(resourceLocation.getPath());
        }
    }
}

