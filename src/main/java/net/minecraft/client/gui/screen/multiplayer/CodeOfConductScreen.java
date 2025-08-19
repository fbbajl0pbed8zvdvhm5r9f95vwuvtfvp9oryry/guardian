package net.minecraft.client.gui.screen.multiplayer;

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
public class CodeOfConductScreen extends WarningScreen {
    private static final Text TITLE_TEXT = Text.translatable("multiplayer.codeOfConduct.title").formatted(Formatting.BOLD);
    private static final Text CHECK_TEXT = Text.translatable("multiplayer.codeOfConduct.check");
    @Nullable
    private final ServerInfo serverInfo;
    private final String rawCodeOfConduct;
    private final BooleanConsumer callback;

    private CodeOfConductScreen(@Nullable ServerInfo serverInfo, Text codeOfConductText, String rawCodeOfConduct, BooleanConsumer callback) {
        super(TITLE_TEXT, codeOfConductText, CHECK_TEXT, TITLE_TEXT.copy().append("\n").append(codeOfConductText));
        this.serverInfo = serverInfo;
        this.rawCodeOfConduct = rawCodeOfConduct;
        this.callback = callback;
    }

    public CodeOfConductScreen(@Nullable ServerInfo serverInfo, String codeOfConductText, BooleanConsumer callback) {
        this(serverInfo, Text.literal(codeOfConductText), codeOfConductText, callback);
    }

    @Override
    protected LayoutWidget getLayout() {
        DirectionalLayoutWidget directionalLayoutWidget = DirectionalLayoutWidget.horizontal().spacing(8);
        directionalLayoutWidget.add(ButtonWidget.builder(ScreenTexts.ACKNOWLEDGE, button -> this.onAnswer(true)).build());
        directionalLayoutWidget.add(ButtonWidget.builder(ScreenTexts.DISCONNECT, button -> this.onAnswer(false)).build());
        return directionalLayoutWidget;
    }

    private void onAnswer(boolean acknowledged) {
        this.callback.accept(acknowledged);
        if (this.serverInfo != null) {
            if (acknowledged && this.checkbox.isChecked()) {
                this.serverInfo.setAcceptedCodeOfConduct(this.rawCodeOfConduct);
            } else {
                this.serverInfo.resetAcceptedCodeOfConduct();
            }

            ServerList.updateServerListEntry(this.serverInfo);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}

