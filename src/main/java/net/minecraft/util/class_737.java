package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

public class class_737 implements ProgressListener {
    private long field_2701;

    public class_737(MinecraftServer var1) {
        this.field_8866 = var1;
        this.field_2701 = MinecraftServer.getTimeMillis();
    }

    @Override
    public void setTitle(String var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setTitleAndTask(String var1) {
    }

    @Override
    public void setProgressPercentage(int var1) {
        if (MinecraftServer.getTimeMillis() - this.field_2701 >= 1000L) {
            this.field_2701 = MinecraftServer.getTimeMillis();
            MinecraftServer.method_8156().info("Converting... " + var1 + "%");
        }
    }

    @Override
    public void setTask(String var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setDone() {
    }
}

