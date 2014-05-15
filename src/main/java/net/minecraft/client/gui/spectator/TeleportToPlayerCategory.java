package net.minecraft.client.gui.spectator;

import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import java.util.Collection;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public class TeleportToPlayerCategory implements SpectatorMenuCategory, SpectatorMenuItem {
    private static final Ordering PLAYER_ORDERING = Ordering.from(new TeleportToPlayerCategory__07094584());
    private final List items = Lists.newArrayList();

    public TeleportToPlayerCategory() {
        this(PLAYER_ORDERING.sortedCopy(Minecraft.getInstance().getNetworkHandler().getOnlinePlayers()));
    }

    public TeleportToPlayerCategory(Collection var1) {
        for (PlayerInfo var3 : PLAYER_ORDERING.sortedCopy(var1)) {
            if (var3.getGameMode() != WorldSettings__GameMode.SPECTATOR) {
                this.items.add(new PlayerMenuItem(var3.getProfile()));
            }
        }
    }

    @Override
    public List getItems() {
        return this.items;
    }

    @Override
    public Text getPrompt() {
        return new LiteralText("Select a player to teleport to");
    }

    @Override
    public void select(SpectatorMenu var1) {
        var1.setCategory(this);
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText("Teleport to player");
    }

    @Override
    public void render(float var1, int var2) {
        Minecraft.getInstance().getTextureManager().bind(SpectatorGui.SPECTATOR_WIDGETS_LOCATION);
        GuiElement.drawTexture(0, 0, 0.0F, 0.0F, 16, 16, 256.0F, 256.0F);
    }

    @Override
    public boolean isEnabled() {
        return !this.items.isEmpty();
    }
}

