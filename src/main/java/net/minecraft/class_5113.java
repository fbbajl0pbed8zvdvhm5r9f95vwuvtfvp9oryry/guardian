package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_373;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConfirmChatLinkScreen;
import net.minecraft.client.gui.screen.Screen;

@Environment(EnvType.CLIENT)
class class_5113 extends ConfirmChatLinkScreen {
    class_5113(ChatScreen var1, Screen var2, String var3, int var4, class_373 var5) {
        super(var2, var3, var4);
        this.field_23076 = var1;
        this.field_23075 = var5;
    }

    @Override
    public void method_22508() {
        setClipboard(this.field_23075.method_994());
    }
}

