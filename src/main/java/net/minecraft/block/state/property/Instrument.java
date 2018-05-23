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
    XYLOPHONE("xylophone", SoundEvents.BLOCK_NOTE_XYLOPHONE);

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

