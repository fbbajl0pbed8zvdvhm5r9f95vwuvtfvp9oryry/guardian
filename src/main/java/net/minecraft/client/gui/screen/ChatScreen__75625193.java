package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ChatMessageUri;

@Environment(EnvType.CLIENT)
class ChatScreen__75625193 extends ConfirmChatLinkScreen {
    ChatScreen__75625193(ChatScreen var1, Screen var2, String var3, int var4, ChatMessageUri var5) {
        super(var2, var3, var4);
        this.f_34202043 = var1;
        this.f_88776954 = var5;
    }

    @Override
    public void copyChatLink() {
        setClipboard(this.f_88776954.getRawUri());
    }
}

