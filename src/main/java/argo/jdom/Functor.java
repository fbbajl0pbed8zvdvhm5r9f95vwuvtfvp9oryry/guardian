package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
interface Functor {
    boolean matchesNode(Object object);

    Object applyTo(Object object);

    String shortForm();
}

