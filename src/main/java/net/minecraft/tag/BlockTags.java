package net.minecraft.tag;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.resource.Identifier;

public class BlockTags {
    private static TagCollection<Block> all = new TagCollection<>(identifier -> Optional.empty(), "", false, "");
    private static int resetCount;
    public static final Tag<Block> WOOL = register("wool");
    public static final Tag<Block> PLANKS = register("planks");
    public static final Tag<Block> STONE_BRICKS = register("stone_bricks");
    public static final Tag<Block> WOODEN_BUTTONS = register("wooden_buttons");
    public static final Tag<Block> BUTTONS = register("buttons");
    public static final Tag<Block> CARPETS = register("carpets");
    public static final Tag<Block> WOODEN_DOORS = register("wooden_doors");
    public static final Tag<Block> WOODEN_STAIRS = register("wooden_stairs");
    public static final Tag<Block> WOODEN_SLABS = register("wooden_slabs");
    public static final Tag<Block> WOODEN_FENCES = register("wooden_fences");
    public static final Tag<Block> WOODEN_PRESSURE_PLATES = register("wooden_pressure_plates");
    public static final Tag<Block> WOODEN_TRAPDOORS = register("wooden_trapdoors");
    public static final Tag<Block> DOORS = register("doors");
    public static final Tag<Block> SAPLINGS = register("saplings");
    public static final Tag<Block> LOGS = register("logs");
    public static final Tag<Block> DARK_OAK_LOGS = register("dark_oak_logs");
    public static final Tag<Block> OAK_LOGS = register("oak_logs");
    public static final Tag<Block> BIRCH_LOGS = register("birch_logs");
    public static final Tag<Block> ACACIA_LOGS = register("acacia_logs");
    public static final Tag<Block> JUNGLE_LOGS = register("jungle_logs");
    public static final Tag<Block> SPRUCE_LOGS = register("spruce_logs");
    public static final Tag<Block> BANNERS = register("banners");
    public static final Tag<Block> SAND = register("sand");
    public static final Tag<Block> STAIRS = register("stairs");
    public static final Tag<Block> SLABS = register("slabs");
    public static final Tag<Block> WALLS = register("walls");
    public static final Tag<Block> ANVIL = register("anvil");
    public static final Tag<Block> RAILS = register("rails");
    public static final Tag<Block> LEAVES = register("leaves");
    public static final Tag<Block> TRAPDOORS = register("trapdoors");
    public static final Tag<Block> SMALL_FLOWERS = register("small_flowers");
    public static final Tag<Block> BEDS = register("beds");
    public static final Tag<Block> FENCES = register("fences");
    public static final Tag<Block> FLOWER_POTS = register("flower_pots");
    public static final Tag<Block> ENDERMAN_HOLDABLE = register("enderman_holdable");
    public static final Tag<Block> ICE = register("ice");
    public static final Tag<Block> VALID_SPAWN = register("valid_spawn");
    public static final Tag<Block> IMPERMEABLE = register("impermeable");
    public static final Tag<Block> UNDERWATER_BONEMEALS = register("underwater_bonemeals");
    public static final Tag<Block> CORAL_BLOCKS = register("coral_blocks");
    public static final Tag<Block> WALL_CORALS = register("wall_corals");
    public static final Tag<Block> CORAL_PLANTS = register("coral_plants");
    public static final Tag<Block> CORALS = register("corals");
    public static final Tag<Block> BAMBOO_PLANTABLE_ON = register("bamboo_plantable_on");
    public static final Tag<Block> DIRT_LIKE = register("dirt_like");
    public static final Tag<Block> STANDING_SIGNS = register("standing_signs");
    public static final Tag<Block> WALL_SIGNS = register("wall_signs");
    public static final Tag<Block> SIGNS = register("signs");
    public static final Tag<Block> DRAGON_IMMUNE = register("dragon_immune");
    public static final Tag<Block> WITHER_IMMUNE = register("wither_immune");
    public static final Tag<Block> UNEMPLOYED_POI = register("unemployed_poi");
    public static final Tag<Block> ARMORER_POI = register("armorer_poi");
    public static final Tag<Block> BUTCHER_POI = register("butcher_poi");
    public static final Tag<Block> CARTOGRAPHER_POI = register("cartographer_poi");
    public static final Tag<Block> CLERIC_POI = register("cleric_poi");
    public static final Tag<Block> FARMER_POI = register("farmer_poi");
    public static final Tag<Block> FISHERMAN_POI = register("fisherman_poi");
    public static final Tag<Block> FLETCHER_POI = register("fletcher_poi");
    public static final Tag<Block> LEATHERWORKER_POI = register("leatherworker_poi");
    public static final Tag<Block> LIBRARIAN_POI = register("librarian_poi");
    public static final Tag<Block> MASON_POI = register("mason_poi");
    public static final Tag<Block> NITWIT_POI = register("nitwit_poi");
    public static final Tag<Block> SHEPHERD_POI = register("shepherd_poi");
    public static final Tag<Block> TOOLSMITH_POI = register("toolsmith_poi");
    public static final Tag<Block> WEAPONSMITH_POI = register("weaponsmith_poi");
    public static final Tag<Block> JOB_SITE_POI = register("job_site_poi");
    public static final Tag<Block> MEETING_SITE_POI = register("meeting_site_poi");
    public static final Tag<Block> POINTS_OF_INTEREST = register("points_of_interest");

    public static void reset(TagCollection<Block> tagCollection) {
        all = tagCollection;
        resetCount++;
    }

    public static TagCollection<Block> getAll() {
        return all;
    }

    private static Tag<Block> register(String string) {
        return new BlockTags.BlockTag(new Identifier(string));
    }

    static class BlockTag extends Tag<Block> {
        private int lastResetCount = -1;
        private Tag<Block> delegate;

        public BlockTag(Identifier identifier) {
            super(identifier);
        }

        public boolean contains(Block block) {
            if (this.lastResetCount != BlockTags.resetCount) {
                this.delegate = BlockTags.all.getOrEmpty(this.getId());
                this.lastResetCount = BlockTags.resetCount;
            }

            return this.delegate.contains(block);
        }

        @Override
        public Collection<Block> values() {
            if (this.lastResetCount != BlockTags.resetCount) {
                this.delegate = BlockTags.all.getOrEmpty(this.getId());
                this.lastResetCount = BlockTags.resetCount;
            }

            return this.delegate.values();
        }

        @Override
        public Collection<Tag.Entry<Block>> entries() {
            if (this.lastResetCount != BlockTags.resetCount) {
                this.delegate = BlockTags.all.getOrEmpty(this.getId());
                this.lastResetCount = BlockTags.resetCount;
            }

            return this.delegate.entries();
        }
    }
}

