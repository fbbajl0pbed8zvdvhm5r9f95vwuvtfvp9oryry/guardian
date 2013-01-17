package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonStreamContext;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
abstract class NodeCursor extends JsonStreamContext {
    protected final NodeCursor _parent;
    protected String _currentName;

    public NodeCursor(int var1, NodeCursor var2) {
        this._type = var1;
        this._index = -1;
        this._parent = var2;
    }

    public final NodeCursor getParent() {
        return this._parent;
    }

    @Override
    public final String getCurrentName() {
        return this._currentName;
    }

    public void overrideCurrentName(String var1) {
        this._currentName = var1;
    }

    public abstract JsonToken nextToken();

    public abstract JsonToken nextValue();

    public abstract JsonToken endToken();

    public abstract JsonNode currentNode();

    public abstract boolean currentHasChildren();

    public final NodeCursor iterateChildren() {
        JsonNode var1 = this.currentNode();
        if (var1 == null) {
            throw new IllegalStateException("No current node");
        } else if (var1.isArray()) {
            return new NodeCursor$Array(var1, this);
        } else if (var1.isObject()) {
            return new NodeCursor$Object(var1, this);
        } else {
            throw new IllegalStateException("Current node of type " + var1.getClass().getName());
        }
    }
}

