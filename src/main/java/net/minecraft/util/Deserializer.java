package net.minecraft.util;

import com.mojang.datafixers.Dynamic;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public interface Deserializer<T> {
    Logger LOGGER = LogManager.getLogger();

    T deserialize(Dynamic<?> var1);

    static <T, V, U extends Deserializer<V>> V deserialize(Dynamic<T> dynamic, Registry<U> registry, String string, V object) {
        U deserializer = (Deserializer)registry.get(new ResourceLocation(dynamic.get(string).asString("")));
        Object object3;
        if (deserializer != null) {
            object3 = deserializer.deserialize(dynamic);
        } else {
            LOGGER.error((String)"Unknown type {}, replacing with {}", (Object)dynamic.get(string).asString(""), (Object)object);
            object3 = object;
        }

        return object3;
    }
}

