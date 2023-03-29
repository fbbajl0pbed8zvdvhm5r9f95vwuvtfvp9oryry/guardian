package net.minecraft.world.level.material;

public final class Material {
    public static final Material AIR;
    public static final Material STRUCTURAL_AIR;
    public static final Material PORTAL;
    public static final Material CLOTH_DECORATION;
    public static final Material PLANT;
    public static final Material WATER_PLANT;
    public static final Material REPLACEABLE_PLANT;
    public static final Material REPLACEABLE_FIREPROOF_PLANT;
    public static final Material REPLACEABLE_WATER_PLANT;
    public static final Material WATER;
    public static final Material BUBBLE_COLUMN;
    public static final Material LAVA;
    public static final Material TOP_SNOW;
    public static final Material FIRE;
    public static final Material DECORATION;
    public static final Material WEB;
    public static final Material SCULK;
    public static final Material BUILDABLE_GLASS;
    public static final Material CLAY;
    public static final Material DIRT;
    public static final Material GRASS;
    public static final Material ICE_SOLID;
    public static final Material SAND;
    public static final Material SPONGE;
    public static final Material SHULKER_SHELL;
    public static final Material WOOD;
    public static final Material BAMBOO_SAPLING;
    public static final Material BAMBOO;
    public static final Material WOOL;
    public static final Material EXPLOSIVE;
    public static final Material LEAVES;
    public static final Material GLASS;
    public static final Material ICE;
    public static final Material CACTUS;
    public static final Material STONE;
    public static final Material METAL;
    public static final Material SNOW;
    public static final Material HEAVY_METAL;
    public static final Material BARRIER;
    public static final Material PISTON;
    public static final Material MOSS;
    public static final Material VEGETABLE;
    public static final Material EGG;
    public static final Material STRONG_EGG;
    public static final Material CAKE;
    public static final Material AMETHYST;
    public static final Material POWDER_SNOW;
    public static final Material FROGSPAWN;
    public static final Material FROGLIGHT;
    public static final Material DECORATED_POT;
    private final MaterialColor color;
    private final boolean blocksMotion;
    private final boolean liquid;
    private final boolean solidBlocking;
    private final boolean replaceable;
    private final boolean solid;

    public Material(MaterialColor materialColor, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5) {
        this.color = materialColor;
        this.liquid = bl;
        this.solid = bl2;
        this.blocksMotion = bl3;
        this.solidBlocking = bl4;
        this.replaceable = bl5;
    }

    public boolean isLiquid() {
        return this.liquid;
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
        AIR = (new Builder(MaterialColor.NONE)).noCollider().notSolidBlocking().nonSolid().replaceable().build();
        STRUCTURAL_AIR = (new Builder(MaterialColor.NONE)).noCollider().notSolidBlocking().nonSolid().replaceable().build();
        PORTAL = (new Builder(MaterialColor.NONE)).noCollider().notSolidBlocking().nonSolid().build();
        CLOTH_DECORATION = (new Builder(MaterialColor.WOOL)).noCollider().notSolidBlocking().nonSolid().build();
        PLANT = (new Builder(MaterialColor.PLANT)).noCollider().notSolidBlocking().nonSolid().build();
        WATER_PLANT = (new Builder(MaterialColor.WATER)).noCollider().notSolidBlocking().nonSolid().build();
        REPLACEABLE_PLANT = (new Builder(MaterialColor.PLANT)).noCollider().notSolidBlocking().nonSolid().replaceable().build();
        REPLACEABLE_FIREPROOF_PLANT = (new Builder(MaterialColor.PLANT)).noCollider().notSolidBlocking().nonSolid().replaceable().build();
        REPLACEABLE_WATER_PLANT = (new Builder(MaterialColor.WATER)).noCollider().notSolidBlocking().nonSolid().replaceable().build();
        WATER = (new Builder(MaterialColor.WATER)).noCollider().notSolidBlocking().nonSolid().replaceable().liquid().build();
        BUBBLE_COLUMN = (new Builder(MaterialColor.WATER)).noCollider().notSolidBlocking().nonSolid().replaceable().liquid().build();
        LAVA = (new Builder(MaterialColor.FIRE)).noCollider().notSolidBlocking().nonSolid().replaceable().liquid().build();
        TOP_SNOW = (new Builder(MaterialColor.SNOW)).noCollider().notSolidBlocking().nonSolid().replaceable().build();
        FIRE = (new Builder(MaterialColor.NONE)).noCollider().notSolidBlocking().nonSolid().replaceable().build();
        DECORATION = (new Builder(MaterialColor.NONE)).noCollider().notSolidBlocking().nonSolid().build();
        WEB = (new Builder(MaterialColor.WOOL)).noCollider().notSolidBlocking().build();
        SCULK = (new Builder(MaterialColor.COLOR_BLACK)).build();
        BUILDABLE_GLASS = (new Builder(MaterialColor.NONE)).build();
        CLAY = (new Builder(MaterialColor.CLAY)).build();
        DIRT = (new Builder(MaterialColor.DIRT)).build();
        GRASS = (new Builder(MaterialColor.GRASS)).build();
        ICE_SOLID = (new Builder(MaterialColor.ICE)).build();
        SAND = (new Builder(MaterialColor.SAND)).build();
        SPONGE = (new Builder(MaterialColor.COLOR_YELLOW)).build();
        SHULKER_SHELL = (new Builder(MaterialColor.COLOR_PURPLE)).build();
        WOOD = (new Builder(MaterialColor.WOOD)).build();
        BAMBOO_SAPLING = (new Builder(MaterialColor.WOOD)).noCollider().build();
        BAMBOO = (new Builder(MaterialColor.WOOD)).build();
        WOOL = (new Builder(MaterialColor.WOOL)).build();
        EXPLOSIVE = (new Builder(MaterialColor.FIRE)).notSolidBlocking().build();
        LEAVES = (new Builder(MaterialColor.PLANT)).notSolidBlocking().build();
        GLASS = (new Builder(MaterialColor.NONE)).notSolidBlocking().build();
        ICE = (new Builder(MaterialColor.ICE)).notSolidBlocking().build();
        CACTUS = (new Builder(MaterialColor.PLANT)).notSolidBlocking().build();
        STONE = (new Builder(MaterialColor.STONE)).build();
        METAL = (new Builder(MaterialColor.METAL)).build();
        SNOW = (new Builder(MaterialColor.SNOW)).build();
        HEAVY_METAL = (new Builder(MaterialColor.METAL)).build();
        BARRIER = (new Builder(MaterialColor.NONE)).build();
        PISTON = (new Builder(MaterialColor.STONE)).build();
        MOSS = (new Builder(MaterialColor.PLANT)).build();
        VEGETABLE = (new Builder(MaterialColor.PLANT)).build();
        EGG = (new Builder(MaterialColor.PLANT)).build();
        STRONG_EGG = (new Builder(MaterialColor.PLANT)).build();
        CAKE = (new Builder(MaterialColor.NONE)).build();
        AMETHYST = (new Builder(MaterialColor.COLOR_PURPLE)).build();
        POWDER_SNOW = (new Builder(MaterialColor.SNOW)).nonSolid().noCollider().build();
        FROGSPAWN = (new Builder(MaterialColor.WATER)).noCollider().notSolidBlocking().nonSolid().build();
        FROGLIGHT = (new Builder(MaterialColor.NONE)).build();
        DECORATED_POT = (new Builder(MaterialColor.TERRACOTTA_RED)).build();
    }

    public static class Builder {
        private boolean blocksMotion = true;
        private boolean liquid;
        private boolean replaceable;
        private boolean solid = true;
        private final MaterialColor color;
        private boolean solidBlocking = true;

        public Builder(MaterialColor materialColor) {
            this.color = materialColor;
        }

        public Builder liquid() {
            this.liquid = true;
            return this;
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
            return new Material(this.color, this.liquid, this.solid, this.blocksMotion, this.solidBlocking, this.replaceable);
        }
    }
}

