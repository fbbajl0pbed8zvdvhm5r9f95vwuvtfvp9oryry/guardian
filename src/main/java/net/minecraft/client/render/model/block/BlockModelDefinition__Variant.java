package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.ModelRotation;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition__Variant {
    private final String name;
    private final String parent;
    private final ModelRotation rotation;

    public BlockModelDefinition__Variant(String var1, String var2, ModelRotation var3) {
        this.name = var1;
        this.parent = var2;
        this.rotation = var3;
    }

    public String getName() {
        return this.name;
    }

    public String getParent() {
        return this.parent;
    }

    public ModelRotation getRotation() {
        return this.rotation;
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
        return this.parent.equals(var2.parent) && this.name.equals(var2.name) && this.rotation == var2.rotation;
    }

    @Override
    public int hashCode() {
        return 961 * this.name.hashCode() + 31 * this.parent.hashCode() + this.rotation.hashCode();
    }
}

