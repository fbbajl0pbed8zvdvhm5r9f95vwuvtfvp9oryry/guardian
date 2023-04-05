package net.minecraft.world.level.material;

public final class Material {
    public static final Material PLANT;
    public static final Material SAND;
    public static final Material WOOD;
    public static final Material STONE;
    public static final Material GLASS;
    public static final Material DEPRECATED_REPLACEABLE;
    public static final Material DEPRECATED_NONSOLID;
    public static final Material DEPRECATED_NOCOLLIDER;
    public static final Material DEPRECATED_NOTSOLIDBLOCKING;
    public static final Material DEPRECATED_NOCOLLIDER_NONSOLIDBLOCKING;
    public static final Material DEPRECATED_NOCOLLIDER_NONSOLID;
    public static final Material DEPRECATED;
    private final MaterialColor color;
    private final boolean blocksMotion;
    private final boolean solidBlocking;
    private final boolean replaceable;
    private final boolean solid;

    public Material(MaterialColor materialColor, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        this.color = materialColor;
        this.solid = bl;
        this.blocksMotion = bl2;
        this.solidBlocking = bl3;
        this.replaceable = bl4;
    }

    public boolean isSolid() {
        return this.solid;
    }

    public boolean blocksMotion() {
        return this.blocksMotion;
    }

    public boolean isReplaceable() {
        return this.replaceable;
    }

    public boolean isSolidBlocking() {
        return this.solidBlocking;
    }

    public MaterialColor getColor() {
        return this.color;
    }

    static {
        PLANT = (new Builder(MaterialColor.PLANT)).noCollider().notSolidBlocking().nonSolid().build();
        SAND = (new Builder(MaterialColor.SAND)).build();
        WOOD = (new Builder(MaterialColor.WOOD)).build();
        STONE = (new Builder(MaterialColor.STONE)).build();
        GLASS = (new Builder(MaterialColor.NONE)).notSolidBlocking().build();
        DEPRECATED_REPLACEABLE = (new Builder(MaterialColor.NONE)).noCollider().notSolidBlocking().nonSolid().replaceable().build();
        DEPRECATED_NONSOLID = (new Builder(MaterialColor.NONE)).noCollider().notSolidBlocking().nonSolid().build();
        DEPRECATED_NOCOLLIDER = (new Builder(MaterialColor.NONE)).noCollider().build();
        DEPRECATED_NOTSOLIDBLOCKING = (new Builder(MaterialColor.NONE)).notSolidBlocking().build();
        DEPRECATED_NOCOLLIDER_NONSOLIDBLOCKING = (new Builder(MaterialColor.NONE)).noCollider().notSolidBlocking().build();
        DEPRECATED_NOCOLLIDER_NONSOLID = (new Builder(MaterialColor.NONE)).nonSolid().noCollider().build();
        DEPRECATED = (new Builder(MaterialColor.NONE)).build();
    }

    public static class Builder {
        private boolean blocksMotion = true;
        private boolean replaceable;
        private boolean solid = true;
        private final MaterialColor color;
        private boolean solidBlocking = true;

        public Builder(MaterialColor materialColor) {
            this.color = materialColor;
        }

        public Builder nonSolid() {
            this.solid = false;
            return this;
        }

        public Builder noCollider() {
            this.blocksMotion = false;
            return this;
        }

        Builder notSolidBlocking() {
            this.solidBlocking = false;
            return this;
        }

        public Builder replaceable() {
            this.replaceable = true;
            return this;
        }

        public Material build() {
            return new Material(this.color, this.solid, this.blocksMotion, this.solidBlocking, this.replaceable);
        }
    }
}

