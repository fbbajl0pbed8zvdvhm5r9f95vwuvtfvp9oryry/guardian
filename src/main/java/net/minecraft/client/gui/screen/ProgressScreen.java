package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;

@Environment(EnvType.CLIENT)
public class ProgressScreen extends Screen implements ProgressListener {
    private String title = "";
    private String task = "";
    private int progress;
    private boolean done;

    @Override
    public void setTitle(String var1) {
        this.setTitleAndTask(var1);
    }

    @Override
    public void setTitleAndTask(String var1) {
        this.title = var1;
        this.setTask("Working...");
    }

    @Override
    public void setTask(String var1) {
        this.task = var1;
        this.setProgressPercentage(0);
    }

    @Override
    public void setProgressPercentage(int var1) {
        this.progress = var1;
    }

    @Override
    public void setDone() {
        this.done = true;
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        if (this.done) {
            this.field_22534.setScreen(null);
        } else {
            this.method_21946();
            this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 70, 16777215);
            this.method_21881(this.field_22540, this.task + " " + this.progress + "%", this.field_22535 / 2, 90, 16777215);
            super.method_21925(var1, var2, var3);
        }
    }
}

