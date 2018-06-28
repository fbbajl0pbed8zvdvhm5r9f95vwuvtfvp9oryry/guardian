package net.minecraft.util.datafix;

import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.resource.Identifier;

public class NamespacedSchema extends Schema {
    public NamespacedSchema(int i, Schema schema) {
        super(i, schema);
    }

    public static String ensureNamespaced(String string) {
        Identifier identifier = Identifier.parse(string);
        return identifier != null ? identifier.toString() : string;
    }

    @Override
    public Type<?> getChoiceType(TypeReference typeReference, String string) {
        return super.getChoiceType(typeReference, ensureNamespaced(string));
    }
}

