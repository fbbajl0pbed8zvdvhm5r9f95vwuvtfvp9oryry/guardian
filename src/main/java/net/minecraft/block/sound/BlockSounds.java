package net.minecraft.block.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class BlockSounds {
    public static final BlockSounds WOOD = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_WOOD_BREAK,
        SoundEvents.BLOCK_WOOD_STEP,
        SoundEvents.BLOCK_WOOD_PLACE,
        SoundEvents.BLOCK_WOOD_HIT,
        SoundEvents.BLOCK_WOOD_FALL
    );
    public static final BlockSounds GRAVEL = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_GRAVEL_BREAK,
        SoundEvents.BLOCK_GRAVEL_STEP,
        SoundEvents.BLOCK_GRAVEL_PLACE,
        SoundEvents.BLOCK_GRAVEL_HIT,
        SoundEvents.BLOCK_GRAVEL_FALL
    );
    public static final BlockSounds GRASS = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_GRASS_BREAK,
        SoundEvents.BLOCK_GRASS_STEP,
        SoundEvents.BLOCK_GRASS_PLACE,
        SoundEvents.BLOCK_GRASS_HIT,
        SoundEvents.BLOCK_GRASS_FALL
    );
    public static final BlockSounds STONE = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_STONE_BREAK,
        SoundEvents.BLOCK_STONE_STEP,
        SoundEvents.BLOCK_STONE_PLACE,
        SoundEvents.BLOCK_STONE_HIT,
        SoundEvents.BLOCK_STONE_FALL
    );
    public static final BlockSounds METAL = new BlockSounds(
        1.0F,
        1.5F,
        SoundEvents.BLOCK_METAL_BREAK,
        SoundEvents.BLOCK_METAL_STEP,
        SoundEvents.BLOCK_METAL_PLACE,
        SoundEvents.BLOCK_METAL_HIT,
        SoundEvents.BLOCK_METAL_FALL
    );
    public static final BlockSounds GLASS = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_GLASS_BREAK,
        SoundEvents.BLOCK_GLASS_STEP,
        SoundEvents.BLOCK_GLASS_PLACE,
        SoundEvents.BLOCK_GLASS_HIT,
        SoundEvents.BLOCK_GLASS_FALL
    );
    public static final BlockSounds CLOTH = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_CLOTH_BREAK,
        SoundEvents.BLOCK_CLOTH_STEP,
        SoundEvents.BLOCK_CLOTH_PLACE,
        SoundEvents.BLOCK_CLOTH_HIT,
        SoundEvents.BLOCK_CLOTH_FALL
    );
    public static final BlockSounds SAND = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_SAND_BREAK,
        SoundEvents.BLOCK_SAND_STEP,
        SoundEvents.BLOCK_SAND_PLACE,
        SoundEvents.BLOCK_SAND_HIT,
        SoundEvents.BLOCK_SAND_FALL
    );
    public static final BlockSounds SNOW = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_SNOW_BREAK,
        SoundEvents.BLOCK_SNOW_STEP,
        SoundEvents.BLOCK_SNOW_PLACE,
        SoundEvents.BLOCK_SNOW_HIT,
        SoundEvents.BLOCK_SNOW_FALL
    );
    public static final BlockSounds LADDER = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_LADDER_BREAK,
        SoundEvents.BLOCK_LADDER_STEP,
        SoundEvents.BLOCK_LADDER_PLACE,
        SoundEvents.BLOCK_LADDER_HIT,
        SoundEvents.BLOCK_LADDER_FALL
    );
    public static final BlockSounds ANVIL = new BlockSounds(
        0.3F,
        1.0F,
        SoundEvents.BLOCK_ANVIL_BREAK,
        SoundEvents.BLOCK_ANVIL_STEP,
        SoundEvents.BLOCK_ANVIL_PLACE,
        SoundEvents.BLOCK_ANVIL_HIT,
        SoundEvents.BLOCK_ANVIL_FALL
    );
    public static final BlockSounds SLIME = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_SLIME_BREAK,
        SoundEvents.BLOCK_SLIME_STEP,
        SoundEvents.BLOCK_SLIME_HIT,
        SoundEvents.BLOCK_SLIME_PLACE,
        SoundEvents.BLOCK_SLIME_FALL
    );
    public static final BlockSounds WET_GRASS = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_WET_GRASS_BREAK,
        SoundEvents.BLOCK_WET_GRASS_STEP,
        SoundEvents.BLOCK_WET_GRASS_PLACE,
        SoundEvents.BLOCK_WET_GRASS_HIT,
        SoundEvents.BLOCK_WET_GRASS_FALL
    );
    public static final BlockSounds CORAL = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_CORAL_BLOCK_BREAK,
        SoundEvents.BLOCK_CORAL_BLOCK_STEP,
        SoundEvents.BLOCK_CORAL_BLOCK_PLACE,
        SoundEvents.BLOCK_CORAL_BLOCK_HIT,
        SoundEvents.BLOCK_CORAL_BLOCK_FALL
    );
    public static final BlockSounds BAMBOO = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_BAMBOO_BREAK,
        SoundEvents.BLOCK_BAMBOO_STEP,
        SoundEvents.BLOCK_BAMBOO_PLACE,
        SoundEvents.BLOCK_BAMBOO_HIT,
        SoundEvents.BLOCK_BAMBOO_FALL
    );
    public static final BlockSounds BAMBOO_SAPLING = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_BAMBOO_SAPLING_BREAK,
        SoundEvents.BLOCK_BAMBOO_STEP,
        SoundEvents.BLOCK_BAMBOO_SAPLING_PLACE,
        SoundEvents.BLOCK_BAMBOO_SAPLING_HIT,
        SoundEvents.BLOCK_BAMBOO_FALL
    );
    public static final BlockSounds SCAFFOLDING = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_SCAFFOLDING_BREAK,
        SoundEvents.BLOCK_SCAFFOLDING_STEP,
        SoundEvents.BLOCK_SCAFFOLDING_PLACE,
        SoundEvents.BLOCK_SCAFFOLDING_HIT,
        SoundEvents.BLOCK_SCAFFOLDING_FALL
    );
    public static final BlockSounds BERRY_BUSH = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_SWEET_BERRY_BUSH_BREAK,
        SoundEvents.BLOCK_GRASS_STEP,
        SoundEvents.BLOCK_SWEET_BERRY_BUSH_PLACE,
        SoundEvents.BLOCK_GRASS_HIT,
        SoundEvents.BLOCK_GRASS_FALL
    );
    public static final BlockSounds CROP = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_CROP_BREAK,
        SoundEvents.BLOCK_GRASS_STEP,
        SoundEvents.ITEM_CROP_PLANT,
        SoundEvents.BLOCK_GRASS_HIT,
        SoundEvents.BLOCK_GRASS_FALL
    );
    public static final BlockSounds PUMPKIN = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_WOOD_BREAK,
        SoundEvents.BLOCK_WOOD_STEP,
        SoundEvents.ITEM_CROP_PLANT,
        SoundEvents.BLOCK_WOOD_HIT,
        SoundEvents.BLOCK_WOOD_FALL
    );
    public static final BlockSounds NETHER_WART = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_NETHER_WART_BREAK,
        SoundEvents.BLOCK_STONE_STEP,
        SoundEvents.ITEM_NETHER_WART_PLANT,
        SoundEvents.BLOCK_STONE_HIT,
        SoundEvents.BLOCK_STONE_FALL
    );
    public static final BlockSounds LANTERN = new BlockSounds(
        1.0F,
        1.0F,
        SoundEvents.BLOCK_LANTERN_BREAK,
        SoundEvents.BLOCK_LANTERN_STEP,
        SoundEvents.BLOCK_LANTERN_PLACE,
        SoundEvents.BLOCK_LANTERN_HIT,
        SoundEvents.BLOCK_LANTERN_FALL
    );
    public final float volume;
    public final float pitch;
    private final SoundEvent breaking;
    private final SoundEvent stepping;
    private final SoundEvent placing;
    private final SoundEvent hitting;
    private final SoundEvent falling;

    public BlockSounds(float f, float g, SoundEvent soundEvent, SoundEvent soundEvent2, SoundEvent soundEvent3, SoundEvent soundEvent4, SoundEvent soundEvent5) {
        this.volume = f;
        this.pitch = g;
        this.breaking = soundEvent;
        this.stepping = soundEvent2;
        this.placing = soundEvent3;
        this.hitting = soundEvent4;
        this.falling = soundEvent5;
    }

    public float getVolume() {
        return this.volume;
    }

    public float getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public SoundEvent getBreaking() {
        return this.breaking;
    }

    public SoundEvent getStepping() {
        return this.stepping;
    }

    public SoundEvent getPlacing() {
        return this.placing;
    }

    @Environment(EnvType.CLIENT)
    public SoundEvent getHitting() {
        return this.hitting;
    }

    public SoundEvent getFalling() {
        return this.falling;
    }
}

