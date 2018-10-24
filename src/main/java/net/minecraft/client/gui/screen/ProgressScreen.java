package net.minecraft.client.gui.screen;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.ProgressListener;

@Environment(EnvType.CLIENT)
public class ProgressScreen extends Screen implements ProgressListener {
    private String title = "";
    private String task = "";
    private int progress;
    private boolean done;

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void progressStartNoAbort(Text text) {
        this.updateTitle(text);
    }

    @Override
    public void updateTitle(Text text) {
        this.title = text.getFormattedString();
        this.progressStage(new TranslatableText("progress.working"));
    }

    @Override
    public void progressStage(Text text) {
        this.task = text.getFormattedString();
        this.progressStagePercentage(0);
    }

    @Override
    public void progressStagePercentage(int i) {
        this.progress = i;
    }

    @Override
    public void setDone() {
        this.done = true;
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.done) {
            if (!this.minecraft.isConnectedToRealms()) {
                this.minecraft.openScreen(null);
            }
        } else {
            this.renderBackground();
            this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 70, 16777215);
            if (!Objects.equals(this.task, "")) {
                if (this.progress == 0) {
                    this.drawCenteredString(this.textRenderer, this.task, this.width / 2, 90, 16777215);
                } else {
                    this.drawCenteredString(this.textRenderer, this.task + " " + this.progress + "%", this.width / 2, 90, 16777215);
                }
            }

            super.render(i, j, f);
        }
    }
}

