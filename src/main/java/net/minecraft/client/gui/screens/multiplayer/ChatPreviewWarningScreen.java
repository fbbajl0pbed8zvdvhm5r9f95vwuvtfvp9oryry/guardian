package net.minecraft.client.gui.screens.multiplayer;

import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.chat.ChatPreviewStatus;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class ChatPreviewWarningScreen extends WarningScreen {
    private static final Component TITLE;
    private static final Component CHECK;
    private final ServerData serverData;
    @Nullable
    private final Screen lastScreen;

    private static Component content() {
        ChatPreviewStatus chatPreviewStatus = (ChatPreviewStatus)Minecraft.getInstance().options.chatPreview().get();
        return Component.translatable("chatPreview.warning.content", chatPreviewStatus.getCaption());
    }

    public ChatPreviewWarningScreen(@Nullable Screen screen, ServerData serverData) {
        super(TITLE, content(), CHECK, CommonComponents.joinForNarration(TITLE, content()));
        this.serverData = serverData;
        this.lastScreen = screen;
    }

    protected void initButtons(int i) {
        this.addRenderableWidget(new Button(this.width / 2 - 155, 100 + i, 150, 20, Component.translatable("menu.disconnect"), (button) -> {
            this.minecraft.level.disconnect();
            this.minecraft.clearLevel();
            this.minecraft.setScreen(new JoinMultiplayerScreen(new TitleScreen()));
        }));
        this.addRenderableWidget(new Button(this.width / 2 + 5, 100 + i, 150, 20, CommonComponents.GUI_PROCEED, (button) -> {
            this.updateOptions();
            this.onClose();
        }));
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    private void updateOptions() {
        if (this.stopShowing != null && this.stopShowing.selected()) {
            ServerData.ChatPreview chatPreview = this.serverData.getChatPreview();
            if (chatPreview != null) {
                chatPreview.acknowledge();
                ServerList.saveSingleServer(this.serverData);
            }
        }

    }

    protected int getLineHeight() {
        Objects.requireNonNull(this.font);
        return 9 * 3 / 2;
    }

    public void onClose() {
        this.minecraft.setScreen(this.lastScreen);
    }

    static {
        TITLE = Component.translatable("chatPreview.warning.title").withStyle(ChatFormatting.BOLD);
        CHECK = Component.translatable("chatPreview.warning.check");
    }
}

