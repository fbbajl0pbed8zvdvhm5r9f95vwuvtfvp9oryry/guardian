package net.minecraft.util;

public class JsonIntSerializable {
    private int value;
    private JsonElementProvider jsonElementProvider;

    public int getValue() {
        return this.value;
    }

    public void setValue(int var1) {
        this.value = var1;
    }

    public JsonElementProvider getJsonElementProvider() {
        return this.jsonElementProvider;
    }

    public void setJsonElementProvider(JsonElementProvider var1) {
        this.jsonElementProvider = var1;
    }
}

