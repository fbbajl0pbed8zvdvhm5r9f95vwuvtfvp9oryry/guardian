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
    public void render(int var1, int var2, float var3) {
        if (this.done) {
            this.client.setScreen(null);
        } else {
            this.renderBackground();
            this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 70, 16777215);
            this.drawCenteredString(this.textRenderer, this.task + " " + this.progress + "%", this.width / 2, 90, 16777215);
            super.render(var1, var2, var3);
        }
    }
}

