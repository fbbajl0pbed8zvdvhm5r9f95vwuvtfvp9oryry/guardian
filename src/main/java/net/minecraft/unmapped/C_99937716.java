package net.minecraft.unmapped;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.Tag;
import net.minecraft.util.registry.Registry;

public class C_99937716 {
    public static final Predicate<C_99937716> f_70098276 = c_99937716 -> Registry.f_54084131
        .stream()
        .map(C_12106340::m_64651906)
        .collect(Collectors.toSet())
        .contains(c_99937716);
    public static final Predicate<C_99937716> f_83270137 = c_99937716 -> true;
    public static final C_99937716 UNEMPLOYED = m_42662205("unemployed", BlockTags.UNEMPLOYED_POI, 1, null, f_70098276);
    public static final C_99937716 ARMORER = m_89046972("armorer", BlockTags.ARMORER_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_ARMORER);
    public static final C_99937716 BUTCHER = m_89046972("butcher", BlockTags.BUTCHER_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_BUTCHER);
    public static final C_99937716 CARTOGRAPHER = m_89046972("cartographer", BlockTags.CARTOGRAPHER_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_CARTOGRAPHER);
    public static final C_99937716 CLERIC = m_89046972("cleric", BlockTags.CLERIC_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_CLERIC);
    public static final C_99937716 FARMER = m_89046972("farmer", BlockTags.FARMER_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_FARMER);
    public static final C_99937716 FISHERMAN = m_89046972("fisherman", BlockTags.FISHERMAN_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_FISHERMAN);
    public static final C_99937716 FLETCHER = m_89046972("fletcher", BlockTags.FLETCHER_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_FLETCHER);
    public static final C_99937716 LEATHERWORKER = m_89046972("leatherworker", BlockTags.LEATHERWORKER_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_LEATHERWORKER);
    public static final C_99937716 LIBRARIAN = m_89046972("librarian", BlockTags.LIBRARIAN_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_LIBRARIAN);
    public static final C_99937716 MASON = m_89046972("mason", BlockTags.MASON_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_MASON);
    public static final C_99937716 NITWIT = m_89046972("nitwit", BlockTags.NITWIT_POI, 1, null);
    public static final C_99937716 SHEPHERD = m_89046972("shepherd", BlockTags.SHEPHERD_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_SHEPHERD);
    public static final C_99937716 TOOLSMITH = m_89046972("toolsmith", BlockTags.TOOLSMITH_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_TOOLSMITH);
    public static final C_99937716 WEAPONSMITH = m_89046972("weaponsmith", BlockTags.WEAPONSMITH_POI, 1, SoundEvents.ENTITY_VILLAGER_WORK_WEAPONSMITH);
    public static final C_99937716 HOME = m_89046972("home", BlockTags.BEDS, 1, null);
    public static final C_99937716 MEETING = m_89046972("meeting", BlockTags.MEETING_SITE_POI, 32, null);
    private final String f_53077624;
    private final Tag<Block> f_65950479;
    private final int f_88134629;
    @Nullable
    private final SoundEvent f_98852224;
    private final Predicate<C_99937716> f_77043731;

    private C_99937716(String string, Tag<Block> tag, int i, @Nullable SoundEvent soundEvent, Predicate<C_99937716> predicate) {
        this.f_53077624 = string;
        this.f_65950479 = tag;
        this.f_88134629 = i;
        this.f_98852224 = soundEvent;
        this.f_77043731 = predicate;
    }

    private C_99937716(String string, Tag<Block> tag, int i, @Nullable SoundEvent soundEvent) {
        this.f_53077624 = string;
        this.f_65950479 = tag;
        this.f_88134629 = i;
        this.f_98852224 = soundEvent;
        this.f_77043731 = c_99937716 -> c_99937716 == this;
    }

    @Environment(EnvType.CLIENT)
    public String m_64680000() {
        return this.f_53077624;
    }

    public int m_09285342() {
        return this.f_88134629;
    }

    public Predicate<C_99937716> m_07288650() {
        return this.f_77043731;
    }

    public boolean m_32880777(Block block) {
        return this.f_65950479.contains(block);
    }

    @Override
    public String toString() {
        return this.f_53077624;
    }

    @Nullable
    public SoundEvent m_59838534() {
        return this.f_98852224;
    }

    private static C_99937716 m_89046972(String string, Tag<Block> tag, int i, @Nullable SoundEvent soundEvent) {
        return Registry.f_08174034.m_30368144(new Identifier(string), new C_99937716(string, tag, i, soundEvent));
    }

    private static C_99937716 m_42662205(String string, Tag<Block> tag, int i, @Nullable SoundEvent soundEvent, Predicate<C_99937716> predicate) {
        return Registry.f_08174034.m_30368144(new Identifier(string), new C_99937716(string, tag, i, soundEvent, predicate));
    }

    public static C_99937716 m_53019077(Block block) {
        List<C_99937716> list = Registry.f_08174034.stream().filter(c_99937716 -> c_99937716.m_32880777(block)).collect(Collectors.toList());
        if (list.size() > 1) {
            throw new IllegalStateException(String.format("%s is defined in too many tags", block));
        } else {
            return list.get(0);
        }
    }
}

