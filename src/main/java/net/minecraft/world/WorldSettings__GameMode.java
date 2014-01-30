package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerAbilities;

public enum WorldSettings__GameMode {
    NOT_SET(-1, ""),
    SURVIVAL(0, "survival"),
    CREATIVE(1, "creative"),
    ADVENTURE(2, "adventure"),
    SPECTATOR(3, "spectator");

    int id;
    String key;

    WorldSettings__GameMode(int var3, String var4) {
        this.id = var3;
        this.key = var4;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public void apply(PlayerAbilities var1) {
        if (this == CREATIVE) {
            var1.canFly = true;
            var1.creativeMode = true;
            var1.invulnerable = true;
        } else if (this == SPECTATOR) {
            var1.canFly = true;
            var1.creativeMode = false;
            var1.invulnerable = true;
            var1.flying = true;
        } else {
            var1.canFly = false;
            var1.creativeMode = false;
            var1.invulnerable = false;
            var1.flying = false;
        }

        var1.canModifyWorld = !this.restrictsWorldModification();
    }

    public boolean restrictsWorldModification() {
        return this == ADVENTURE || this == SPECTATOR;
    }

    public boolean isCreative() {
        return this == CREATIVE;
    }

    @Environment(EnvType.CLIENT)
    public boolean isSurvival() {
        return this == SURVIVAL || this == ADVENTURE;
    }

    public static WorldSettings__GameMode byId(int var0) {
        for (WorldSettings__GameMode var4 : values()) {
            if (var4.id == var0) {
                return var4;
            }
        }

        return SURVIVAL;
    }

    @Environment(EnvType.CLIENT)
    public static WorldSettings__GameMode byKey(String var0) {
        for (WorldSettings__GameMode var4 : values()) {
            if (var4.key.equals(var0)) {
                return var4;
            }
        }

        return SURVIVAL;
    }
}

