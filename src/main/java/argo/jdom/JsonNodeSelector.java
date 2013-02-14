package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonNodeSelector<T, U> {
    final Functor<T, U> valueGetter;

    JsonNodeSelector(Functor<T, U> var1) {
        this.valueGetter = var1;
    }

    public boolean matches(T var1) {
        return this.valueGetter.matchesNode((T)var1);
    }

    public U getValue(T var1) {
        return this.valueGetter.applyTo((T)var1);
    }

    public <V> JsonNodeSelector<T, V> with(JsonNodeSelector<U, V> var1) {
        return new JsonNodeSelector<>(new ChainedFunctor<>(this, var1));
    }

    String shortForm() {
        return this.valueGetter.shortForm();
    }

    @Override
    public String toString() {
        return this.valueGetter.toString();
    }
}

