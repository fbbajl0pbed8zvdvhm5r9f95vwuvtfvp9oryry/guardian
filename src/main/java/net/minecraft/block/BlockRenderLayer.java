package net.minecraft.block;

public enum BlockRenderLayer {
    field_9178("Solid"),
    CUTOUT_MIPPED("Mipped Cutout"),
    field_9174("Cutout"),
    field_9179("Translucent");

    private final String name;

    BlockRenderLayer(String string) {
        this.name = string;
    }

    @Override
    public String toString() {
        return this.name;
    }
}

