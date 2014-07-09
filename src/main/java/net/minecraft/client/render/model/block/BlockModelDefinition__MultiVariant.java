package net.minecraft.client.render.model.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition__MultiVariant {
    private final String name;
    private final List variants;

    public BlockModelDefinition__MultiVariant(String var1, List var2) {
        this.name = var1;
        this.variants = var2;
    }

    public List getVariants() {
        return this.variants;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof BlockModelDefinition__MultiVariant)) {
            return false;
        }

        BlockModelDefinition__MultiVariant var2 = (BlockModelDefinition__MultiVariant)var1;
        return !this.name.equals(var2.name) ? false : this.variants.equals(var2.variants);
    }

    @Override
    public int hashCode() {
        int var1 = this.name.hashCode();
        return 31 * var1 + this.variants.hashCode();
    }
}

