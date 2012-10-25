package net.minecraft.world.biome;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.EndermanEntity;

public class EndBiome extends Biome {
    public EndBiome(int var1) {
        super(var1);
        this.monsterEntries.clear();
        this.passiveEntries.clear();
        this.waterEntries.clear();
        this.flyingEntries.clear();
        this.monsterEntries.add(new SpawnEntry(EndermanEntity.class, 10, 4, 4));
        this.field_4617 = (byte)Block.DIRT.id;
        this.field_4618 = (byte)Block.DIRT.id;
        this.biomeDecorator = new EndBiomeDecorator(this);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSkyColor(float var1) {
        return 0;
    }
}

