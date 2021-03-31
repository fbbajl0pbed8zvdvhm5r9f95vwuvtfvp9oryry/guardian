package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public final class EntityModelLayer {
    private final Identifier id;
    private final String name;

    public EntityModelLayer(Identifier id, String name) {
        this.id = id;
        this.name = name;
    }

    public Identifier getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof EntityModelLayer)) {
            return false;
        }

        EntityModelLayer entityModelLayer = (EntityModelLayer)other;
        return this.id.equals(entityModelLayer.id) && this.name.equals(entityModelLayer.name);
    }

    @Override
    public int hashCode() {
        int i = this.id.hashCode();
        return 31 * i + this.name.hashCode();
    }

    @Override
    public String toString() {
        return this.id + "#" + this.name;
    }
}

