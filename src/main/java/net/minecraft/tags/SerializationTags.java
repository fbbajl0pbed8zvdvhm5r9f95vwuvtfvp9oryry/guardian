package net.minecraft.tags;

import java.util.Map;
import java.util.stream.Collectors;

public class SerializationTags {
    private static volatile TagContainer instance = TagContainer.of(TagCollection.of((Map)BlockTags.getWrappers().stream().collect(Collectors.toMap(Tag.Named::getName, (named) -> {
        return named;
    }))), TagCollection.of((Map)ItemTags.getWrappers().stream().collect(Collectors.toMap(Tag.Named::getName, (named) -> {
        return named;
    }))), TagCollection.of((Map)FluidTags.getWrappers().stream().collect(Collectors.toMap(Tag.Named::getName, (named) -> {
        return named;
    }))), TagCollection.of((Map)EntityTypeTags.getWrappers().stream().collect(Collectors.toMap(Tag.Named::getName, (named) -> {
        return named;
    }))), TagCollection.of((Map)GameEventTags.getWrappers().stream().collect(Collectors.toMap(Tag.Named::getName, (named) -> {
        return named;
    }))));

    public static TagContainer getInstance() {
        return instance;
    }

    public static void bind(TagContainer tagContainer) {
        instance = tagContainer;
    }
}

