package net.minecraft.block.material;

public class LiquidMaterial extends Material {
    public LiquidMaterial(MapColor var1) {
        super(var1);
        this.setReplaceable();
        this.setDestroyOnPistonMove();
    }

    @Override
    public boolean isLiquid() {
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

