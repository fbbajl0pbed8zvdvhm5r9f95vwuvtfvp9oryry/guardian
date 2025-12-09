package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V4656 extends NamespacedSchema {
    public V4656(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema outputSchema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(outputSchema);
        outputSchema.registerSimple(map, "minecraft:camel_husk");
        outputSchema.registerSimple(map, "minecraft:parched");
        return map;
    }
}

