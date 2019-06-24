package net.minecraft.block;

public enum BlockRenderLayer {
    SOLID("Solid"),
    CUTOUT_MIPPED("Mipped Cutout"),
    CUTOUT("Cutout"),
    TRANSLUCENT("Translucent");

    private final String name;

    BlockRenderLayer(String string) {
        this.name = string;
    }

    @Override
    public String toString() {
        return this.name;
    }
}

