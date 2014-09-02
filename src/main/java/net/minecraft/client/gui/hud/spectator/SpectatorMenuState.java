package net.minecraft.client.gui.hud.spectator;

import com.google.common.base.Objects;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SpectatorMenuState {
    private final SpectatorMenuCommandGroup group;
    private final List commands;
    private final int selectedSlot;

    public SpectatorMenuState(SpectatorMenuCommandGroup var1, List var2, int var3) {
        this.group = var1;
        this.commands = var2;
        this.selectedSlot = var3;
    }

    public SpectatorMenuCommand getCommand(int var1) {
        return var1 >= 0 && var1 < this.commands.size()
            ? (SpectatorMenuCommand)Objects.firstNonNull(this.commands.get(var1), SpectatorMenu.BLANK_COMMAND)
            : SpectatorMenu.BLANK_COMMAND;
    }

    public int getSelectedSlot() {
        return this.selectedSlot;
    }
}

