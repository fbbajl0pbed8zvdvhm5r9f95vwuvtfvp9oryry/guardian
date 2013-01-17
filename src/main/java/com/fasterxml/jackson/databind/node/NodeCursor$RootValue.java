package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NodeCursor$RootValue extends NodeCursor {
    protected JsonNode _node;
    protected boolean _done = false;

    public NodeCursor$RootValue(JsonNode var1, NodeCursor var2) {
        super(0, var2);
        this._node = var1;
    }

    @Override
    public void overrideCurrentName(String var1) {
    }

    @Override
    public JsonToken nextToken() {
        if (!this._done) {
            this._done = true;
            return this._node.asToken();
        } else {
            this._node = null;
            return null;
        }
    }

    @Override
    public JsonToken nextValue() {
        return this.nextToken();
    }

    @Override
    public JsonToken endToken() {
        return null;
    }

    @Override
    public JsonNode currentNode() {
        return this._node;
    }

    @Override
    public boolean currentHasChildren() {
        return false;
    }
}

