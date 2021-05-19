package net.minecraft.client.gui.screens.multiplayer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

@Environment(EnvType.CLIENT)
public class SafetyScreen extends Screen {
    private final Screen previous;
    private static final Component TITLE;
    private static final Component CONTENT;
    private static final Component CHECK;
    private static final Component NARRATION;
    private Checkbox stopShowing;
    private MultiLineLabel message;

    public SafetyScreen(Screen screen) {
        super(NarratorChatListener.NO_TITLE);
        this.message = MultiLineLabel.EMPTY;
        this.previous = screen;
    }

    protected void init() {
        super.init();
        this.message = MultiLineLabel.create(this.font, CONTENT, this.width - 50);
        int var10000 = this.message.getLineCount() + 1;
        Objects.requireNonNull(this.font);
        int i = var10000 * 9 * 2;
        this.addRenderableWidget(new Button(this.width / 2 - 155, 100 + i, 150, 20, CommonComponents.GUI_PROCEED, (button) -> {
            if (this.stopShowing.selected()) {
                this.minecraft.options.skipMultiplayerWarning = true;
                this.minecraft.options.save();
            }

            this.minecraft.setScreen(new JoinMultiplayerScreen(this.previous));
        }));
        this.addRenderableWidget(new Button(this.width / 2 - 155 + 160, 100 + i, 150, 20, CommonComponents.GUI_BACK, (button) -> {
            this.minecraft.setScreen(this.previous);
        }));
        this.stopShowing = new Checkbox(this.width / 2 - 155 + 80, 76 + i, 150, 20, CHECK, false);
        this.addRenderableWidget(this.stopShowing);
    }

    public Component getNarrationMessage() {
        return NARRATION;
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderDirtBackground(0);
        drawString(poseStack, this.font, TITLE, 25, 30, 16777215);
        MultiLineLabel var10000 = this.message;
        Objects.requireNonNull(this.font);
        var10000.renderLeftAligned(poseStack, 25, 70, 9 * 2, 16777215);
        super.render(poseStack, i, j, f);
    }

    static {
        TITLE = (new TranslatableComponent("multiplayerWarning.header")).withStyle(ChatFormatting.BOLD);
        CONTENT = new TranslatableComponent("multiplayerWarning.message");
        CHECK = new TranslatableComponent("multiplayerWarning.check");
        NARRATION = TITLE.copy().append("\n").append(CONTENT);
    }
}

