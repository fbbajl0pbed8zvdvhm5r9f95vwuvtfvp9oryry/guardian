package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerAbilities;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public enum GameMode {
    NOT_SET(-1, "", ""),
    SURVIVAL(0, "survival", "s"),
    CREATIVE(1, "creative", "c"),
    ADVENTURE(2, "adventure", "a"),
    SPECTATOR(3, "spectator", "sp");

    int id;
    String key;
    String shortKey;

    GameMode(int i, String string, String string2) {
        this.id = i;
        this.key = string;
        this.shortKey = string2;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public Text getDisplayName() {
        return new TranslatableText("gameMode." + this.key);
    }

    public void apply(PlayerAbilities playerAbilities) {
        if (this == CREATIVE) {
            playerAbilities.canFly = true;
            playerAbilities.creativeMode = true;
            playerAbilities.invulnerable = true;
        } else if (this == SPECTATOR) {
            playerAbilities.canFly = true;
            playerAbilities.creativeMode = false;
            playerAbilities.invulnerable = true;
            playerAbilities.flying = true;
        } else {
            playerAbilities.canFly = false;
            playerAbilities.creativeMode = false;
            playerAbilities.invulnerable = false;
            playerAbilities.flying = false;
        }

        playerAbilities.canModifyWorld = !this.restrictsWorldModification();
    }

    public boolean restrictsWorldModification() {
        return this == ADVENTURE || this == SPECTATOR;
    }

    public boolean isCreative() {
        return this == CREATIVE;
    }

    public boolean isSurvival() {
        return this == SURVIVAL || this == ADVENTURE;
    }

    public static GameMode byId(int i) {
        return byIdOrDefault(i, SURVIVAL);
    }

    public static GameMode byIdOrDefault(int i, GameMode gameMode) {
        for (GameMode gameMode2 : values()) {
            if (gameMode2.id == i) {
                return gameMode2;
            }
        }

        return gameMode;
    }

    @Environment(EnvType.CLIENT)
    public static GameMode byKey(String string) {
        return byKeyOrDefault(string, SURVIVAL);
    }

    public static GameMode byKeyOrDefault(String string, GameMode gameMode) {
        for (GameMode gameMode2 : values()) {
            if (gameMode2.key.equals(string) || gameMode2.shortKey.equals(string)) {
                return gameMode2;
            }
        }

        return gameMode;
    }
}

