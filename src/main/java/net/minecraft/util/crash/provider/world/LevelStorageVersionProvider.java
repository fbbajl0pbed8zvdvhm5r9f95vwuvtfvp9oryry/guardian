package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class LevelStorageVersionProvider implements Callable {
    LevelStorageVersionProvider(LevelProperties var1) {
        this.properties = var1;
    }

    public String call() {
        String var1 = "Unknown?";

        try {
            switch (LevelProperties.method_4141(this.properties)) {
                case 19132:
                    var1 = "McRegion";
                    break;
                case 19133:
                    var1 = "Anvil";
            }
        } catch (Throwable var3) {
        }

        return String.format("0x%05X - %s", LevelProperties.method_4141(this.properties), var1);
    }
}

