package net.minecraft.server.integrated;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

@Environment(EnvType.CLIENT)
class IntegratedServer__7330572 implements Runnable {
    IntegratedServer__7330572(IntegratedServer var1) {
        this.f_8442142 = var1;
    }

    @Override
    public void run() {
        for (ServerPlayerEntity var3 : Lists.newArrayList(this.f_8442142.getPlayerManager().getAll())) {
            this.f_8442142.getPlayerManager().remove(var3);
        }
    }
}

