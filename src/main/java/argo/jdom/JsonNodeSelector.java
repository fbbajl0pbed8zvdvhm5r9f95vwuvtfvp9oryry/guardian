package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonNodeSelector {
    final Functor valueGetter;

    JsonNodeSelector(Functor var1) {
        this.valueGetter = var1;
    }

    public boolean matches(Object var1) {
        return this.valueGetter.matchesNode(var1);
    }

    public Object getValue(Object var1) {
        return this.valueGetter.applyTo(var1);
    }

    public JsonNodeSelector with(JsonNodeSelector var1) {
        return new JsonNodeSelector(new ChainedFunctor(this, var1));
    }

    String shortForm() {
        return this.valueGetter.shortForm();
    }

    @Override
    public String toString() {
        return this.valueGetter.toString();
    }
}

