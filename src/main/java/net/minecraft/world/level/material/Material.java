package net.minecraft.world.level.material;

public final class Material {
    public static final Material PLANT;
    public static final Material DEPRECATED_NONSOLID;
    public static final Material DEPRECATED;
    private final MaterialColor color;
    private final boolean solidBlocking;

    public Material(MaterialColor materialColor, boolean bl) {
        this.color = materialColor;
        this.solidBlocking = bl;
    }

    public boolean isSolidBlocking() {
        return this.solidBlocking;
    }

    public MaterialColor getColor() {
        return this.color;
    }

    static {
        PLANT = new Material(MaterialColor.PLANT, false);
        DEPRECATED_NONSOLID = new Material(MaterialColor.NONE, false);
        DEPRECATED = new Material(MaterialColor.NONE, true);
    }
}

