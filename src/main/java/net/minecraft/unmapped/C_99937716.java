package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BedPart;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.registry.Registry;

public class C_99937716 {
    private static final Predicate<C_99937716> f_70098276 = c_99937716 -> Registry.VILLAGER_PROFESSION
        .stream()
        .map(C_12106340::m_64651906)
        .collect(Collectors.toSet())
        .contains(c_99937716);
    public static final Predicate<C_99937716> f_83270137 = c_99937716 -> true;
    private static final Set<BlockState> f_75869669 = ImmutableList.of(
            Blocks.RED_BED,
            Blocks.BLACK_BED,
            Blocks.BLUE_BED,
            Blocks.BROWN_BED,
            Blocks.CYAN_BED,
            Blocks.GRAY_BED,
            Blocks.GREEN_BED,
            Blocks.LIGHT_BLUE_BED,
            Blocks.LIGHT_GRAY_BED,
            Blocks.LIME_BED,
            Blocks.MAGENTA_BED,
            Blocks.ORANGE_BED,
            Blocks.PINK_BED,
            Blocks.PURPLE_BED,
            Blocks.WHITE_BED,
            Blocks.YELLOW_BED
        )
        .stream()
        .flatMap(block -> block.stateDefinition().all().stream())
        .filter(blockState -> blockState.get(BedBlock.PART) == BedPart.HEAD)
        .collect(ImmutableSet.toImmutableSet());
    private static final Map<BlockState, C_99937716> f_14148283 = Maps.newHashMap();
    public static final C_99937716 UNEMPLOYED = m_01596398("unemployed", ImmutableSet.of(), 1, null, f_70098276, 1);
    public static final C_99937716 ARMORER = m_11391333("armorer", m_70472076(Blocks.BLAST_FURNACE), 1, SoundEvents.ENTITY_VILLAGER_WORK_ARMORER, 1);
    public static final C_99937716 BUTCHER = m_11391333("butcher", m_70472076(Blocks.SMOKER), 1, SoundEvents.ENTITY_VILLAGER_WORK_BUTCHER, 1);
    public static final C_99937716 CARTOGRAPHER = m_11391333(
        "cartographer", m_70472076(Blocks.CARTOGRAPHY_TABLE), 1, SoundEvents.ENTITY_VILLAGER_WORK_CARTOGRAPHER, 1
    );
    public static final C_99937716 CLERIC = m_11391333("cleric", m_70472076(Blocks.BREWING_STAND), 1, SoundEvents.ENTITY_VILLAGER_WORK_CLERIC, 1);
    public static final C_99937716 FARMER = m_11391333("farmer", m_70472076(Blocks.COMPOSTER), 1, SoundEvents.ENTITY_VILLAGER_WORK_FARMER, 1);
    public static final C_99937716 FISHERMAN = m_11391333("fisherman", m_70472076(Blocks.BARREL), 1, SoundEvents.ENTITY_VILLAGER_WORK_FISHERMAN, 1);
    public static final C_99937716 FLETCHER = m_11391333("fletcher", m_70472076(Blocks.FLETCHING_TABLE), 1, SoundEvents.ENTITY_VILLAGER_WORK_FLETCHER, 1);
    public static final C_99937716 LEATHERWORKER = m_11391333(
        "leatherworker", m_70472076(Blocks.CAULDRON), 1, SoundEvents.ENTITY_VILLAGER_WORK_LEATHERWORKER, 1
    );
    public static final C_99937716 LIBRARIAN = m_11391333("librarian", m_70472076(Blocks.LECTERN), 1, SoundEvents.ENTITY_VILLAGER_WORK_LIBRARIAN, 1);
    public static final C_99937716 MASON = m_11391333("mason", m_70472076(Blocks.STONECUTTER), 1, SoundEvents.ENTITY_VILLAGER_WORK_MASON, 1);
    public static final C_99937716 NITWIT = m_11391333("nitwit", ImmutableSet.of(), 1, null, 1);
    public static final C_99937716 SHEPHERD = m_11391333("shepherd", m_70472076(Blocks.LOOM), 1, SoundEvents.ENTITY_VILLAGER_WORK_SHEPHERD, 1);
    public static final C_99937716 TOOLSMITH = m_11391333("toolsmith", m_70472076(Blocks.SMITHING_TABLE), 1, SoundEvents.ENTITY_VILLAGER_WORK_TOOLSMITH, 1);
    public static final C_99937716 WEAPONSMITH = m_11391333("weaponsmith", m_70472076(Blocks.GRINDSTONE), 1, SoundEvents.ENTITY_VILLAGER_WORK_WEAPONSMITH, 1);
    public static final C_99937716 HOME = m_11391333("home", f_75869669, 1, null, 1);
    public static final C_99937716 MEETING = m_11391333("meeting", m_70472076(Blocks.BELL), 32, null, 6);
    private final String f_53077624;
    private final Set<BlockState> f_92472437;
    private final int f_88134629;
    @Nullable
    private final SoundEvent f_98852224;
    private final Predicate<C_99937716> f_77043731;
    private final int f_10414358;

    private static Set<BlockState> m_70472076(Block block) {
        return ImmutableSet.copyOf(block.stateDefinition().all());
    }

    private C_99937716(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, Predicate<C_99937716> predicate, int j) {
        this.f_53077624 = string;
        this.f_92472437 = ImmutableSet.copyOf(set);
        this.f_88134629 = i;
        this.f_98852224 = soundEvent;
        this.f_77043731 = predicate;
        this.f_10414358 = j;
    }

    private C_99937716(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, int j) {
        this.f_53077624 = string;
        this.f_92472437 = ImmutableSet.copyOf(set);
        this.f_88134629 = i;
        this.f_98852224 = soundEvent;
        this.f_77043731 = c_99937716 -> c_99937716 == this;
        this.f_10414358 = j;
    }

    public int m_09285342() {
        return this.f_88134629;
    }

    public Predicate<C_99937716> m_07288650() {
        return this.f_77043731;
    }

    public int m_57448681() {
        return this.f_10414358;
    }

    @Override
    public String toString() {
        return this.f_53077624;
    }

    @Nullable
    public SoundEvent m_59838534() {
        return this.f_98852224;
    }

    private static C_99937716 m_11391333(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, int j) {
        return m_39911460(Registry.POINT_OF_INTEREST_TYPE.m_30368144(new Identifier(string), new C_99937716(string, set, i, soundEvent, j)));
    }

    private static C_99937716 m_01596398(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, Predicate<C_99937716> predicate, int j) {
        return m_39911460(Registry.POINT_OF_INTEREST_TYPE.m_30368144(new Identifier(string), new C_99937716(string, set, i, soundEvent, predicate, j)));
    }

    private static C_99937716 m_39911460(C_99937716 c_99937716) {
        c_99937716.f_92472437.forEach(blockState -> {
            C_99937716 c_999377162 = f_14148283.put(blockState, c_99937716);
            if (c_999377162 != null) {
                throw new IllegalStateException(String.format("%s is defined in too many tags", blockState));
            }
        });
        return c_99937716;
    }

    public static Optional<C_99937716> m_64774336(BlockState blockState) {
        return Optional.ofNullable(f_14148283.get(blockState));
    }

    public static Stream<BlockState> m_90150375() {
        return f_14148283.keySet().stream();
    }
}

