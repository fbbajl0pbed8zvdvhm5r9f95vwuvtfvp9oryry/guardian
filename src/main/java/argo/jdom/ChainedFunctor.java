package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class ChainedFunctor<T, U, V> implements Functor<T, V> {
    private final JsonNodeSelector<T, U> parentJsonNodeSelector;
    private final JsonNodeSelector<U, V> childJsonNodeSelector;

    ChainedFunctor(JsonNodeSelector<T, U> var1, JsonNodeSelector<U, V> var2) {
        this.parentJsonNodeSelector = var1;
        this.childJsonNodeSelector = var2;
    }

    @Override
    public boolean matchesNode(T var1) {
        return this.parentJsonNodeSelector.matches((T)var1) && this.childJsonNodeSelector.matches(this.parentJsonNodeSelector.getValue((T)var1));
    }

    @Override
    public V applyTo(T var1) {
        Object var2;
        try {
            var2 = this.parentJsonNodeSelector.getValue((T)var1);
        } catch (JsonNodeDoesNotMatchChainedJsonNodeSelectorException var6) {
            throw JsonNodeDoesNotMatchChainedJsonNodeSelectorException.createUnchainedJsonNodeDoesNotMatchJsonNodeSelectorException(
                var6, this.parentJsonNodeSelector
            );
        }

        try {
            return this.childJsonNodeSelector.getValue((U)var2);
        } catch (JsonNodeDoesNotMatchChainedJsonNodeSelectorException var5) {
            throw JsonNodeDoesNotMatchChainedJsonNodeSelectorException.createChainedJsonNodeDoesNotMatchJsonNodeSelectorException(
                var5, this.parentJsonNodeSelector
            );
        }
    }

    @Override
    public String shortForm() {
        return this.childJsonNodeSelector.shortForm();
    }

    @Override
    public String toString() {
        return this.parentJsonNodeSelector.toString() + ", with " + this.childJsonNodeSelector.toString();
    }
}

