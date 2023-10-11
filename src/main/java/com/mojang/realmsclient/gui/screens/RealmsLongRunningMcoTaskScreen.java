package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.exception.RealmsDefaultUncaughtExceptionHandler;
import com.mojang.realmsclient.util.task.LongRunningTask;
import java.time.Duration;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.RepeatedNarrator;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsLongRunningMcoTaskScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final RepeatedNarrator REPEATED_NARRATOR = new RepeatedNarrator(Duration.ofSeconds(5L));
    private final List<LongRunningTask> queuedTasks;
    private final Screen lastScreen;
    private final LinearLayout layout = LinearLayout.vertical();
    private volatile Component title;
    @Nullable
    private LoadingDotsWidget loadingDotsWidget;

    public RealmsLongRunningMcoTaskScreen(Screen screen, LongRunningTask... longRunningTasks) {
        super(GameNarrator.NO_TITLE);
        this.lastScreen = screen;
        this.queuedTasks = List.of(longRunningTasks);
        if (this.queuedTasks.isEmpty()) {
            throw new IllegalArgumentException("No tasks added");
        } else {
            this.title = ((LongRunningTask)this.queuedTasks.get(0)).getTitle();
            Runnable runnable = () -> {
                LongRunningTask[] var2 = longRunningTasks;
                int var3 = longRunningTasks.length;

                for(int var4 = 0; var4 < var3; ++var4) {
                    LongRunningTask longRunningTask = var2[var4];
                    this.setTitle(longRunningTask.getTitle());
                    if (longRunningTask.aborted()) {
                        break;
                    }

                    longRunningTask.run();
                }

            };
            Thread thread = new Thread(runnable, "Realms-long-running-task");
            thread.setUncaughtExceptionHandler(new RealmsDefaultUncaughtExceptionHandler(LOGGER));
            thread.start();
        }
    }

    public void tick() {
        super.tick();
        if (this.loadingDotsWidget != null) {
            REPEATED_NARRATOR.narrate(this.minecraft.getNarrator(), this.loadingDotsWidget.getMessage());
        }

    }

    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.cancel();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    public void init() {
        this.layout.defaultCellSetting().alignHorizontallyCenter();
        this.loadingDotsWidget = new LoadingDotsWidget(this.font, this.title);
        this.layout.addChild(this.loadingDotsWidget, (Consumer)((layoutSettings) -> {
            layoutSettings.paddingBottom(30);
        }));
        this.layout.addChild(Button.builder(CommonComponents.GUI_CANCEL, (button) -> {
            this.cancel();
        }).build());
        this.layout.visitWidgets((guiEventListener) -> {
            AbstractWidget var10000 = (AbstractWidget)this.addRenderableWidget(guiEventListener);
        });
        this.repositionElements();
    }

    protected void repositionElements() {
        this.layout.arrangeElements();
        FrameLayout.centerInRectangle(this.layout, this.getRectangle());
    }

    protected void cancel() {
        Iterator var1 = this.queuedTasks.iterator();

        while(var1.hasNext()) {
            LongRunningTask longRunningTask = (LongRunningTask)var1.next();
            longRunningTask.abortTask();
        }

        this.minecraft.setScreen(this.lastScreen);
    }

    public void setTitle(Component component) {
        if (this.loadingDotsWidget != null) {
            this.loadingDotsWidget.setMessage(component);
        }

        this.title = component;
    }
}

