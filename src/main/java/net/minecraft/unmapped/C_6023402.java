package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public interface C_6023402<T> {
    Logger f_6404239 = LogManager.getLogger();

    T deserialize(Dynamic<?> dynamic);

    static <T, V, U extends C_6023402<V>> V m_4300857(Dynamic<T> dynamic, Registry<U> registry, String string, V object) {
        U c_6023402 = (U)registry.getOrDefault(new Identifier(dynamic.get(string).asString("")));
        V object2;
        if (c_6023402 != null) {
            object2 = c_6023402.deserialize(dynamic);
        } else {
            f_6404239.error("Unknown type {}, replacing with {}", dynamic.get(string).asString(""), object);
            object2 = object;
        }

        return object2;
    }
}

