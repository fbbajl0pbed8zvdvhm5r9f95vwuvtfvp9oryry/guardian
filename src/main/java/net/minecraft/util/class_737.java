package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

public class class_737 implements ProgressListener {
    private long field_2701;

    public class_737(MinecraftServer var1) {
        this.field_2700 = var1;
        this.field_2701 = System.currentTimeMillis();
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
        if (System.currentTimeMillis() - this.field_2701 >= 1000L) {
            this.field_2701 = System.currentTimeMillis();
            this.field_2700.getLogManager().info("Converting... " + var1 + "%");
        }
    }

    @Override
    public void setTask(String var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setFinished() {
    }
}

