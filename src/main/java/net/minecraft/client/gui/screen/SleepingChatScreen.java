package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;

@Environment(EnvType.CLIENT)
public class SleepingChatScreen extends ChatScreen {
    @Override
    public void method_21947() {
        super.method_21947();
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, this.field_22536 - 40, I18n.translate("multiplayer.stopSleeping")));
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.stopSleeping();
        } else if (var2 != 28 && var2 != 156) {
            super.method_21924(var1, var2);
        } else {
            String var3 = this.chatField.getText().trim();
            if (!var3.isEmpty()) {
                this.field_22534.field_3805.method_1262(var3);
            }

            this.chatField.setText("");
            this.field_22534.inGameHud.getChatHud().resetScroll();
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 1) {
            this.stopSleeping();
        } else {
            super.method_21930(var1);
        }
    }

    private void stopSleeping() {
        ClientPlayNetworkHandler var1 = this.field_22534.field_3805.field_1667;
        var1.sendPacket(new ClientCommandC2SPacket(this.field_22534.field_3805, 3));
    }
}

