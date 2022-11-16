package net.minecraft.server.packs.resources;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.ResourceLocationPattern;

public class ResourceFilterSection {
    private static final Codec<ResourceFilterSection> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.list(ResourceLocationPattern.CODEC).fieldOf("block").forGetter((resourceFilterSection) -> {
            return resourceFilterSection.blockList;
        })).apply(instance, (Function)(ResourceFilterSection::new));
    });
    public static final MetadataSectionType<ResourceFilterSection> TYPE;
    private final List<ResourceLocationPattern> blockList;

    public ResourceFilterSection(List<ResourceLocationPattern> list) {
        this.blockList = List.copyOf(list);
    }

    public boolean isNamespaceFiltered(String string) {
        return this.blockList.stream().anyMatch((resourceLocationPattern) -> {
            return resourceLocationPattern.namespacePredicate().test(string);
        });
    }

    public boolean isPathFiltered(String string) {
        return this.blockList.stream().anyMatch((resourceLocationPattern) -> {
            return resourceLocationPattern.pathPredicate().test(string);
        });
    }

    static {
        TYPE = MetadataSectionType.fromCodec("filter", CODEC);
    }
}

