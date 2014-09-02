package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class LanServerEntry implements class_1803 {
    private final MultiplayerScreen parent;
    protected final MinecraftClient client;
    protected final net.minecraft.client.network.ServerEntry field_7827;
    private long time = 0L;

    protected LanServerEntry(MultiplayerScreen var1, net.minecraft.client.network.ServerEntry var2) {
        this.parent = var1;
        this.field_7827 = var2;
        this.client = MinecraftClient.getInstance();
    }

    @Override
    public void method_6700(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
        this.client.textRenderer.draw(I18n.translate("lanServer.title"), var2 + 32 + 3, var3 + 1, 16777215);
        this.client.textRenderer.draw(this.field_7827.getName(), var2 + 32 + 3, var3 + 12, 8421504);
        if (this.client.options.hideServerAddress) {
            this.client.textRenderer.draw(I18n.translate("selectServer.hiddenAddress"), var2 + 32 + 3, var3 + 12 + 11, 3158064);
        } else {
            this.client.textRenderer.draw(this.field_7827.getAddress(), var2 + 32 + 3, var3 + 12 + 11, 3158064);
        }
    }

    @Override
    public boolean method_6699(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.parent.selectEntry(var1);
        if (MinecraftClient.getTime() - this.time < 250L) {
            this.parent.connect();
        }

        this.time = MinecraftClient.getTime();
        return false;
    }

    @Override
    public void method_9473(int var1, int var2, int var3) {
    }

    @Override
    public void method_6701(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public net.minecraft.client.network.ServerEntry method_6786() {
        return this.field_7827;
    }
}

