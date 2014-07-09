package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition__Variant {
    private final Identifier location;
    private final ModelRotation rotation;
    private final boolean uvLock;
    private final int weight;

    public BlockModelDefinition__Variant(Identifier var1, ModelRotation var2, boolean var3, int var4) {
        this.location = var1;
        this.rotation = var2;
        this.uvLock = var3;
        this.weight = var4;
    }

    public Identifier getLocation() {
        return this.location;
    }

    public ModelRotation getRotation() {
        return this.rotation;
    }

    public boolean isUvLocked() {
        return this.uvLock;
    }

    public int getWeight() {
        return this.weight;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof BlockModelDefinition__Variant)) {
            return false;
        }

        BlockModelDefinition__Variant var2 = (BlockModelDefinition__Variant)var1;
        return this.location.equals(var2.location) && this.rotation == var2.rotation && this.uvLock == var2.uvLock;
    }

    @Override
    public int hashCode() {
        int var1 = this.location.hashCode();
        var1 = 31 * var1 + (this.rotation != null ? this.rotation.hashCode() : 0);
        return 31 * var1 + (this.uvLock ? 1 : 0);
    }
}

