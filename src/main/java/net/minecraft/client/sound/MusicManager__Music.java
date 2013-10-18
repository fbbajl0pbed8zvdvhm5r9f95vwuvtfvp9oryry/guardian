package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
public enum MusicManager__Music {
    MENU(new Identifier("minecraft:music.menu"), 20, 600),
    GAME(new Identifier("minecraft:music.game"), 12000, 24000),
    CREATIVE(new Identifier("minecraft:music.game.creative"), 1200, 3600),
    CREDITS(new Identifier("minecraft:music.game.end.credits"), Integer.MAX_VALUE, Integer.MAX_VALUE),
    NETHER(new Identifier("minecraft:music.game.nether"), 1200, 3600),
    END_BOSS(new Identifier("minecraft:music.game.end.dragon"), 0, 0),
    END(new Identifier("minecraft:music.game.end"), 6000, 24000);

    private final Identifier location;
    private final int minWaitTime;
    private final int maxWaitTime;

    MusicManager__Music(Identifier var3, int var4, int var5) {
        this.location = var3;
        this.minWaitTime = var4;
        this.maxWaitTime = var5;
    }

    public Identifier getLocation() {
        return this.location;
    }

    public int getMinWaitTime() {
        return this.minWaitTime;
    }

    public int getMaxWaitTime() {
        return this.maxWaitTime;
    }
}

