package net.minecraft;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.TagPacketSerializer;

@Environment(EnvType.CLIENT)
class class_9173$class_9954 {
    private final Map<RegistryKey<? extends Registry<?>>, TagPacketSerializer.Serialized> field_53034 = new HashMap<>();

    public void method_62162(RegistryKey<? extends Registry<?>> registryKey, TagPacketSerializer.Serialized serialized) {
        this.field_53034.put(registryKey, serialized);
    }

    public void method_62163(BiConsumer<? super RegistryKey<? extends Registry<?>>, ? super TagPacketSerializer.Serialized> biConsumer) {
        this.field_53034.forEach(biConsumer);
    }
}

