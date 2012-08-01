package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
abstract class LeafFunctor implements Functor {
    @Override
    public final Object applyTo(Object var1) {
        if (!this.matchesNode(var1)) {
            throw JsonNodeDoesNotMatchChainedJsonNodeSelectorException.createJsonNodeDoesNotMatchJsonNodeSelectorException(this);
        } else {
            return this.typeSafeApplyTo(var1);
        }
    }

    protected abstract Object typeSafeApplyTo(Object object);
}

