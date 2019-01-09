package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public interface C_70705804<T> {
    Logger f_66663525 = LogManager.getLogger();

    T m_16975053(Dynamic<?> dynamic);

    static <T, V, U extends C_70705804<V>> V m_66802779(Dynamic<T> dynamic, Registry<U> registry, String string, V object) {
        U c_70705804 = (U)registry.getOrDefault(new Identifier(dynamic.get(string).asString("")));
        V object2;
        if (c_70705804 != null) {
            object2 = c_70705804.m_16975053(dynamic);
        } else {
            f_66663525.error("Unknown type {}, replacing with {}", dynamic.get(string).asString(""), object);
            object2 = object;
        }

        return object2;
    }
}

