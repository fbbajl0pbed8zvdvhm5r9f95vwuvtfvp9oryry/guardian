package net.minecraft.block.state.property;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.StringSerializable;

public enum Instrument implements StringSerializable {
    HARP("harp", SoundEvents.BLOCK_NOTE_HARP),
    BASEDRUM("basedrum", SoundEvents.BLOCK_NOTE_BASEDRUM),
    SNARE("snare", SoundEvents.BLOCK_NOTE_SNARE),
    HAT("hat", SoundEvents.BLOCK_NOTE_HAT),
    BASS("bass", SoundEvents.BLOCK_NOTE_BASS),
    FLUTE("flute", SoundEvents.BLOCK_NOTE_FLUTE),
    BELL("bell", SoundEvents.BLOCK_NOTE_BELL),
    GUITAR("guitar", SoundEvents.BLOCK_NOTE_GUITAR),
    CHIME("chime", SoundEvents.BLOCK_NOTE_CHIME),
    XYLOPHONE("xylophone", SoundEvents.BLOCK_NOTE_XYLOPHONE),
    f_0586948("iron_xylophone", SoundEvents.f_8757726),
    f_7458091("cow_bell", SoundEvents.f_9105188),
    f_4734354("didgeridoo", SoundEvents.f_1225753),
    f_5434356("bit", SoundEvents.f_1069254),
    f_8480920("banjo", SoundEvents.f_6337584),
    f_4658138("pling", SoundEvents.BLOCK_NOTE_PLING);

    private final String name;
    private final SoundEvent sound;

    Instrument(String string, SoundEvent soundEvent) {
        this.name = string;
        this.sound = soundEvent;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }

    public SoundEvent getSound() {
        return this.sound;
    }

    public static Instrument byNeighborState(BlockState blockState) {
        Block block = blockState.getBlock();
        if (block == Blocks.CLAY) {
            return FLUTE;
        } else if (block == Blocks.GOLD_BLOCK) {
            return BELL;
        } else if (block.is(BlockTags.WOOL)) {
            return GUITAR;
        } else if (block == Blocks.PACKED_ICE) {
            return CHIME;
        } else if (block == Blocks.BONE_BLOCK) {
            return XYLOPHONE;
        } else if (block == Blocks.IRON_BLOCK) {
            return f_0586948;
        } else if (block == Blocks.SOUL_SAND) {
            return f_7458091;
        } else if (block == Blocks.PUMPKIN) {
            return f_4734354;
        } else if (block == Blocks.EMERALD_BLOCK) {
            return f_5434356;
        } else if (block == Blocks.HAY) {
            return f_8480920;
        } else if (block == Blocks.GLOWSTONE) {
            return f_4658138;
        } else {
            Material material = blockState.getMaterial();
            if (material == Material.STONE) {
                return BASEDRUM;
            } else if (material == Material.SAND) {
                return SNARE;
            } else if (material == Material.GLASS) {
                return HAT;
            } else {
                return material == Material.WOOD ? BASS : HARP;
            }
        }
    }
}

