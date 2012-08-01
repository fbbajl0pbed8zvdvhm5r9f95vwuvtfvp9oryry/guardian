package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;

@Environment(EnvType.CLIENT)
public class TaskProgressScreen extends Screen implements ProgressListener {
    private String title = "";
    private String task = "";
    private int percentage = 0;
    private boolean finished;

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
        this.percentage = var1;
    }

    @Override
    public void setFinished() {
        this.finished = true;
    }

    @Override
    public void render(int var1, int var2, float var3) {
        if (this.finished) {
            this.mc.openScreen(null);
        } else {
            this.renderBackground();
            this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 70, 16777215);
            this.drawCenteredString(this.textRenderer, this.task + " " + this.percentage + "%", this.width / 2, 90, 16777215);
            super.render(var1, var2, var3);
        }
    }
}

