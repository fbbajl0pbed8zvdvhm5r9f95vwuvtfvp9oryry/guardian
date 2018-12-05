package net.minecraft.block.material;

import net.minecraft.block.piston.PistonMoveBehavior;

public final class Material {
    public static final Material AIR = new Material.Builder(MapColor.AIR).notBlocksMotion().notTranslucent().notSolid().replaceable().build();
    public static final Material STRUCTURE_VOID = new Material.Builder(MapColor.AIR).notBlocksMotion().notTranslucent().notSolid().replaceable().build();
    public static final Material PORTAL = new Material.Builder(MapColor.AIR).notBlocksMotion().notTranslucent().notSolid().notMovable().build();
    public static final Material CARPET = new Material.Builder(MapColor.WEB).notBlocksMotion().notTranslucent().notSolid().flammable().build();
    public static final Material PLANT = new Material.Builder(MapColor.FOLIAGE).notBlocksMotion().notTranslucent().notSolid().destroyedWhenMoved().build();
    public static final Material WATER_PLANT = new Material.Builder(MapColor.WATER).notBlocksMotion().notTranslucent().notSolid().destroyedWhenMoved().build();
    public static final Material REPLACEABLE_PLANT = new Material.Builder(MapColor.FOLIAGE)
        .notBlocksMotion()
        .notTranslucent()
        .notSolid()
        .destroyedWhenMoved()
        .replaceable()
        .flammable()
        .build();
    public static final Material REPLACEABLE_WATER_PLANT = new Material.Builder(MapColor.WATER)
        .notBlocksMotion()
        .notTranslucent()
        .notSolid()
        .destroyedWhenMoved()
        .replaceable()
        .build();
    public static final Material WATER = new Material.Builder(MapColor.WATER)
        .notBlocksMotion()
        .notTranslucent()
        .notSolid()
        .destroyedWhenMoved()
        .replaceable()
        .liquid()
        .build();
    public static final Material BUBBLE_COLUMN = new Material.Builder(MapColor.WATER)
        .notBlocksMotion()
        .notTranslucent()
        .notSolid()
        .destroyedWhenMoved()
        .replaceable()
        .liquid()
        .build();
    public static final Material LAVA = new Material.Builder(MapColor.LAVA)
        .notBlocksMotion()
        .notTranslucent()
        .notSolid()
        .destroyedWhenMoved()
        .replaceable()
        .liquid()
        .build();
    public static final Material SNOW_LAYER = new Material.Builder(MapColor.WHITE)
        .notBlocksMotion()
        .notTranslucent()
        .notSolid()
        .destroyedWhenMoved()
        .replaceable()
        .toolRequired()
        .build();
    public static final Material FIRE = new Material.Builder(MapColor.AIR)
        .notBlocksMotion()
        .notTranslucent()
        .notSolid()
        .destroyedWhenMoved()
        .replaceable()
        .build();
    public static final Material DECORATION = new Material.Builder(MapColor.AIR).notBlocksMotion().notTranslucent().notSolid().destroyedWhenMoved().build();
    public static final Material COBWEB = new Material.Builder(MapColor.WEB).notBlocksMotion().notTranslucent().destroyedWhenMoved().toolRequired().build();
    public static final Material REDSTONE_LAMP = new Material.Builder(MapColor.AIR).build();
    public static final Material CLAY = new Material.Builder(MapColor.CLAY).build();
    public static final Material DIRT = new Material.Builder(MapColor.DIRT).build();
    public static final Material GRASS = new Material.Builder(MapColor.GRASS).build();
    public static final Material PACKED_ICE = new Material.Builder(MapColor.ICE).build();
    public static final Material SAND = new Material.Builder(MapColor.SAND).build();
    public static final Material SPONGE = new Material.Builder(MapColor.YELLOW).build();
    public static final Material f_90102680 = new Material.Builder(MapColor.PURPLE).build();
    public static final Material WOOD = new Material.Builder(MapColor.WOOD).flammable().build();
    public static final Material f_57532026 = new Material.Builder(MapColor.WOOD).flammable().destroyedWhenMoved().notBlocksMotion().build();
    public static final Material BARRIER = new Material.Builder(MapColor.WOOD).flammable().destroyedWhenMoved().build();
    public static final Material WOOL = new Material.Builder(MapColor.WEB).flammable().build();
    public static final Material TNT = new Material.Builder(MapColor.LAVA).flammable().notTranslucent().build();
    public static final Material LEAVES = new Material.Builder(MapColor.FOLIAGE).flammable().notTranslucent().destroyedWhenMoved().build();
    public static final Material GLASS = new Material.Builder(MapColor.AIR).notTranslucent().build();
    public static final Material ICE = new Material.Builder(MapColor.ICE).notTranslucent().build();
    public static final Material CACTUS = new Material.Builder(MapColor.FOLIAGE).notTranslucent().destroyedWhenMoved().build();
    public static final Material STONE = new Material.Builder(MapColor.STONE).toolRequired().build();
    public static final Material IRON = new Material.Builder(MapColor.IRON).toolRequired().build();
    public static final Material SNOW = new Material.Builder(MapColor.WHITE).toolRequired().build();
    public static final Material ANVIL = new Material.Builder(MapColor.IRON).toolRequired().notMovable().build();
    public static final Material f_99093477 = new Material.Builder(MapColor.AIR).toolRequired().notMovable().build();
    public static final Material PISTON = new Material.Builder(MapColor.STONE).notMovable().build();
    public static final Material CORAL = new Material.Builder(MapColor.FOLIAGE).destroyedWhenMoved().build();
    public static final Material PUMPKIN = new Material.Builder(MapColor.FOLIAGE).destroyedWhenMoved().build();
    public static final Material EGG = new Material.Builder(MapColor.FOLIAGE).destroyedWhenMoved().build();
    public static final Material CAKE = new Material.Builder(MapColor.AIR).destroyedWhenMoved().build();
    private final MapColor color;
    private final PistonMoveBehavior pistonMoveBehavior;
    private final boolean blocksMovement;
    private final boolean flammable;
    private final boolean toolNotRequired;
    private final boolean liquid;
    private final boolean translucent;
    private final boolean replaceable;
    private final boolean solid;

    public Material(
        MapColor mapColor, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, boolean bl7, PistonMoveBehavior pistonMoveBehavior
    ) {
        this.color = mapColor;
        this.liquid = bl;
        this.solid = bl2;
        this.blocksMovement = bl3;
        this.translucent = bl4;
        this.toolNotRequired = bl5;
        this.flammable = bl6;
        this.replaceable = bl7;
        this.pistonMoveBehavior = pistonMoveBehavior;
    }

    public boolean isLiquid() {
        return this.liquid;
    }

    public boolean isSolid() {
        return this.solid;
    }

    public boolean blocksMovement() {
        return this.blocksMovement;
    }

    public boolean isFlammable() {
        return this.flammable;
    }

    public boolean isReplaceable() {
        return this.replaceable;
    }

    public boolean isSolidBlocking() {
        return this.translucent;
    }

    public boolean isToolNotRequired() {
        return this.toolNotRequired;
    }

    public PistonMoveBehavior getPistonMoveBehavior() {
        return this.pistonMoveBehavior;
    }

    public MapColor getColor() {
        return this.color;
    }

    public static class Builder {
        private PistonMoveBehavior pistonMoveBehavior = PistonMoveBehavior.NORMAL;
        private boolean blocksMotion = true;
        private boolean flammable;
        private boolean toolNotRequired = true;
        private boolean liquid;
        private boolean replaceable;
        private boolean solid = true;
        private final MapColor color;
        private boolean translucent = true;

        public Builder(MapColor mapColor) {
            this.color = mapColor;
        }

        public Material.Builder liquid() {
            this.liquid = true;
            return this;
        }

        public Material.Builder notSolid() {
            this.solid = false;
            return this;
        }

        public Material.Builder notBlocksMotion() {
            this.blocksMotion = false;
            return this;
        }

        private Material.Builder notTranslucent() {
            this.translucent = false;
            return this;
        }

        protected Material.Builder toolRequired() {
            this.toolNotRequired = false;
            return this;
        }

        protected Material.Builder flammable() {
            this.flammable = true;
            return this;
        }

        public Material.Builder replaceable() {
            this.replaceable = true;
            return this;
        }

        protected Material.Builder destroyedWhenMoved() {
            this.pistonMoveBehavior = PistonMoveBehavior.DESTROY;
            return this;
        }

        protected Material.Builder notMovable() {
            this.pistonMoveBehavior = PistonMoveBehavior.BLOCK;
            return this;
        }

        public Material build() {
            return new Material(
                this.color,
                this.liquid,
                this.solid,
                this.blocksMotion,
                this.translucent,
                this.toolNotRequired,
                this.flammable,
                this.replaceable,
                this.pistonMoveBehavior
            );
        }
    }
}

