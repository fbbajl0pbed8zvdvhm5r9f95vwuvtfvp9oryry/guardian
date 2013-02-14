package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__69617916 implements Callable<String> {
    WorldData__69617916(WorldData var1) {
        this.f_39104980 = var1;
    }

    public String call() {
        String var1 = "Unknown?";

        try {
            switch (WorldData.m_39407257(this.f_39104980)) {
                case 19132:
                    var1 = "McRegion";
                    break;
                case 19133:
                    var1 = "Anvil";
            }
        } catch (Throwable var3) {
        }

        return String.format("0x%05X - %s", WorldData.m_39407257(this.f_39104980), var1);
    }
}

