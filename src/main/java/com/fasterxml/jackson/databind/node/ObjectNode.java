package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ObjectNode extends ContainerNode<ObjectNode> {
    protected LinkedHashMap<String, JsonNode> _children = null;

    public ObjectNode(JsonNodeFactory var1) {
        super(var1);
    }

    protected ObjectNode(JsonNodeFactory var1, LinkedHashMap<String, JsonNode> var2) {
        super(var1);
        this._children = var2;
    }

    public ObjectNode deepCopy() {
        if (this._children == null) {
            return new ObjectNode(this._nodeFactory);
        }

        int var1 = this._children.size();
        LinkedHashMap var2 = new LinkedHashMap(Math.max(4, var1));

        for (Entry var4 : this._children.entrySet()) {
            var2.put(var4.getKey(), ((JsonNode)var4.getValue()).deepCopy());
        }

        return new ObjectNode(this._nodeFactory, var2);
    }

    @Override
    public JsonToken asToken() {
        return JsonToken.START_OBJECT;
    }

    @Override
    public boolean isObject() {
        return true;
    }

    @Override
    public int size() {
        return this._children == null ? 0 : this._children.size();
    }

    @Override
    public Iterator<JsonNode> elements() {
        return this._children == null ? ContainerNode$NoNodesIterator.instance() : this._children.values().iterator();
    }

    @Override
    public JsonNode get(int var1) {
        return null;
    }

    @Override
    public JsonNode get(String var1) {
        return this._children != null ? this._children.get(var1) : null;
    }

    @Override
    public Iterator<String> fieldNames() {
        return this._children == null ? ContainerNode$NoStringsIterator.instance() : this._children.keySet().iterator();
    }

    @Override
    public JsonNode path(int var1) {
        return MissingNode.getInstance();
    }

    @Override
    public JsonNode path(String var1) {
        if (this._children != null) {
            JsonNode var2 = this._children.get(var1);
            if (var2 != null) {
                return var2;
            }
        }

        return MissingNode.getInstance();
    }

    @Override
    public Iterator<Entry<String, JsonNode>> fields() {
        return this._children == null ? ObjectNode$NoFieldsIterator.instance : this._children.entrySet().iterator();
    }

    public ObjectNode with(String var1) {
        if (this._children == null) {
            this._children = new LinkedHashMap<>();
        } else {
            JsonNode var2 = this._children.get(var1);
            if (var2 != null) {
                if (var2 instanceof ObjectNode) {
                    return (ObjectNode)var2;
                }

                throw new UnsupportedOperationException(
                    "Property '" + var1 + "' has value that is not of type ObjectNode (but " + var2.getClass().getName() + ")"
                );
            }
        }

        ObjectNode var3 = this.objectNode();
        this._children.put(var1, var3);
        return var3;
    }

    public ArrayNode withArray(String var1) {
        if (this._children == null) {
            this._children = new LinkedHashMap<>();
        } else {
            JsonNode var2 = this._children.get(var1);
            if (var2 != null) {
                if (var2 instanceof ArrayNode) {
                    return (ArrayNode)var2;
                }

                throw new UnsupportedOperationException(
                    "Property '" + var1 + "' has value that is not of type ArrayNode (but " + var2.getClass().getName() + ")"
                );
            }
        }

        ArrayNode var3 = this.arrayNode();
        this._children.put(var1, var3);
        return var3;
    }

    @Override
    public JsonNode findValue(String var1) {
        if (this._children != null) {
            for (Entry var3 : this._children.entrySet()) {
                if (var1.equals(var3.getKey())) {
                    return (JsonNode)var3.getValue();
                }

                JsonNode var4 = ((JsonNode)var3.getValue()).findValue(var1);
                if (var4 != null) {
                    return var4;
                }
            }
        }

        return null;
    }

    @Override
    public List<JsonNode> findValues(String var1, List<JsonNode> var2) {
        if (this._children != null) {
            for (Entry var4 : this._children.entrySet()) {
                if (var1.equals(var4.getKey())) {
                    if (var2 == null) {
                        var2 = new ArrayList();
                    }

                    var2.add(var4.getValue());
                } else {
                    var2 = ((JsonNode)var4.getValue()).findValues(var1, var2);
                }
            }
        }

        return var2;
    }

    @Override
    public List<String> findValuesAsText(String var1, List<String> var2) {
        if (this._children != null) {
            for (Entry var4 : this._children.entrySet()) {
                if (var1.equals(var4.getKey())) {
                    if (var2 == null) {
                        var2 = new ArrayList();
                    }

                    var2.add(((JsonNode)var4.getValue()).asText());
                } else {
                    var2 = ((JsonNode)var4.getValue()).findValuesAsText(var1, var2);
                }
            }
        }

        return var2;
    }

    @Override
    public ObjectNode findParent(String var1) {
        if (this._children != null) {
            for (Entry var3 : this._children.entrySet()) {
                if (var1.equals(var3.getKey())) {
                    return this;
                }

                JsonNode var4 = ((JsonNode)var3.getValue()).findParent(var1);
                if (var4 != null) {
                    return (ObjectNode)var4;
                }
            }
        }

        return null;
    }

    @Override
    public List<JsonNode> findParents(String var1, List<JsonNode> var2) {
        if (this._children != null) {
            for (Entry var4 : this._children.entrySet()) {
                if (var1.equals(var4.getKey())) {
                    if (var2 == null) {
                        var2 = new ArrayList();
                    }

                    var2.add(this);
                } else {
                    var2 = ((JsonNode)var4.getValue()).findParents(var1, var2);
                }
            }
        }

        return var2;
    }

    @Override
    public final void serialize(JsonGenerator var1, SerializerProvider var2) {
        var1.writeStartObject();
        if (this._children != null) {
            for (Entry var4 : this._children.entrySet()) {
                var1.writeFieldName((String)var4.getKey());
                ((BaseJsonNode)var4.getValue()).serialize(var1, var2);
            }
        }

        var1.writeEndObject();
    }

    @Override
    public void serializeWithType(JsonGenerator var1, SerializerProvider var2, TypeSerializer var3) {
        var3.writeTypePrefixForObject(this, var1);
        if (this._children != null) {
            for (Entry var5 : this._children.entrySet()) {
                var1.writeFieldName((String)var5.getKey());
                ((BaseJsonNode)var5.getValue()).serialize(var1, var2);
            }
        }

        var3.writeTypeSuffixForObject(this, var1);
    }

    public JsonNode put(String var1, JsonNode var2) {
        if (var2 == null) {
            var2 = this.nullNode();
        }

        return this._put(var1, var2);
    }

    public JsonNode remove(String var1) {
        return this._children != null ? this._children.remove(var1) : null;
    }

    public ObjectNode remove(Collection<String> var1) {
        if (this._children != null) {
            for (String var3 : var1) {
                this._children.remove(var3);
            }
        }

        return this;
    }

    public ObjectNode removeAll() {
        this._children = null;
        return this;
    }

    public JsonNode putAll(Map<String, JsonNode> var1) {
        if (this._children == null) {
            this._children = new LinkedHashMap<>(var1);
        } else {
            for (Entry var3 : var1.entrySet()) {
                JsonNode var4 = (JsonNode)var3.getValue();
                if (var4 == null) {
                    var4 = this.nullNode();
                }

                this._children.put((String)var3.getKey(), var4);
            }
        }

        return this;
    }

    public JsonNode putAll(ObjectNode var1) {
        int var2 = var1.size();
        if (var2 > 0) {
            if (this._children == null) {
                this._children = new LinkedHashMap<>(var2);
            }

            var1.putContentsTo(this._children);
        }

        return this;
    }

    public ObjectNode retain(Collection<String> var1) {
        if (this._children != null) {
            Iterator var2 = this._children.entrySet().iterator();

            while (var2.hasNext()) {
                Entry var3 = (Entry)var2.next();
                if (!var1.contains(var3.getKey())) {
                    var2.remove();
                }
            }
        }

        return this;
    }

    public ObjectNode retain(String... var1) {
        return this.retain(Arrays.asList(var1));
    }

    public ArrayNode putArray(String var1) {
        ArrayNode var2 = this.arrayNode();
        this._put(var1, var2);
        return var2;
    }

    public ObjectNode putObject(String var1) {
        ObjectNode var2 = this.objectNode();
        this._put(var1, var2);
        return var2;
    }

    public ObjectNode putPOJO(String var1, Object var2) {
        this._put(var1, this.POJONode(var2));
        return this;
    }

    public ObjectNode putNull(String var1) {
        this._put(var1, this.nullNode());
        return this;
    }

    public ObjectNode put(String var1, int var2) {
        this._put(var1, this.numberNode(var2));
        return this;
    }

    public ObjectNode put(String var1, Integer var2) {
        if (var2 == null) {
            this._put(var1, this.nullNode());
        } else {
            this._put(var1, this.numberNode(var2));
        }

        return this;
    }

    public ObjectNode put(String var1, long var2) {
        this._put(var1, this.numberNode(var2));
        return this;
    }

    public ObjectNode put(String var1, Long var2) {
        if (var2 == null) {
            this._put(var1, this.nullNode());
        } else {
            this._put(var1, this.numberNode(var2));
        }

        return this;
    }

    public ObjectNode put(String var1, float var2) {
        this._put(var1, this.numberNode(var2));
        return this;
    }

    public ObjectNode put(String var1, Float var2) {
        if (var2 == null) {
            this._put(var1, this.nullNode());
        } else {
            this._put(var1, this.numberNode(var2));
        }

        return this;
    }

    public ObjectNode put(String var1, double var2) {
        this._put(var1, this.numberNode(var2));
        return this;
    }

    public ObjectNode put(String var1, Double var2) {
        if (var2 == null) {
            this._put(var1, this.nullNode());
        } else {
            this._put(var1, this.numberNode(var2));
        }

        return this;
    }

    public ObjectNode put(String var1, BigDecimal var2) {
        if (var2 == null) {
            this.putNull(var1);
        } else {
            this._put(var1, this.numberNode(var2));
        }

        return this;
    }

    public ObjectNode put(String var1, String var2) {
        if (var2 == null) {
            this.putNull(var1);
        } else {
            this._put(var1, this.textNode(var2));
        }

        return this;
    }

    public ObjectNode put(String var1, boolean var2) {
        this._put(var1, this.booleanNode(var2));
        return this;
    }

    public ObjectNode put(String var1, Boolean var2) {
        if (var2 == null) {
            this._put(var1, this.nullNode());
        } else {
            this._put(var1, this.booleanNode(var2));
        }

        return this;
    }

    public ObjectNode put(String var1, byte[] var2) {
        if (var2 == null) {
            this._put(var1, this.nullNode());
        } else {
            this._put(var1, this.binaryNode(var2));
        }

        return this;
    }

    protected void putContentsTo(Map<String, JsonNode> var1) {
        if (this._children != null) {
            for (Entry var3 : this._children.entrySet()) {
                var1.put(var3.getKey(), var3.getValue());
            }
        }
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        }

        if (var1 == null) {
            return false;
        }

        if (var1.getClass() != this.getClass()) {
            return false;
        }

        ObjectNode var2 = (ObjectNode)var1;
        if (var2.size() != this.size()) {
            return false;
        }

        if (this._children != null) {
            for (Entry var4 : this._children.entrySet()) {
                String var5 = (String)var4.getKey();
                JsonNode var6 = (JsonNode)var4.getValue();
                JsonNode var7 = var2.get(var5);
                if (var7 == null || !var7.equals(var6)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public int hashCode() {
        return this._children == null ? -1 : this._children.hashCode();
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder(32 + (this.size() << 4));
        var1.append("{");
        if (this._children != null) {
            int var2 = 0;

            for (Entry var4 : this._children.entrySet()) {
                if (var2 > 0) {
                    var1.append(",");
                }

                var2++;
                TextNode.appendQuoted(var1, (String)var4.getKey());
                var1.append(':');
                var1.append(((JsonNode)var4.getValue()).toString());
            }
        }

        var1.append("}");
        return var1.toString();
    }

    private final JsonNode _put(String var1, JsonNode var2) {
        if (this._children == null) {
            this._children = new LinkedHashMap<>();
        }

        return this._children.put(var1, var2);
    }
}

