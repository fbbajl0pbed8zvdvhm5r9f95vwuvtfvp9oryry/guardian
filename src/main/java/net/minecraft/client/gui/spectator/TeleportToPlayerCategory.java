package net.minecraft.client.gui.spectator;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class TeleportToPlayerCategory implements SpectatorMenuCategory, SpectatorMenuItem {
    private static final Ordering PLAYER_ORDERING = Ordering.from(new TeleportToPlayerCategory__07094584());
    private final List items = Lists.newArrayList();

    public TeleportToPlayerCategory() {
        Minecraft var1 = Minecraft.getInstance();

        for (GameProfile var4 : PLAYER_ORDERING.sortedCopy(
            Iterables.transform(var1.getNetworkHandler().getOnlinePlayers(), new TeleportToPlayerCategory__35382449(this))
        )) {
            this.items.add(new PlayerMenuItem(var4));
        }
    }

    public TeleportToPlayerCategory(Collection var1) {
        for (GameProfile var3 : PLAYER_ORDERING.sortedCopy(var1)) {
            this.items.add(new PlayerMenuItem(var3));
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
    public void render(int var1) {
        Minecraft.getInstance().getTextureManager().bind(SpectatorGui.SPECTATOR_WIDGETS_LOCATION);
        GuiElement.drawTexture(0, 0, 0.0F, 0.0F, 16, 16, 256.0F, 256.0F);
    }
}

