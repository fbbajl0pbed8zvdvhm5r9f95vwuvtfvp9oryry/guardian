package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ArrayNode extends ContainerNode<ArrayNode> {
    protected ArrayList<JsonNode> _children;

    public ArrayNode(JsonNodeFactory var1) {
        super(var1);
    }

    protected ArrayNode(JsonNodeFactory var1, ArrayList<JsonNode> var2) {
        super(var1);
        this._children = var2;
    }

    public ArrayNode deepCopy() {
        if (this._children == null) {
            return new ArrayNode(this._nodeFactory);
        }

        int var1 = this._children.size();
        ArrayList var2 = new ArrayList(Math.max(4, var1));

        for (int var3 = 0; var3 < var1; var3++) {
            var2.add(this._children.get(var3).deepCopy());
        }

        return new ArrayNode(this._nodeFactory, var2);
    }

    @Override
    public JsonToken asToken() {
        return JsonToken.START_ARRAY;
    }

    @Override
    public boolean isArray() {
        return true;
    }

    @Override
    public int size() {
        return this._children == null ? 0 : this._children.size();
    }

    @Override
    public Iterator<JsonNode> elements() {
        return this._children == null ? ContainerNode$NoNodesIterator.instance() : this._children.iterator();
    }

    @Override
    public JsonNode get(int var1) {
        return var1 >= 0 && this._children != null && var1 < this._children.size() ? this._children.get(var1) : null;
    }

    @Override
    public JsonNode get(String var1) {
        return null;
    }

    @Override
    public JsonNode path(String var1) {
        return MissingNode.getInstance();
    }

    @Override
    public JsonNode path(int var1) {
        return var1 >= 0 && this._children != null && var1 < this._children.size() ? this._children.get(var1) : MissingNode.getInstance();
    }

    @Override
    public final void serialize(JsonGenerator var1, SerializerProvider var2) {
        var1.writeStartArray();
        if (this._children != null) {
            for (JsonNode var4 : this._children) {
                ((BaseJsonNode)var4).serialize(var1, var2);
            }
        }

        var1.writeEndArray();
    }

    @Override
    public void serializeWithType(JsonGenerator var1, SerializerProvider var2, TypeSerializer var3) {
        var3.writeTypePrefixForArray(this, var1);
        if (this._children != null) {
            for (JsonNode var5 : this._children) {
                ((BaseJsonNode)var5).serialize(var1, var2);
            }
        }

        var3.writeTypeSuffixForArray(this, var1);
    }

    @Override
    public JsonNode findValue(String var1) {
        if (this._children != null) {
            for (JsonNode var3 : this._children) {
                JsonNode var4 = var3.findValue(var1);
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
            for (JsonNode var4 : this._children) {
                var2 = var4.findValues(var1, var2);
            }
        }

        return var2;
    }

    @Override
    public List<String> findValuesAsText(String var1, List<String> var2) {
        if (this._children != null) {
            for (JsonNode var4 : this._children) {
                var2 = var4.findValuesAsText(var1, var2);
            }
        }

        return var2;
    }

    @Override
    public ObjectNode findParent(String var1) {
        if (this._children != null) {
            for (JsonNode var3 : this._children) {
                JsonNode var4 = var3.findParent(var1);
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
            for (JsonNode var4 : this._children) {
                var2 = var4.findParents(var1, var2);
            }
        }

        return var2;
    }

    public JsonNode set(int var1, JsonNode var2) {
        if (var2 == null) {
            var2 = this.nullNode();
        }

        return this._set(var1, var2);
    }

    public ArrayNode add(JsonNode var1) {
        if (var1 == null) {
            var1 = this.nullNode();
        }

        this._add(var1);
        return this;
    }

    public ArrayNode addAll(ArrayNode var1) {
        int var2 = var1.size();
        if (var2 > 0) {
            if (this._children == null) {
                this._children = new ArrayList<>(var2 + 2);
            }

            var1.addContentsTo(this._children);
        }

        return this;
    }

    public ArrayNode addAll(Collection<JsonNode> var1) {
        int var2 = var1.size();
        if (var2 > 0) {
            if (this._children == null) {
                this._children = new ArrayList<>(var1);
            } else {
                this._children.addAll(var1);
            }
        }

        return this;
    }

    public ArrayNode insert(int var1, JsonNode var2) {
        if (var2 == null) {
            var2 = this.nullNode();
        }

        this._insert(var1, var2);
        return this;
    }

    public JsonNode remove(int var1) {
        return var1 >= 0 && this._children != null && var1 < this._children.size() ? this._children.remove(var1) : null;
    }

    public ArrayNode removeAll() {
        this._children = null;
        return this;
    }

    public ArrayNode addArray() {
        ArrayNode var1 = this.arrayNode();
        this._add(var1);
        return var1;
    }

    public ObjectNode addObject() {
        ObjectNode var1 = this.objectNode();
        this._add(var1);
        return var1;
    }

    public ArrayNode addPOJO(Object var1) {
        if (var1 == null) {
            this.addNull();
        } else {
            this._add(this.POJONode(var1));
        }

        return this;
    }

    public ArrayNode addNull() {
        this._add(this.nullNode());
        return this;
    }

    public ArrayNode add(int var1) {
        this._add(this.numberNode(var1));
        return this;
    }

    public ArrayNode add(Integer var1) {
        return var1 == null ? this.addNull() : this._add(this.numberNode(var1));
    }

    public ArrayNode add(long var1) {
        return this._add(this.numberNode(var1));
    }

    public ArrayNode add(Long var1) {
        return var1 == null ? this.addNull() : this._add(this.numberNode(var1));
    }

    public ArrayNode add(float var1) {
        return this._add(this.numberNode(var1));
    }

    public ArrayNode add(Float var1) {
        return var1 == null ? this.addNull() : this._add(this.numberNode(var1));
    }

    public ArrayNode add(double var1) {
        return this._add(this.numberNode(var1));
    }

    public ArrayNode add(Double var1) {
        return var1 == null ? this.addNull() : this._add(this.numberNode(var1));
    }

    public ArrayNode add(BigDecimal var1) {
        return var1 == null ? this.addNull() : this._add(this.numberNode(var1));
    }

    public ArrayNode add(String var1) {
        return var1 == null ? this.addNull() : this._add(this.textNode(var1));
    }

    public ArrayNode add(boolean var1) {
        return this._add(this.booleanNode(var1));
    }

    public ArrayNode add(Boolean var1) {
        return var1 == null ? this.addNull() : this._add(this.booleanNode(var1));
    }

    public ArrayNode add(byte[] var1) {
        return var1 == null ? this.addNull() : this._add(this.binaryNode(var1));
    }

    public ArrayNode insertArray(int var1) {
        ArrayNode var2 = this.arrayNode();
        this._insert(var1, var2);
        return var2;
    }

    public ObjectNode insertObject(int var1) {
        ObjectNode var2 = this.objectNode();
        this._insert(var1, var2);
        return var2;
    }

    public ArrayNode insertPOJO(int var1, Object var2) {
        return var2 == null ? this.insertNull(var1) : this._insert(var1, this.POJONode(var2));
    }

    public ArrayNode insertNull(int var1) {
        this._insert(var1, this.nullNode());
        return this;
    }

    public ArrayNode insert(int var1, int var2) {
        this._insert(var1, this.numberNode(var2));
        return this;
    }

    public ArrayNode insert(int var1, Integer var2) {
        if (var2 == null) {
            this.insertNull(var1);
        } else {
            this._insert(var1, this.numberNode(var2));
        }

        return this;
    }

    public ArrayNode insert(int var1, long var2) {
        return this._insert(var1, this.numberNode(var2));
    }

    public ArrayNode insert(int var1, Long var2) {
        return var2 == null ? this.insertNull(var1) : this._insert(var1, this.numberNode(var2));
    }

    public ArrayNode insert(int var1, float var2) {
        return this._insert(var1, this.numberNode(var2));
    }

    public ArrayNode insert(int var1, Float var2) {
        return var2 == null ? this.insertNull(var1) : this._insert(var1, this.numberNode(var2));
    }

    public ArrayNode insert(int var1, double var2) {
        return this._insert(var1, this.numberNode(var2));
    }

    public ArrayNode insert(int var1, Double var2) {
        return var2 == null ? this.insertNull(var1) : this._insert(var1, this.numberNode(var2));
    }

    public ArrayNode insert(int var1, BigDecimal var2) {
        return var2 == null ? this.insertNull(var1) : this._insert(var1, this.numberNode(var2));
    }

    public ArrayNode insert(int var1, String var2) {
        return var2 == null ? this.insertNull(var1) : this._insert(var1, this.textNode(var2));
    }

    public ArrayNode insert(int var1, boolean var2) {
        return this._insert(var1, this.booleanNode(var2));
    }

    public ArrayNode insert(int var1, Boolean var2) {
        return var2 == null ? this.insertNull(var1) : this._insert(var1, this.booleanNode(var2));
    }

    public ArrayNode insert(int var1, byte[] var2) {
        return var2 == null ? this.insertNull(var1) : this._insert(var1, this.binaryNode(var2));
    }

    protected void addContentsTo(List<JsonNode> var1) {
        if (this._children != null) {
            for (JsonNode var3 : this._children) {
                var1.add(var3);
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

        ArrayNode var2 = (ArrayNode)var1;
        return this._children != null && this._children.size() != 0 ? var2._sameChildren(this._children) : var2.size() == 0;
    }

    @Override
    public int hashCode() {
        int var1;
        if (this._children == null) {
            var1 = 1;
        } else {
            var1 = this._children.size();

            for (JsonNode var3 : this._children) {
                if (var3 != null) {
                    var1 ^= var3.hashCode();
                }
            }
        }

        return var1;
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder(16 + (this.size() << 4));
        var1.append('[');
        if (this._children != null) {
            int var2 = 0;

            for (int var3 = this._children.size(); var2 < var3; var2++) {
                if (var2 > 0) {
                    var1.append(',');
                }

                var1.append(this._children.get(var2).toString());
            }
        }

        var1.append(']');
        return var1.toString();
    }

    public JsonNode _set(int var1, JsonNode var2) {
        if (this._children != null && var1 >= 0 && var1 < this._children.size()) {
            return this._children.set(var1, var2);
        } else {
            throw new IndexOutOfBoundsException("Illegal index " + var1 + ", array size " + this.size());
        }
    }

    private ArrayNode _add(JsonNode var1) {
        if (this._children == null) {
            this._children = new ArrayList<>();
        }

        this._children.add(var1);
        return this;
    }

    private ArrayNode _insert(int var1, JsonNode var2) {
        if (this._children == null) {
            this._children = new ArrayList<>();
            this._children.add(var2);
            return this;
        }

        if (var1 < 0) {
            this._children.add(0, var2);
        } else if (var1 >= this._children.size()) {
            this._children.add(var2);
        } else {
            this._children.add(var1, var2);
        }

        return this;
    }

    private boolean _sameChildren(ArrayList<JsonNode> var1) {
        int var2 = var1.size();
        if (this.size() != var2) {
            return false;
        }

        for (int var3 = 0; var3 < var2; var3++) {
            if (!this._children.get(var3).equals(var1.get(var3))) {
                return false;
            }
        }

        return true;
    }
}

