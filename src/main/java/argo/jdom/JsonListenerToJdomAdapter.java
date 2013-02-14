package argo.jdom;

import argo.jdom.JsonListenerToJdomAdapter$argo.jdom.JsonListenerToJdomAdapter__1;
import argo.jdom.JsonListenerToJdomAdapter$argo.jdom.JsonListenerToJdomAdapter__2;
import argo.jdom.JsonListenerToJdomAdapter$argo.jdom.JsonListenerToJdomAdapter__3;
import argo.saj.JsonListener;
import java.util.Stack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonListenerToJdomAdapter implements JsonListener {
    private final Stack<NodeContainer> stack = new Stack<>();
    private JsonNodeBuilder<JsonRootNode> root;

    JsonRootNode getDocument() {
        return this.root.build();
    }

    @Override
    public void startDocument() {
    }

    @Override
    public void endDocument() {
    }

    @Override
    public void startArray() {
        JsonArrayNodeBuilder var1 = JsonNodeBuilders.anArrayBuilder();
        this.addRootNode(var1);
        this.stack.push(new JsonListenerToJdomAdapter__1(this, var1));
    }

    @Override
    public void endArray() {
        this.stack.pop();
    }

    @Override
    public void startObject() {
        JsonObjectNodeBuilder var1 = JsonNodeBuilders.anObjectBuilder();
        this.addRootNode(var1);
        this.stack.push(new JsonListenerToJdomAdapter__2(this, var1));
    }

    @Override
    public void endObject() {
        this.stack.pop();
    }

    @Override
    public void startField(String var1) {
        JsonFieldBuilder var2 = JsonFieldBuilder.aJsonFieldBuilder().withKey(JsonNodeBuilders.aStringBuilder(var1));
        this.stack.peek().addField(var2);
        this.stack.push(new JsonListenerToJdomAdapter__3(this, var2));
    }

    @Override
    public void endField() {
        this.stack.pop();
    }

    @Override
    public void numberValue(String var1) {
        this.addValue(JsonNodeBuilders.aNumberBuilder(var1));
    }

    @Override
    public void trueValue() {
        this.addValue(JsonNodeBuilders.aTrueBuilder());
    }

    @Override
    public void stringValue(String var1) {
        this.addValue(JsonNodeBuilders.aStringBuilder(var1));
    }

    @Override
    public void falseValue() {
        this.addValue(JsonNodeBuilders.aFalseBuilder());
    }

    @Override
    public void nullValue() {
        this.addValue(JsonNodeBuilders.aNullBuilder());
    }

    private void addRootNode(JsonNodeBuilder<JsonRootNode> var1) {
        if (this.root == null) {
            this.root = var1;
        } else {
            this.addValue(var1);
        }
    }

    private void addValue(JsonNodeBuilder var1) {
        this.stack.peek().addNode(var1);
    }
}

