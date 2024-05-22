package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
class class_433$class_9804 extends Screen {
    private static final Text field_52135 = Text.translatable("menu.feedback.title");
    public final Screen field_52134;
    private final ThreePartsLayoutWidget field_52136 = new ThreePartsLayoutWidget(this);

    protected class_433$class_9804(Screen screen) {
        super(field_52135);
        this.field_52134 = screen;
    }

    @Override
    protected void init() {
        this.field_52136.addHeader(field_52135, this.textRenderer);
        GridWidget gridWidget = this.field_52136.addBody(new GridWidget());
        gridWidget.getMainPositioner().margin(4, 4, 4, 0);
        GridWidget.Adder adder = gridWidget.createAdder(2);
        GameMenuScreen.method_60873(this, adder);
        this.field_52136.addFooter(ButtonWidget.builder(ScreenTexts.BACK, buttonWidget -> this.close()).width(200).build());
        this.field_52136.forEachChild(this::addDrawableChild);
        this.initTabNavigation();
    }

    @Override
    protected void initTabNavigation() {
        this.field_52136.refreshPositions();
    }

    @Override
    public void close() {
        this.client.setScreen(this.field_52134);
    }
}

