package net.minecraft.client.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class ConfirmScreen extends Screen {
    private static final int LABEL_Y = 90;
    private final Component title2;
    private MultiLineLabel message;
    protected Component yesButton;
    protected Component noButton;
    private int delayTicker;
    protected final BooleanConsumer callback;
    private final List<Button> exitButtons;

    public ConfirmScreen(BooleanConsumer booleanConsumer, Component component, Component component2) {
        this(booleanConsumer, component, component2, CommonComponents.GUI_YES, CommonComponents.GUI_NO);
    }

    public ConfirmScreen(BooleanConsumer booleanConsumer, Component component, Component component2, Component component3, Component component4) {
        super(component);
        this.message = MultiLineLabel.EMPTY;
        this.exitButtons = Lists.newArrayList();
        this.callback = booleanConsumer;
        this.title2 = component2;
        this.yesButton = component3;
        this.noButton = component4;
    }

    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), this.title2);
    }

    protected void init() {
        super.init();
        this.message = MultiLineLabel.create(this.font, this.title2, this.width - 50);
        int var10000 = this.message.getLineCount();
        Objects.requireNonNull(this.font);
        int i = var10000 * 9;
        int j = Mth.clamp(90 + i + 12, this.height / 6 + 96, this.height - 24);
        this.exitButtons.clear();
        this.addButtons(j);
    }

    protected void addButtons(int i) {
        this.addExitButton(new Button(this.width / 2 - 155, i, 150, 20, this.yesButton, (button) -> {
            this.callback.accept(true);
        }));
        this.addExitButton(new Button(this.width / 2 - 155 + 160, i, 150, 20, this.noButton, (button) -> {
            this.callback.accept(false);
        }));
    }

    protected void addExitButton(Button button) {
        this.exitButtons.add((Button)this.addRenderableWidget(button));
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderBackground(poseStack);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 70, 16777215);
        this.message.renderCentered(poseStack, this.width / 2, 90);
        super.render(poseStack, i, j, f);
    }

    public void setDelay(int i) {
        this.delayTicker = i;

        Button button;
        for(Iterator var2 = this.exitButtons.iterator(); var2.hasNext(); button.active = false) {
            button = (Button)var2.next();
        }

    }

    public void tick() {
        super.tick();
        Button button;
        if (--this.delayTicker == 0) {
            for(Iterator var1 = this.exitButtons.iterator(); var1.hasNext(); button.active = true) {
                button = (Button)var1.next();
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

