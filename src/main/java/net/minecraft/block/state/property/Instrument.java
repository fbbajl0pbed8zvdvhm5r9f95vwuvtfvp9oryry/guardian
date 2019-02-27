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
    IRON_XYLOPHONE("iron_xylophone", SoundEvents.BLOCK_NOTE_BLOCK_IRON_XYLOPHONE),
    COW_BELL("cow_bell", SoundEvents.BLOCK_NOTE_BLOCK_COW_BELL),
    DIDGERIDOO("didgeridoo", SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO),
    BIT("bit", SoundEvents.BLOCK_NOTE_BLOCK_BIT),
    BANJO("banjo", SoundEvents.BLOCK_NOTE_BLOCK_BANJO),
    PLING("pling", SoundEvents.BLOCK_NOTE_PLING);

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
            return IRON_XYLOPHONE;
        } else if (block == Blocks.SOUL_SAND) {
            return COW_BELL;
        } else if (block == Blocks.PUMPKIN) {
            return DIDGERIDOO;
        } else if (block == Blocks.EMERALD_BLOCK) {
            return BIT;
        } else if (block == Blocks.HAY) {
            return BANJO;
        } else if (block == Blocks.GLOWSTONE) {
            return PLING;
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

