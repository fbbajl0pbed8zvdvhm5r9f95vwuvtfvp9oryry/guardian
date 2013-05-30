package net.minecraft.client.realms.gui.screen;

import java.util.ArrayList;
import java.util.Collections;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.task.RealmsTask;

@Environment(EnvType.CLIENT)
public class RealmsLoadingScreen extends Screen {
    private final int cancelButtonId = 666;
    private final Screen parent;
    private final Thread taskThread;
    private volatile String title = "";
    private volatile boolean hasMessage = false;
    private volatile String message;
    private volatile boolean cancelled = false;
    private int progress = 0;
    private RealmsTask task;
    public static final String[] LOADING_ANIMATION = new String[]{
        "‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ",
        "_ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ",
        "_ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ",
        "_ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ",
        "_ _ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá",
        "_ _ _ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà",
        "_ _ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá",
        "_ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ",
        "_ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ",
        "_ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ",
        "‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ",
        "‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _",
        "‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _",
        "‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _",
        "‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _ _",
        "‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _ _ _",
        "‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _ _",
        "‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _",
        "‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _",
        "‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _"
    };

    public RealmsLoadingScreen(Minecraft var1, Screen var2, RealmsTask var3) {
        super.buttons = Collections.synchronizedList(new ArrayList());
        this.minecraft = var1;
        this.parent = var2;
        this.task = var3;
        var3.setLoadingScreen(this);
        this.taskThread = new Thread(var3);
    }

    public void start() {
        this.taskThread.start();
    }

    @Override
    public void tick() {
        super.tick();
        this.progress++;
        this.task.tick();
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        this.task.init();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 666) {
            this.cancelled = true;
            this.minecraft.openScreen(this.parent);
        }

        this.task.buttonClicked(var1);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, this.height / 2 - 50, 16777215);
        this.drawCenteredString(this.textRenderer, "", this.width / 2, this.height / 2 - 10, 16777215);
        if (!this.hasMessage) {
            this.drawCenteredString(
                this.textRenderer, LOADING_ANIMATION[this.progress % LOADING_ANIMATION.length], this.width / 2, this.height / 2 + 15, 8421504
            );
        }

        if (this.hasMessage) {
            this.drawCenteredString(this.textRenderer, this.message, this.width / 2, this.height / 2 + 15, 16711680);
        }

        super.render(var1, var2, var3);
    }

    public void setMessage(String var1) {
        this.hasMessage = true;
        this.message = var1;
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(666, this.width / 2 - 100, this.height / 4 + 120 + 12, "Back"));
    }

    public Minecraft getMinecraft() {
        return this.minecraft;
    }

    public void setTitle(String var1) {
        this.title = var1;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }
}

