package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Iterator;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NodeCursor$Object extends NodeCursor {
    protected Iterator<Entry<String, JsonNode>> _contents;
    protected Entry<String, JsonNode> _current;
    protected boolean _needEntry;

    public NodeCursor$Object(JsonNode var1, NodeCursor var2) {
        super(2, var2);
        this._contents = ((ObjectNode)var1).fields();
        this._needEntry = true;
    }

    @Override
    public JsonToken nextToken() {
        if (this._needEntry) {
            if (!this._contents.hasNext()) {
                this._currentName = null;
                this._current = null;
                return null;
            } else {
                this._needEntry = false;
                this._current = this._contents.next();
                this._currentName = this._current == null ? null : this._current.getKey();
                return JsonToken.FIELD_NAME;
            }
        } else {
            this._needEntry = true;
            return this._current.getValue().asToken();
        }
    }

    @Override
    public JsonToken nextValue() {
        JsonToken var1 = this.nextToken();
        if (var1 == JsonToken.FIELD_NAME) {
            var1 = this.nextToken();
        }

        return var1;
    }

    @Override
    public JsonToken endToken() {
        return JsonToken.END_OBJECT;
    }

    @Override
    public JsonNode currentNode() {
        return this._current == null ? null : this._current.getValue();
    }

    @Override
    public boolean currentHasChildren() {
        return ((ContainerNode)this.currentNode()).size() > 0;
    }
}

