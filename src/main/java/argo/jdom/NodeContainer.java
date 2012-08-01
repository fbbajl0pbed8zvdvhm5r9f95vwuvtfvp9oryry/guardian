package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
interface NodeContainer {
    void addNode(JsonNodeBuilder jsonNodeBuilder);

    void addField(JsonFieldBuilder jsonFieldBuilder);
}

