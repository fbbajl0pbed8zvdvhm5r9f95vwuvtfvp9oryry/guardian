package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelRotation;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class Variant {
    private final Identifier modelLocation;
    private final ModelRotation rotation;
    private final boolean uvLock;
    private final int weight;

    public Variant(Identifier var1, ModelRotation var2, boolean var3, int var4) {
        this.modelLocation = var1;
        this.rotation = var2;
        this.uvLock = var3;
        this.weight = var4;
    }

    public Identifier getIdentifier() {
        return this.modelLocation;
    }

    public ModelRotation getRotation() {
        return this.rotation;
    }

    public boolean getUvLock() {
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

        if (!(var1 instanceof Variant)) {
            return false;
        }

        Variant var2 = (Variant)var1;
        return this.modelLocation.equals(var2.modelLocation) && this.rotation == var2.rotation && this.uvLock == var2.uvLock;
    }

    @Override
    public int hashCode() {
        int var1 = this.modelLocation.hashCode();
        var1 = 31 * var1 + (this.rotation != null ? this.rotation.hashCode() : 0);
        return 31 * var1 + (this.uvLock ? 1 : 0);
    }
}

