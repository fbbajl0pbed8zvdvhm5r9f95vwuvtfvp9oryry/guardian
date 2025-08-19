package net.minecraft.client.gui.hud.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.packet.c2s.play.SpectatorTeleportC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.math.ColorHelper;

@Environment(EnvType.CLIENT)
public class TeleportToSpecificPlayerSpectatorCommand implements SpectatorMenuCommand {
    private final PlayerListEntry field_62209;
    private final Text name;

    public TeleportToSpecificPlayerSpectatorCommand(PlayerListEntry playerListEntry) {
        this.field_62209 = playerListEntry;
        this.name = Text.literal(playerListEntry.getProfile().getName());
    }

    @Override
    public void use(SpectatorMenu menu) {
        MinecraftClient.getInstance().getNetworkHandler().sendPacket(new SpectatorTeleportC2SPacket(this.field_62209.getProfile().getId()));
    }

    @Override
    public Text getName() {
        return this.name;
    }

    @Override
    public void renderIcon(DrawContext context, float brightness, float alpha) {
        PlayerSkinDrawer.draw(context, this.field_62209.getSkinTextures(), 2, 2, 12, ColorHelper.getWhite(alpha));
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

