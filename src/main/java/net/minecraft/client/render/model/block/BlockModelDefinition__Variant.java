package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.model.ModelRotation;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition__Variant {
    private final String name;
    private final Identifier location;
    private final ModelRotation rotation;
    private final boolean uvLock;

    public BlockModelDefinition__Variant(String var1, Identifier var2, ModelRotation var3, boolean var4) {
        this.name = var1;
        this.location = var2;
        this.rotation = var3;
        this.uvLock = var4;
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

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof BlockModelDefinition__Variant)) {
            return false;
        }

        BlockModelDefinition__Variant var2 = (BlockModelDefinition__Variant)var1;
        return this.location.equals(var2.location) && this.name.equals(var2.name) && this.rotation == var2.rotation && this.uvLock == var2.uvLock;
    }

    @Override
    public int hashCode() {
        int var1 = this.name.hashCode();
        var1 = 31 * var1 + this.location.hashCode();
        var1 = 31 * var1 + (this.rotation != null ? this.rotation.hashCode() : 0);
        return 31 * var1 + (this.uvLock ? 1 : 0);
    }
}

