package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.jsontype.impl.StdTypeResolverBuilder;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ObjectMapper$DefaultTypeResolverBuilder extends StdTypeResolverBuilder {
    protected final ObjectMapper$DefaultTyping _appliesFor;

    public ObjectMapper$DefaultTypeResolverBuilder(ObjectMapper$DefaultTyping var1) {
        this._appliesFor = var1;
    }

    @Override
    public TypeDeserializer buildTypeDeserializer(DeserializationConfig var1, JavaType var2, Collection<NamedType> var3) {
        return this.useForType(var2) ? super.buildTypeDeserializer(var1, var2, var3) : null;
    }

    @Override
    public TypeSerializer buildTypeSerializer(SerializationConfig var1, JavaType var2, Collection<NamedType> var3) {
        return this.useForType(var2) ? super.buildTypeSerializer(var1, var2, var3) : null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public boolean useForType(JavaType var1) {
        switch (this._appliesFor) {
            case NON_CONCRETE_AND_ARRAYS:
                while (var1.isArrayType()) {
                    var1 = var1.getContentType();
                }
            case OBJECT_AND_NON_CONCRETE:
                break;
            case NON_FINAL:
                while (var1.isArrayType()) {
                    var1 = var1.getContentType();
                }

                return !var1.isFinal();
            default:
                return var1.getRawClass() == Object.class;
        }

        return var1.getRawClass() == Object.class || !var1.isConcrete();
    }
}

