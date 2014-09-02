package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerAbilities;

public enum GameMode {
    NOT_SET(-1, ""),
    SURVIVAL(0, "survival"),
    CREATIVE(1, "creative"),
    ADVENTURE(2, "adventure"),
    SPECTATOR(3, "spectator");

    int gameModeId;
    String gameModeName;

    GameMode(int var3, String var4) {
        this.gameModeId = var3;
        this.gameModeName = var4;
    }

    public int getGameModeId() {
        return this.gameModeId;
    }

    public String getGameModeName() {
        return this.gameModeName;
    }

    public void gameModeAbilities(PlayerAbilities var1) {
        if (this == CREATIVE) {
            var1.allowFlying = true;
            var1.creativeMode = true;
            var1.invulnerable = true;
        } else if (this == SPECTATOR) {
            var1.allowFlying = true;
            var1.creativeMode = false;
            var1.invulnerable = true;
            var1.flying = true;
        } else {
            var1.allowFlying = false;
            var1.creativeMode = false;
            var1.invulnerable = false;
            var1.flying = false;
        }

        var1.allowModifyWorld = !this.isAdventure();
    }

    public boolean isAdventure() {
        return this == ADVENTURE || this == SPECTATOR;
    }

    public boolean isCreative() {
        return this == CREATIVE;
    }

    public boolean canBeDamaged() {
        return this == SURVIVAL || this == ADVENTURE;
    }

    public static GameMode setGameModeWithId(int var0) {
        for (GameMode var4 : values()) {
            if (var4.gameModeId == var0) {
                return var4;
            }
        }

        return SURVIVAL;
    }

    @Environment(EnvType.CLIENT)
    public static GameMode setGameModeWithString(String var0) {
        for (GameMode var4 : values()) {
            if (var4.gameModeName.equals(var0)) {
                return var4;
            }
        }

        return SURVIVAL;
    }
}

