package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;

@Environment(EnvType.CLIENT)
public class ServerTexturePackScreen extends Screen implements ProgressListener {
    private String title = "";
    private String message = "";
    private int progress = 0;
    private boolean done;

    @Override
    public void progressStartNoAbort(String var1) {
        this.progressStart(var1);
    }

    @Override
    public void progressStart(String var1) {
        this.title = var1;
        this.progressStage("Working...");
    }

    @Override
    public void progressStage(String var1) {
        this.message = var1;
        this.progressStagePercentage(0);
    }

    @Override
    public void progressStagePercentage(int var1) {
        this.progress = var1;
    }

    @Override
    public void progressDone() {
        this.done = true;
    }

    @Override
    public void render(int var1, int var2, float var3) {
        if (this.done) {
            this.minecraft.openScreen(null);
        } else {
            this.renderBackground();
            this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 70, 16777215);
            this.drawCenteredString(this.textRenderer, this.message + " " + this.progress + "%", this.width / 2, 90, 16777215);
            super.render(var1, var2, var3);
        }
    }
}

