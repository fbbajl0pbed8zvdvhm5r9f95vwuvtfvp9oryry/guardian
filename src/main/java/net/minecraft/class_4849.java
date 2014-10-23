package net.minecraft;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.integrated.IntegratedServer;

@Environment(EnvType.CLIENT)
class class_4849 implements Runnable {
    class_4849(IntegratedServer var1) {
        this.field_11343 = var1;
    }

    @Override
    public void run() {
        for (ServerPlayerEntity var3 : Lists.newArrayList(this.field_11343.getPlayerManager().getPlayers())) {
            this.field_11343.getPlayerManager().remove(var3);
        }
    }
}

