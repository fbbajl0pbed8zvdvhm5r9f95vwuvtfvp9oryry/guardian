package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockBreakingInfo {
    private final int actorNetworkId;
    private final int field_2773;
    private final int field_2774;
    private final int field_2775;
    private int stage;
    private int lastUpdateTick;

    public BlockBreakingInfo(int var1, int var2, int var3, int var4) {
        this.actorNetworkId = var1;
        this.field_2773 = var2;
        this.field_2774 = var3;
        this.field_2775 = var4;
    }

    public int method_2090() {
        return this.field_2773;
    }

    public int method_2091() {
        return this.field_2774;
    }

    public int method_2092() {
        return this.field_2775;
    }

    public void setStage(int var1) {
        if (var1 > 10) {
            var1 = 10;
        }

        this.stage = var1;
    }

    public int getStage() {
        return this.stage;
    }

    public void setLastUpdateTick(int var1) {
        this.lastUpdateTick = var1;
    }

    public int getLastUpdateTick() {
        return this.lastUpdateTick;
    }
}

