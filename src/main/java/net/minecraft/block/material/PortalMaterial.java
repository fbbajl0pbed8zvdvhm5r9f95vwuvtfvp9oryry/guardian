package net.minecraft.block.material;

public class PortalMaterial extends Material {
    public PortalMaterial(MapColor var1) {
        super(var1);
    }

    @Override
    public boolean isSolid() {
        return false;
    }

    @Override
    public boolean isOpaque() {
        return false;
    }

    @Override
    public boolean blocksMovement() {
        return false;
    }
}

