package net.minecraft.client.render;

public enum RenderLayer {
    SOLID("Solid"),
    CUTOUT_MIPPED("Mipped Cutout"),
    CUTOUT("Cutout"),
    TRANSLUCENT("Translucent");

    private final String name;

    RenderLayer(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}

