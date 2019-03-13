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

public class C_4402181 {
    public static final Predicate<C_4402181> f_3175449 = c_4402181 -> Registry.f_6709405
        .stream()
        .map(C_2686800::m_6946054)
        .collect(Collectors.toSet())
        .contains(c_4402181);
    public static final Predicate<C_4402181> f_0193851 = c_4402181 -> true;
    public static final C_4402181 f_5489341 = m_1459647("unemployed", BlockTags.f_6317221, 1, null, f_3175449);
    public static final C_4402181 f_8902971 = m_8177604("armorer", BlockTags.f_5876102, 1, SoundEvents.f_9163795);
    public static final C_4402181 f_0564718 = m_8177604("butcher", BlockTags.f_7389287, 1, SoundEvents.f_4953925);
    public static final C_4402181 f_0174189 = m_8177604("cartographer", BlockTags.f_0426256, 1, SoundEvents.f_1034815);
    public static final C_4402181 f_3094054 = m_8177604("cleric", BlockTags.f_6865665, 1, SoundEvents.f_4656267);
    public static final C_4402181 f_7327299 = m_8177604("farmer", BlockTags.f_7809702, 1, SoundEvents.f_0304016);
    public static final C_4402181 f_7800819 = m_8177604("fisherman", BlockTags.f_6295816, 1, SoundEvents.f_7707528);
    public static final C_4402181 f_5524410 = m_8177604("fletcher", BlockTags.f_4763449, 1, SoundEvents.f_2751934);
    public static final C_4402181 f_9752675 = m_8177604("leatherworker", BlockTags.f_4289054, 1, SoundEvents.f_3322099);
    public static final C_4402181 f_8719083 = m_8177604("librarian", BlockTags.f_9657529, 1, SoundEvents.f_7472831);
    public static final C_4402181 f_5924442 = m_8177604("mason", BlockTags.f_5361586, 1, SoundEvents.f_5060717);
    public static final C_4402181 f_3814361 = m_8177604("nitwit", BlockTags.f_2999114, 1, null);
    public static final C_4402181 f_3682543 = m_8177604("shepherd", BlockTags.f_1249002, 1, SoundEvents.f_1640654);
    public static final C_4402181 f_4770199 = m_8177604("toolsmith", BlockTags.f_6748258, 1, SoundEvents.f_0299918);
    public static final C_4402181 f_6375198 = m_8177604("weaponsmith", BlockTags.f_5180388, 1, SoundEvents.f_1931254);
    public static final C_4402181 f_5473632 = m_8177604("home", BlockTags.f_9902330, 1, null);
    public static final C_4402181 f_3899472 = m_8177604("meeting", BlockTags.f_4136889, 32, null);
    private final String f_6603102;
    private final Tag<Block> f_1840011;
    private final int f_6096813;
    @Nullable
    private final SoundEvent f_5919947;
    private final Predicate<C_4402181> f_3244193;

    private C_4402181(String string, Tag<Block> tag, int i, @Nullable SoundEvent soundEvent, Predicate<C_4402181> predicate) {
        this.f_6603102 = string;
        this.f_1840011 = tag;
        this.f_6096813 = i;
        this.f_5919947 = soundEvent;
        this.f_3244193 = predicate;
    }

    private C_4402181(String string, Tag<Block> tag, int i, @Nullable SoundEvent soundEvent) {
        this.f_6603102 = string;
        this.f_1840011 = tag;
        this.f_6096813 = i;
        this.f_5919947 = soundEvent;
        this.f_3244193 = c_4402181 -> c_4402181 == this;
    }

    @Environment(EnvType.CLIENT)
    public String m_6005409() {
        return this.f_6603102;
    }

    public int m_2136668() {
        return this.f_6096813;
    }

    public Predicate<C_4402181> m_8988515() {
        return this.f_3244193;
    }

    public boolean m_2591549(Block block) {
        return this.f_1840011.contains(block);
    }

    @Override
    public String toString() {
        return this.f_6603102;
    }

    @Nullable
    public SoundEvent m_7831171() {
        return this.f_5919947;
    }

    private static C_4402181 m_8177604(String string, Tag<Block> tag, int i, @Nullable SoundEvent soundEvent) {
        return Registry.f_8653272.m_8185171(new Identifier(string), new C_4402181(string, tag, i, soundEvent));
    }

    private static C_4402181 m_1459647(String string, Tag<Block> tag, int i, @Nullable SoundEvent soundEvent, Predicate<C_4402181> predicate) {
        return Registry.f_8653272.m_8185171(new Identifier(string), new C_4402181(string, tag, i, soundEvent, predicate));
    }

    public static C_4402181 m_5971908(Block block) {
        List<C_4402181> list = Registry.f_8653272.stream().filter(c_4402181 -> c_4402181.m_2591549(block)).collect(Collectors.toList());
        if (list.size() > 1) {
            throw new IllegalStateException(String.format("%s is defined in too many tags", block));
        } else {
            return list.get(0);
        }
    }
}

