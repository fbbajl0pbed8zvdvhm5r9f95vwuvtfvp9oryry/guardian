package net.minecraft.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public record MaterialMapper(Identifier sheet, String prefix) {
    public Material apply(final Identifier path) {
        return new Material(this.sheet, path.withPrefix(this.prefix + "/"));
    }

    public Material defaultNamespaceApply(final String path) {
        return this.apply(Identifier.withDefaultNamespace(path));
    }
}

