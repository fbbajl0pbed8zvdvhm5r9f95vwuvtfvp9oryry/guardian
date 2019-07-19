package net.minecraft.client.gui.screens;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class ConfirmScreen extends Screen {
    private final Component title2;
    private final List<String> lines;
    protected String yesButton;
    protected String noButton;
    private int delayTicker;
    protected final BooleanConsumer callback;

    public ConfirmScreen(BooleanConsumer booleanConsumer, Component component, Component component2) {
        this(booleanConsumer, component, component2, I18n.get("gui.yes"), I18n.get("gui.no"));
    }

    public ConfirmScreen(BooleanConsumer booleanConsumer, Component component, Component component2, String string, String string2) {
        super(component);
        this.lines = Lists.newArrayList();
        this.callback = booleanConsumer;
        this.title2 = component2;
        this.yesButton = string;
        this.noButton = string2;
    }

    public String getNarrationMessage() {
        return super.getNarrationMessage() + ". " + this.title2.getString();
    }

    protected void init() {
        super.init();
        this.addButton(new Button(this.width / 2 - 155, this.height / 6 + 96, 150, 20, this.yesButton, (button) -> {
            this.callback.accept(true);
        }));
        this.addButton(new Button(this.width / 2 - 155 + 160, this.height / 6 + 96, 150, 20, this.noButton, (button) -> {
            this.callback.accept(false);
        }));
        this.lines.clear();
        this.lines.addAll(this.font.split(this.title2.getColoredString(), this.width - 50));
    }

    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getColoredString(), this.width / 2, 70, 16777215);
        int k = 90;

        for(Iterator var5 = this.lines.iterator(); var5.hasNext(); k += 9) {
            String string = (String)var5.next();
            this.drawCenteredString(this.font, string, this.width / 2, k, 16777215);
            this.font.getClass();
        }

        super.render(i, j, f);
    }

    public void setDelay(int i) {
        this.delayTicker = i;

        AbstractWidget abstractWidget;
        for(Iterator var2 = this.buttons.iterator(); var2.hasNext(); abstractWidget.active = false) {
            abstractWidget = (AbstractWidget)var2.next();
        }

    }

    public void tick() {
        super.tick();
        AbstractWidget abstractWidget;
        if (--this.delayTicker == 0) {
            for(Iterator var1 = this.buttons.iterator(); var1.hasNext(); abstractWidget.active = true) {
                abstractWidget = (AbstractWidget)var1.next();
            }
        }

    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.callback.accept(false);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }
}

