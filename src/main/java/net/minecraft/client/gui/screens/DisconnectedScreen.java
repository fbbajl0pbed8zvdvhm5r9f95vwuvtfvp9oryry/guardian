package net.minecraft.client.gui.screens;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class DisconnectedScreen extends Screen {
    private static final Component TO_SERVER_LIST = Component.translatable("gui.toMenu");
    private static final Component TO_TITLE = Component.translatable("gui.toTitle");
    private final Screen parent;
    private final Component reason;
    private final Component buttonText;
    private final GridLayout layout;

    public DisconnectedScreen(Screen screen, Component component, Component component2) {
        this(screen, component, component2, TO_SERVER_LIST);
    }

    public DisconnectedScreen(Screen screen, Component component, Component component2, Component component3) {
        super(component);
        this.layout = new GridLayout();
        this.parent = screen;
        this.reason = component2;
        this.buttonText = component3;
    }

    protected void init() {
        this.layout.defaultCellSetting().alignHorizontallyCenter().padding(10);
        GridLayout.RowHelper rowHelper = this.layout.createRowHelper(1);
        rowHelper.addChild(new StringWidget(this.title, this.font));
        rowHelper.addChild((new MultiLineTextWidget(this.reason, this.font)).setMaxWidth(this.width - 50).setCentered(true));
        Button button2;
        if (this.minecraft.allowsMultiplayer()) {
            button2 = Button.builder(this.buttonText, (button) -> {
                this.minecraft.setScreen(this.parent);
            }).build();
        } else {
            button2 = Button.builder(TO_TITLE, (button) -> {
                this.minecraft.setScreen(new TitleScreen());
            }).build();
        }

        rowHelper.addChild(button2);
        this.layout.arrangeElements();
        this.layout.visitWidgets(this::addRenderableWidget);
        this.repositionElements();
    }

    protected void repositionElements() {
        FrameLayout.centerInRectangle(this.layout, this.getRectangle());
    }

    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(this.title, this.reason);
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, i, j, f);
    }
}

