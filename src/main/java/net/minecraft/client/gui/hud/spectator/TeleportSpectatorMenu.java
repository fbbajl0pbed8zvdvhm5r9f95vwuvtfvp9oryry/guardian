package net.minecraft.client.gui.hud.spectator;

import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import java.util.Collection;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4751;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.hud.SpectatorHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class TeleportSpectatorMenu implements SpectatorMenuCommandGroup, SpectatorMenuCommand {
    private static final Ordering ORDERING = Ordering.from(new class_4751());
    private final List elements = Lists.newArrayList();

    public TeleportSpectatorMenu() {
        this(ORDERING.sortedCopy(MinecraftClient.getInstance().getNetworkHandler().getPlayerList()));
    }

    public TeleportSpectatorMenu(Collection var1) {
        for (PlayerListEntry var3 : ORDERING.sortedCopy(var1)) {
            if (var3.getGameMode() != GameMode.SPECTATOR) {
                this.elements.add(new TeleportToSpecificPlayerSpectatorCommand(var3.getProfile()));
            }
        }
    }

    @Override
    public List getCommands() {
        return this.elements;
    }

    @Override
    public Text getPrompt() {
        return new LiteralText("Select a player to teleport to");
    }

    @Override
    public void use(SpectatorMenu var1) {
        var1.selectElement(this);
    }

    @Override
    public Text getName() {
        return new LiteralText("Teleport to player");
    }

    @Override
    public void renderIcon(float var1, int var2) {
        MinecraftClient.getInstance().getTextureManager().bindTexture(SpectatorHud.SPECTATOR_TEXTURE);
        DrawableHelper.drawTexture(0, 0, 0.0F, 0.0F, 16, 16, 256.0F, 256.0F);
    }

    @Override
    public boolean isEnabled() {
        return !this.elements.isEmpty();
    }
}

