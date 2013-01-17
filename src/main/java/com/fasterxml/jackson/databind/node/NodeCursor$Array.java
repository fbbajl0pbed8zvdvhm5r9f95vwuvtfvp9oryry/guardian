package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NodeCursor$Array extends NodeCursor {
    protected Iterator _contents;
    protected JsonNode _currentNode;

    public NodeCursor$Array(JsonNode var1, NodeCursor var2) {
        super(1, var2);
        this._contents = var1.elements();
    }

    @Override
    public JsonToken nextToken() {
        if (!this._contents.hasNext()) {
            this._currentNode = null;
            return null;
        } else {
            this._currentNode = (JsonNode)this._contents.next();
            return this._currentNode.asToken();
        }
    }

    @Override
    public JsonToken nextValue() {
        return this.nextToken();
    }

    @Override
    public JsonToken endToken() {
        return JsonToken.END_ARRAY;
    }

    @Override
    public JsonNode currentNode() {
        return this._currentNode;
    }

    @Override
    public boolean currentHasChildren() {
        return ((ContainerNode)this.currentNode()).size() > 0;
    }
}

