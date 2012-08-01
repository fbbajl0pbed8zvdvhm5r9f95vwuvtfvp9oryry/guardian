package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConfirmChatLinkScreen;
import net.minecraft.client.gui.screen.Screen;

@Environment(EnvType.CLIENT)
class class_360 extends ConfirmChatLinkScreen {
    class_360(ChatScreen var1, Screen var2, String var3, int var4, class_373 var5) {
        super(var2, var3, var4);
        this.field_1076 = var1;
        this.field_1075 = var5;
    }

    @Override
    public void copyToClipboard() {
        setClipboard(this.field_1075.method_994());
    }
}

