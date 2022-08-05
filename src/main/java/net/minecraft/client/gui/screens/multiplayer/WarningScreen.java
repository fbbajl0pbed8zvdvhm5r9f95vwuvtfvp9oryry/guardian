package net.minecraft.client.gui.screens.multiplayer;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public abstract class WarningScreen extends Screen {
    private final Component content;
    @Nullable
    private final Component check;
    private final Component narration;
    @Nullable
    protected Checkbox stopShowing;
    private MultiLineLabel message = MultiLineLabel.EMPTY;

    protected WarningScreen(Component title, Component content, Component narration) {
        this(title, content, null, narration);
    }

    protected WarningScreen(Component title, Component content, @Nullable Component check, Component narration) {
        super(title);
        this.content = content;
        this.check = check;
        this.narration = narration;
    }

    protected abstract void initButtons(int yOffset);

    @Override
    protected void init() {
        super.init();
        this.message = MultiLineLabel.create(this.font, this.content, this.width - 100);
        int i = (this.message.getLineCount() + 1) * this.getLineHeight();
        if (this.check != null) {
            int j = this.font.width(this.check);
            this.stopShowing = new Checkbox(this.width / 2 - j / 2 - 8, 76 + i, j + 24, 20, this.check, false);
            this.addRenderableWidget(this.stopShowing);
        }

        this.initButtons(i);
    }

    @Override
    public Component getNarrationMessage() {
        return this.narration;
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        this.renderTitle(poseStack);
        int i = this.width / 2 - this.message.getWidth() / 2;
        this.message.renderLeftAligned(poseStack, i, 70, this.getLineHeight(), 16777215);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    protected void renderTitle(PoseStack poseStack) {
        drawString(poseStack, this.font, this.title, 25, 30, 16777215);
    }

    protected int getLineHeight() {
        return 9 * 2;
    }
}

