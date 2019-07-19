package net.minecraft.world.entity.ai.village.poi;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public class PoiType {
    private static final Predicate<PoiType> ALL_JOBS = (poiType) -> {
        return ((Set)Registry.VILLAGER_PROFESSION.stream().map(VillagerProfession::getJobPoiType).collect(Collectors.toSet())).contains(poiType);
    };
    public static final Predicate<PoiType> ALL = (poiType) -> {
        return true;
    };
    private static final Set<BlockState> BEDS;
    private static final Map<BlockState, PoiType> TYPE_BY_STATE;
    public static final PoiType UNEMPLOYED;
    public static final PoiType ARMORER;
    public static final PoiType BUTCHER;
    public static final PoiType CARTOGRAPHER;
    public static final PoiType CLERIC;
    public static final PoiType FARMER;
    public static final PoiType FISHERMAN;
    public static final PoiType FLETCHER;
    public static final PoiType LEATHERWORKER;
    public static final PoiType LIBRARIAN;
    public static final PoiType MASON;
    public static final PoiType NITWIT;
    public static final PoiType SHEPHERD;
    public static final PoiType TOOLSMITH;
    public static final PoiType WEAPONSMITH;
    public static final PoiType HOME;
    public static final PoiType MEETING;
    private final String name;
    private final Set<BlockState> matchingStates;
    private final int maxTickets;
    @Nullable
    private final SoundEvent soundEvent;
    private final Predicate<PoiType> predicate;
    private final int validRange;

    private static Set<BlockState> getBlockStates(Block block) {
        return ImmutableSet.copyOf((Collection)block.getStateDefinition().getPossibleStates());
    }

    private PoiType(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, Predicate<PoiType> predicate, int j) {
        this.name = string;
        this.matchingStates = ImmutableSet.copyOf((Collection)set);
        this.maxTickets = i;
        this.soundEvent = soundEvent;
        this.predicate = predicate;
        this.validRange = j;
    }

    private PoiType(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, int j) {
        this.name = string;
        this.matchingStates = ImmutableSet.copyOf((Collection)set);
        this.maxTickets = i;
        this.soundEvent = soundEvent;
        this.predicate = (poiType) -> {
            return poiType == this;
        };
        this.validRange = j;
    }

    public int getMaxTickets() {
        return this.maxTickets;
    }

    public Predicate<PoiType> getPredicate() {
        return this.predicate;
    }

    public int getValidRange() {
        return this.validRange;
    }

    public String toString() {
        return this.name;
    }

    @Nullable
    public SoundEvent getUseSound() {
        return this.soundEvent;
    }

    private static PoiType register(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, int j) {
        return registerBlockStates((PoiType)Registry.POINT_OF_INTEREST_TYPE.register(new ResourceLocation(string), new PoiType(string, set, i, soundEvent, j)));
    }

    private static PoiType register(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, Predicate<PoiType> predicate, int j) {
        return registerBlockStates((PoiType)Registry.POINT_OF_INTEREST_TYPE.register(new ResourceLocation(string), new PoiType(string, set, i, soundEvent, predicate, j)));
    }

    private static PoiType registerBlockStates(PoiType poiType) {
        poiType.matchingStates.forEach((blockState) -> {
            PoiType poiType2 = (PoiType)TYPE_BY_STATE.put(blockState, poiType);
            if (poiType2 != null) {
                throw new IllegalStateException(String.format("%s is defined in too many tags", blockState));
            }
        });
        return poiType;
    }

    public static Optional<PoiType> forState(BlockState blockState) {
        return Optional.ofNullable(TYPE_BY_STATE.get(blockState));
    }

    public static Stream<BlockState> allPoiStates() {
        return TYPE_BY_STATE.keySet().stream();
    }

    static {
        BEDS = (Set)ImmutableList.of(Blocks.RED_BED, Blocks.BLACK_BED, Blocks.BLUE_BED, Blocks.BROWN_BED, Blocks.CYAN_BED, Blocks.GRAY_BED, Blocks.GREEN_BED, Blocks.LIGHT_BLUE_BED, Blocks.LIGHT_GRAY_BED, Blocks.LIME_BED, Blocks.MAGENTA_BED, Blocks.ORANGE_BED, Blocks.PINK_BED, Blocks.PURPLE_BED, Blocks.WHITE_BED, Blocks.YELLOW_BED).stream().flatMap((block) -> {
            return block.getStateDefinition().getPossibleStates().stream();
        }).filter((blockState) -> {
            return blockState.getValue(BedBlock.PART) == BedPart.HEAD;
        }).collect(ImmutableSet.toImmutableSet());
        TYPE_BY_STATE = Maps.newHashMap();
        UNEMPLOYED = register("unemployed", ImmutableSet.of(), 1, (SoundEvent)null, ALL_JOBS, 1);
        ARMORER = register("armorer", getBlockStates(Blocks.BLAST_FURNACE), 1, SoundEvents.VILLAGER_WORK_ARMORER, 1);
        BUTCHER = register("butcher", getBlockStates(Blocks.SMOKER), 1, SoundEvents.VILLAGER_WORK_BUTCHER, 1);
        CARTOGRAPHER = register("cartographer", getBlockStates(Blocks.CARTOGRAPHY_TABLE), 1, SoundEvents.VILLAGER_WORK_CARTOGRAPHER, 1);
        CLERIC = register("cleric", getBlockStates(Blocks.BREWING_STAND), 1, SoundEvents.VILLAGER_WORK_CLERIC, 1);
        FARMER = register("farmer", getBlockStates(Blocks.COMPOSTER), 1, SoundEvents.VILLAGER_WORK_FARMER, 1);
        FISHERMAN = register("fisherman", getBlockStates(Blocks.BARREL), 1, SoundEvents.VILLAGER_WORK_FISHERMAN, 1);
        FLETCHER = register("fletcher", getBlockStates(Blocks.FLETCHING_TABLE), 1, SoundEvents.VILLAGER_WORK_FLETCHER, 1);
        LEATHERWORKER = register("leatherworker", getBlockStates(Blocks.CAULDRON), 1, SoundEvents.VILLAGER_WORK_LEATHERWORKER, 1);
        LIBRARIAN = register("librarian", getBlockStates(Blocks.LECTERN), 1, SoundEvents.VILLAGER_WORK_LIBRARIAN, 1);
        MASON = register("mason", getBlockStates(Blocks.STONECUTTER), 1, SoundEvents.VILLAGER_WORK_MASON, 1);
        NITWIT = register("nitwit", ImmutableSet.of(), 1, (SoundEvent)null, 1);
        SHEPHERD = register("shepherd", getBlockStates(Blocks.LOOM), 1, SoundEvents.VILLAGER_WORK_SHEPHERD, 1);
        TOOLSMITH = register("toolsmith", getBlockStates(Blocks.SMITHING_TABLE), 1, SoundEvents.VILLAGER_WORK_TOOLSMITH, 1);
        WEAPONSMITH = register("weaponsmith", getBlockStates(Blocks.GRINDSTONE), 1, SoundEvents.VILLAGER_WORK_WEAPONSMITH, 1);
        HOME = register("home", BEDS, 1, (SoundEvent)null, 1);
        MEETING = register("meeting", getBlockStates(Blocks.BELL), 32, (SoundEvent)null, 6);
    }
}

