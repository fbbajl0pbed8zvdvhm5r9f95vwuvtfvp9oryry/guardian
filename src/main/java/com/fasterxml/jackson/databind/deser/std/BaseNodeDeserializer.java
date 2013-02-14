package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
abstract class BaseNodeDeserializer<N extends JsonNode> extends StdDeserializer<N> {
    public BaseNodeDeserializer(Class<N> var1) {
        super(var1);
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromAny(var1, var2);
    }

    protected void _reportProblem(JsonParser var1, String var2) {
        throw new JsonMappingException(var2, var1.getTokenLocation());
    }

    protected void _handleDuplicateField(String var1, ObjectNode var2, JsonNode var3, JsonNode var4) {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected final ObjectNode deserializeObject(JsonParser var1, DeserializationContext var2, JsonNodeFactory var3) {
        ObjectNode var4 = var3.objectNode();
        JsonToken var5 = var1.getCurrentToken();
        if (var5 == JsonToken.START_OBJECT) {
            var5 = var1.nextToken();
        }

        for (; var5 == JsonToken.FIELD_NAME; var5 = var1.nextToken()) {
            String var6 = var1.getCurrentName();
            JsonNode var7;
            switch (var1.nextToken()) {
                case START_OBJECT:
                    var7 = this.deserializeObject(var1, var2, var3);
                    break;
                case START_ARRAY:
                    var7 = this.deserializeArray(var1, var2, var3);
                    break;
                case VALUE_STRING:
                    var7 = var3.textNode(var1.getText());
                    break;
                default:
                    var7 = this.deserializeAny(var1, var2, var3);
            }

            JsonNode var8 = var4.put(var6, var7);
            if (var8 != null) {
                this._handleDuplicateField(var6, var4, var8, var7);
            }
        }

        return var4;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected final ArrayNode deserializeArray(JsonParser var1, DeserializationContext var2, JsonNodeFactory var3) {
        ArrayNode var4 = var3.arrayNode();

        while (true) {
            JsonToken var5 = var1.nextToken();
            if (var5 == null) {
                throw var2.mappingException("Unexpected end-of-input when binding data into ArrayNode");
            }

            switch (var5) {
                case START_OBJECT:
                    var4.add(this.deserializeObject(var1, var2, var3));
                    break;
                case START_ARRAY:
                    var4.add(this.deserializeArray(var1, var2, var3));
                    break;
                case VALUE_STRING:
                    var4.add(var3.textNode(var1.getText()));
                    break;
                case END_ARRAY:
                    return var4;
                default:
                    var4.add(this.deserializeAny(var1, var2, var3));
            }
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected final JsonNode deserializeAny(JsonParser var1, DeserializationContext var2, JsonNodeFactory var3) {
        switch (var1.getCurrentToken()) {
            case START_OBJECT:
                return this.deserializeObject(var1, var2, var3);
            case START_ARRAY:
                return this.deserializeArray(var1, var2, var3);
            case VALUE_STRING:
                return var3.textNode(var1.getText());
            case END_ARRAY:
            default:
                throw var2.mappingException(this.getValueClass());
            case FIELD_NAME:
                return this.deserializeObject(var1, var2, var3);
            case VALUE_EMBEDDED_OBJECT:
                Object var7 = var1.getEmbeddedObject();
                if (var7 == null) {
                    return var3.nullNode();
                } else {
                    Class var5 = var7.getClass();
                    if (var5 == byte[].class) {
                        return var3.binaryNode((byte[])var7);
                    }

                    return var3.POJONode(var7);
                }
            case VALUE_NUMBER_INT:
                JsonParser$NumberType var6 = var1.getNumberType();
                if (var6 != JsonParser$NumberType.BIG_INTEGER && !var2.isEnabled(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS)) {
                    if (var6 == JsonParser$NumberType.INT) {
                        return var3.numberNode(var1.getIntValue());
                    }

                    return var3.numberNode(var1.getLongValue());
                }

                return var3.numberNode(var1.getBigIntegerValue());
            case VALUE_NUMBER_FLOAT:
                JsonParser$NumberType var4 = var1.getNumberType();
                if (var4 != JsonParser$NumberType.BIG_DECIMAL && !var2.isEnabled(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)) {
                    return var3.numberNode(var1.getDoubleValue());
                }

                return var3.numberNode(var1.getDecimalValue());
            case VALUE_TRUE:
                return var3.booleanNode(true);
            case VALUE_FALSE:
                return var3.booleanNode(false);
            case VALUE_NULL:
                return var3.nullNode();
        }
    }
}

