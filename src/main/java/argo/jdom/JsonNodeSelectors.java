package argo.jdom;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonNodeSelectors {
    public static JsonNodeSelector aStringNode(Object... var0) {
        return chainOn(var0, new JsonNodeSelector(new JsonNodeSelectors__64509670()));
    }

    public static JsonNodeSelector aNullableNumber(Object... var0) {
        return chainOn(var0, new JsonNodeSelector(new JsonNodeSelectors__90389572()));
    }

    public static JsonNodeSelector aBooleanNode(Object... var0) {
        return chainOn(var0, new JsonNodeSelector(new JsonNodeSelectors__47159364()));
    }

    public static JsonNodeSelector anArrayNode(Object... var0) {
        return chainOn(var0, new JsonNodeSelector(new JsonNodeSelectors__59435135()));
    }

    public static JsonNodeSelector anObjectNode(Object... var0) {
        return chainOn(var0, new JsonNodeSelector(new JsonNodeSelectors__13412947()));
    }

    public static JsonNodeSelector aField(String var0) {
        return aField(JsonNodeFactories.string(var0));
    }

    public static JsonNodeSelector aField(JsonStringNode var0) {
        return new JsonNodeSelector(new JsonNodeSelectors__64730384(var0));
    }

    public static JsonNodeSelector anObjectNodeWithField(String var0) {
        return anObjectNode().with(aField(var0));
    }

    public static JsonNodeSelector anElement(int var0) {
        return new JsonNodeSelector(new JsonNodeSelectors__00522450(var0));
    }

    public static JsonNodeSelector anArrayNodeWithElement(int var0) {
        return anArrayNode().with(anElement(var0));
    }

    private static JsonNodeSelector chainOn(Object[] var0, JsonNodeSelector var1) {
        JsonNodeSelector var2 = var1;

        for (int var3 = var0.length - 1; var3 >= 0; var3--) {
            if (var0[var3] instanceof Integer) {
                var2 = chainedJsonNodeSelector(anArrayNodeWithElement((Integer)var0[var3]), var2);
            } else {
                if (!(var0[var3] instanceof String)) {
                    throw new IllegalArgumentException(
                        "Element ["
                            + var0[var3]
                            + "] of path elements"
                            + " ["
                            + Arrays.toString(var0)
                            + "] was of illegal type ["
                            + var0[var3].getClass().getCanonicalName()
                            + "]; only Integer and String are valid."
                    );
                }

                var2 = chainedJsonNodeSelector(anObjectNodeWithField((String)var0[var3]), var2);
            }
        }

        return var2;
    }

    private static JsonNodeSelector chainedJsonNodeSelector(JsonNodeSelector var0, JsonNodeSelector var1) {
        return new JsonNodeSelector(new ChainedFunctor(var0, var1));
    }
}

