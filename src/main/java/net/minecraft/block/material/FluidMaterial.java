package net.minecraft.block.material;

public class FluidMaterial extends Material {
    public FluidMaterial(MaterialColor var1) {
        super(var1);
        this.setReplaceable();
        this.setNoPushing();
    }

    @Override
    public boolean isFluid() {
        return true;
    }

    @Override
    public boolean blocksMovement() {
        return false;
    }

    @Override
    public boolean isSolid() {
        return false;
    }
}

