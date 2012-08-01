package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;

final class CobwebMaterial extends Material {
    CobwebMaterial(MaterialColor var1) {
        super(var1);
    }

    @Override
    public boolean blocksMovement() {
        return false;
    }
}

