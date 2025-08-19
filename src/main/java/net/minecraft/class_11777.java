package net.minecraft;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.WarningScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.LayoutWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
public class class_11777 extends WarningScreen {
    private static final Text field_62173 = Text.translatable("multiplayer.codeOfConduct.title").formatted(Formatting.BOLD);
    private static final Text field_62174 = Text.translatable("multiplayer.codeOfConduct.check");
    @Nullable
    private final ServerInfo field_62175;
    private final String field_62176;
    private final BooleanConsumer field_62177;

    private class_11777(@Nullable ServerInfo serverInfo, Text text, String string, BooleanConsumer booleanConsumer) {
        super(field_62173, text, field_62174, field_62173.copy().append("\n").append(text));
        this.field_62175 = serverInfo;
        this.field_62176 = string;
        this.field_62177 = booleanConsumer;
    }

    public class_11777(@Nullable ServerInfo serverInfo, String string, BooleanConsumer booleanConsumer) {
        this(serverInfo, Text.literal(string), string, booleanConsumer);
    }

    @Override
    protected LayoutWidget getLayout() {
        DirectionalLayoutWidget directionalLayoutWidget = DirectionalLayoutWidget.horizontal().spacing(8);
        directionalLayoutWidget.add(ButtonWidget.builder(ScreenTexts.ACKNOWLEDGE, buttonWidget -> this.method_73434(true)).build());
        directionalLayoutWidget.add(ButtonWidget.builder(ScreenTexts.DISCONNECT, buttonWidget -> this.method_73434(false)).build());
        return directionalLayoutWidget;
    }

    private void method_73434(boolean bl) {
        this.field_62177.accept(bl);
        if (this.field_62175 != null) {
            if (bl && this.checkbox.isChecked()) {
                this.field_62175.method_73473(this.field_62176);
            } else {
                this.field_62175.method_73474();
            }

            ServerList.updateServerListEntry(this.field_62175);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}

