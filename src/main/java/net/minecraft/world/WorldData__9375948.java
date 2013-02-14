package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__9375948 implements Callable<String> {
    WorldData__9375948(WorldData var1) {
        this.f_5184448 = var1;
    }

    public String call() {
        String var1 = "Unknown?";

        try {
            switch (WorldData.m_8091859(this.f_5184448)) {
                case 19132:
                    var1 = "McRegion";
                    break;
                case 19133:
                    var1 = "Anvil";
            }
        } catch (Throwable var3) {
        }

        return String.format("0x%05X - %s", WorldData.m_8091859(this.f_5184448), var1);
    }
}

