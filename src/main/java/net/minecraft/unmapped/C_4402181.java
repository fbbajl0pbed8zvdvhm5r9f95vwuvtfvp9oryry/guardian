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

public class C_4402181 {
    private static final Predicate<C_4402181> f_3175449 = c_4402181 -> Registry.f_6709405
        .stream()
        .map(C_2686800::m_6946054)
        .collect(Collectors.toSet())
        .contains(c_4402181);
    public static final Predicate<C_4402181> f_0193851 = c_4402181 -> true;
    private static final Set<BlockState> f_3517659 = ImmutableList.of(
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
    private static final Map<BlockState, C_4402181> f_7669062 = Maps.newHashMap();
    public static final C_4402181 f_5489341 = m_3612429("unemployed", ImmutableSet.of(), 1, null, f_3175449, 1);
    public static final C_4402181 f_8902971 = m_2912878("armorer", m_0591182(Blocks.BLAST_FURNACE), 1, SoundEvents.f_9163795, 1);
    public static final C_4402181 f_0564718 = m_2912878("butcher", m_0591182(Blocks.SMOKER), 1, SoundEvents.f_4953925, 1);
    public static final C_4402181 f_0174189 = m_2912878("cartographer", m_0591182(Blocks.CARTOGRAPHY_TABLE), 1, SoundEvents.f_1034815, 1);
    public static final C_4402181 f_3094054 = m_2912878("cleric", m_0591182(Blocks.BREWING_STAND), 1, SoundEvents.f_4656267, 1);
    public static final C_4402181 f_7327299 = m_2912878("farmer", m_0591182(Blocks.COMPOSTER), 1, SoundEvents.f_0304016, 1);
    public static final C_4402181 f_7800819 = m_2912878("fisherman", m_0591182(Blocks.BARREL), 1, SoundEvents.f_7707528, 1);
    public static final C_4402181 f_5524410 = m_2912878("fletcher", m_0591182(Blocks.FLETCHING_TABLE), 1, SoundEvents.f_2751934, 1);
    public static final C_4402181 f_9752675 = m_2912878("leatherworker", m_0591182(Blocks.CAULDRON), 1, SoundEvents.f_3322099, 1);
    public static final C_4402181 f_8719083 = m_2912878("librarian", m_0591182(Blocks.LECTERN), 1, SoundEvents.f_7472831, 1);
    public static final C_4402181 f_5924442 = m_2912878("mason", m_0591182(Blocks.STONECUTTER), 1, SoundEvents.f_5060717, 1);
    public static final C_4402181 f_3814361 = m_2912878("nitwit", ImmutableSet.of(), 1, null, 1);
    public static final C_4402181 f_3682543 = m_2912878("shepherd", m_0591182(Blocks.LOOM), 1, SoundEvents.f_1640654, 1);
    public static final C_4402181 f_4770199 = m_2912878("toolsmith", m_0591182(Blocks.SMITHING_TABLE), 1, SoundEvents.f_0299918, 1);
    public static final C_4402181 f_6375198 = m_2912878("weaponsmith", m_0591182(Blocks.GRINDSTONE), 1, SoundEvents.f_1931254, 1);
    public static final C_4402181 f_5473632 = m_2912878("home", f_3517659, 1, null, 1);
    public static final C_4402181 f_3899472 = m_2912878("meeting", m_0591182(Blocks.BELL), 32, null, 6);
    private final String f_6603102;
    private final Set<BlockState> f_2099537;
    private final int f_6096813;
    @Nullable
    private final SoundEvent f_5919947;
    private final Predicate<C_4402181> f_3244193;
    private final int f_2130677;

    private static Set<BlockState> m_0591182(Block block) {
        return ImmutableSet.copyOf(block.stateDefinition().all());
    }

    private C_4402181(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, Predicate<C_4402181> predicate, int j) {
        this.f_6603102 = string;
        this.f_2099537 = ImmutableSet.copyOf(set);
        this.f_6096813 = i;
        this.f_5919947 = soundEvent;
        this.f_3244193 = predicate;
        this.f_2130677 = j;
    }

    private C_4402181(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, int j) {
        this.f_6603102 = string;
        this.f_2099537 = ImmutableSet.copyOf(set);
        this.f_6096813 = i;
        this.f_5919947 = soundEvent;
        this.f_3244193 = c_4402181 -> c_4402181 == this;
        this.f_2130677 = j;
    }

    public int m_2136668() {
        return this.f_6096813;
    }

    public Predicate<C_4402181> m_8988515() {
        return this.f_3244193;
    }

    public int m_5936231() {
        return this.f_2130677;
    }

    @Override
    public String toString() {
        return this.f_6603102;
    }

    @Nullable
    public SoundEvent m_7831171() {
        return this.f_5919947;
    }

    private static C_4402181 m_2912878(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, int j) {
        return m_9308438(Registry.f_8653272.m_8185171(new Identifier(string), new C_4402181(string, set, i, soundEvent, j)));
    }

    private static C_4402181 m_3612429(String string, Set<BlockState> set, int i, @Nullable SoundEvent soundEvent, Predicate<C_4402181> predicate, int j) {
        return m_9308438(Registry.f_8653272.m_8185171(new Identifier(string), new C_4402181(string, set, i, soundEvent, predicate, j)));
    }

    private static C_4402181 m_9308438(C_4402181 c_4402181) {
        c_4402181.f_2099537.forEach(blockState -> {
            C_4402181 c_44021812 = f_7669062.put(blockState, c_4402181);
            if (c_44021812 != null) {
                throw new IllegalStateException(String.format("%s is defined in too many tags", blockState));
            }
        });
        return c_4402181;
    }

    public static Optional<C_4402181> m_7419381(BlockState blockState) {
        return Optional.ofNullable(f_7669062.get(blockState));
    }

    public static Stream<BlockState> m_0892342() {
        return f_7669062.keySet().stream();
    }
}

