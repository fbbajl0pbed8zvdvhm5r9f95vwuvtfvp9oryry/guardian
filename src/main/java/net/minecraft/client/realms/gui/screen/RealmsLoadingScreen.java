package net.minecraft.client.realms.gui.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.task.RealmsTask;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class RealmsLoadingScreen extends Screen {
    private static final AtomicInteger idCounter = new AtomicInteger(0);
    private final int cancelButtonId = 666;
    private final int backButtonId = 667;
    private final Screen parent;
    private final Thread taskThread;
    private volatile String title = "";
    private volatile boolean hasMessage;
    private volatile String message;
    private volatile boolean cancelled;
    private int progress;
    private RealmsTask task;
    private int buttonWidth = 212;
    public static final String[] LOADING_ANIMATION = new String[]{
        "▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃",
        "_ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄",
        "_ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅",
        "_ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆",
        "_ _ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇",
        "_ _ _ _ _ ▃ ▄ ▅ ▆ ▇ █",
        "_ _ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇",
        "_ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆",
        "_ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅",
        "_ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄",
        "▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃",
        "▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _",
        "▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _",
        "▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _",
        "▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _ _",
        "█ ▇ ▆ ▅ ▄ ▃ _ _ _ _ _",
        "▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _ _",
        "▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _",
        "▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _",
        "▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _"
    };

    public RealmsLoadingScreen(Minecraft var1, Screen var2, RealmsTask var3) {
        super.buttons = Collections.synchronizedList(new ArrayList());
        this.minecraft = var1;
        this.parent = var2;
        this.task = var3;
        var3.setLoadingScreen(this);
        this.taskThread = new Thread(var3, "MCO Task #" + idCounter.incrementAndGet());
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
        this.buttons.add(new ButtonWidget(666, this.width / 2 - this.buttonWidth / 2, 170, this.buttonWidth, 20, I18n.translate("gui.cancel")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 666 || var1.id == 667) {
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
        this.buttons.add(new ButtonWidget(667, this.width / 2 - this.buttonWidth / 2, this.height / 4 + 120 + 12, I18n.translate("gui.back")));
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

