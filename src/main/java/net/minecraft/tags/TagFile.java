package net.minecraft.tags;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;

public record TagFile(List<TagEntry> entries, boolean replace) {
    public static final Codec<TagFile> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(TagEntry.CODEC.listOf().fieldOf("values").forGetter(TagFile::entries), Codec.BOOL.optionalFieldOf("replace", false).forGetter(TagFile::replace)).apply(instance, (BiFunction)(TagFile::new));
    });

    public TagFile(List<TagEntry> list, boolean bl) {
        this.entries = list;
        this.replace = bl;
    }

    public List<TagEntry> entries() {
        return this.entries;
    }

    public boolean replace() {
        return this.replace;
    }
}

