package net.minecraft.resource;

import java.util.function.Consumer;
import net.minecraft.class_3288$class_5351;

public interface ResourcePackProvider {
    <T extends ResourcePackProfile> void register(Consumer<T> consumer, class_3288$class_5351<T> factory);
}

