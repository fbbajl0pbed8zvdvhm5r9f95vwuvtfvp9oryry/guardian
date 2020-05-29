package net.minecraft.client.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

@Environment(EnvType.CLIENT)
public class ConfirmScreen extends Screen {
    private final Component title2;
    private final List<FormattedText> lines;
    protected Component yesButton;
    protected Component noButton;
    private int delayTicker;
    protected final BooleanConsumer callback;

    public ConfirmScreen(BooleanConsumer booleanConsumer, Component component, Component component2) {
        this(booleanConsumer, component, component2, CommonComponents.GUI_YES, CommonComponents.GUI_NO);
    }

    public ConfirmScreen(BooleanConsumer booleanConsumer, Component component, Component component2, Component component3, Component component4) {
        super(component);
        this.lines = Lists.newArrayList();
        this.callback = booleanConsumer;
        this.title2 = component2;
        this.yesButton = component3;
        this.noButton = component4;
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
        this.lines.addAll(this.font.split(this.title2, this.width - 50));
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderBackground(poseStack);
        this.drawCenteredString(poseStack, this.font, this.title, this.width / 2, 70, 16777215);
        int k = 90;

        for(Iterator var6 = this.lines.iterator(); var6.hasNext(); k += 9) {
            FormattedText formattedText = (FormattedText)var6.next();
            this.drawCenteredString(poseStack, this.font, formattedText, this.width / 2, k, 16777215);
            this.font.getClass();
        }

        super.render(poseStack, i, j, f);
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

