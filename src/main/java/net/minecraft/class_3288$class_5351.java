package net.minecraft;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.resource.metadata.PackResourceMetadata;

@FunctionalInterface
public interface class_3288$class_5351<T extends ResourcePackProfile> {
    @Nullable
    T create(
        String string,
        boolean bl,
        Supplier<ResourcePack> supplier,
        ResourcePack resourcePack,
        PackResourceMetadata packResourceMetadata,
        ResourcePackProfile.InsertionPosition insertionPosition,
        class_5352 var7
    );
}

