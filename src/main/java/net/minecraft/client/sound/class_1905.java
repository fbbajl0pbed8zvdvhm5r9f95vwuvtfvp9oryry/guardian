package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public enum class_1905 {
    MENU(new Identifier("minecraft:music.menu"), 20, 600),
    GAME(new Identifier("minecraft:music.game"), 12000, 24000),
    CREATIVE(new Identifier("minecraft:music.game.creative"), 1200, 3600),
    CREDITS(new Identifier("minecraft:music.game.end.credits"), Integer.MAX_VALUE, Integer.MAX_VALUE),
    NETHER(new Identifier("minecraft:music.game.nether"), 1200, 3600),
    END_BOSS(new Identifier("minecraft:music.game.end.dragon"), 0, 0),
    END(new Identifier("minecraft:music.game.end"), 6000, 24000);

    private final Identifier field_8182;
    private final int field_8183;
    private final int field_8184;

    class_1905(Identifier var3, int var4, int var5) {
        this.field_8182 = var3;
        this.field_8183 = var4;
        this.field_8184 = var5;
    }

    public Identifier method_7086() {
        return this.field_8182;
    }

    public int method_7087() {
        return this.field_8183;
    }

    public int method_7088() {
        return this.field_8184;
    }
}

