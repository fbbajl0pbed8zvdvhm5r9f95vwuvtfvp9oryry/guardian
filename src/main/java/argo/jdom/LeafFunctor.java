package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
abstract class LeafFunctor<T, V> implements Functor<T, V> {
    @Override
    public final V applyTo(T var1) {
        if (!this.matchesNode((T)var1)) {
            throw JsonNodeDoesNotMatchChainedJsonNodeSelectorException.createJsonNodeDoesNotMatchJsonNodeSelectorException(this);
        } else {
            return this.typeSafeApplyTo((T)var1);
        }
    }

    protected abstract V typeSafeApplyTo(T object);
}

