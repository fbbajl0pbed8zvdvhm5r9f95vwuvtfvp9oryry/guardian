package net.minecraft.client.gui.hud.spectator;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2323;
import net.minecraft.class_2324;
import net.minecraft.class_4750;

@Environment(EnvType.CLIENT)
public class SpectatorMenu {
    private static final SpectatorMenuCommand CLOSE_COMMAND = new class_2323(null);
    private static final SpectatorMenuCommand PREVIOUS_PAGE_COMMAND = new class_2324(-1, true);
    private static final SpectatorMenuCommand NEXT_PAGE_COMMAND = new class_2324(1, true);
    private static final SpectatorMenuCommand DISABLED_NEXT_PAGE_COMMAND = new class_2324(1, false);
    public static final SpectatorMenuCommand BLANK_COMMAND = new class_4750();
    private final SpectatorMenuCloseCallback closeCallback;
    private final List stateStack = Lists.newArrayList();
    private SpectatorMenuCommandGroup currentGroup;
    private int selectedSlot = -1;
    private int page;

    public SpectatorMenu(SpectatorMenuCloseCallback var1) {
        this.currentGroup = new RootSpectatorCommandGroup();
        this.closeCallback = var1;
    }

    public SpectatorMenuCommand getCommand(int var1) {
        int var2 = var1 + this.page * 6;
        if (this.page > 0 && var1 == 0) {
            return PREVIOUS_PAGE_COMMAND;
        } else if (var1 == 7) {
            return var2 < this.currentGroup.getCommands().size() ? NEXT_PAGE_COMMAND : DISABLED_NEXT_PAGE_COMMAND;
        } else if (var1 == 8) {
            return CLOSE_COMMAND;
        } else {
            return var2 >= 0 && var2 < this.currentGroup.getCommands().size()
                ? (SpectatorMenuCommand)Objects.firstNonNull(this.currentGroup.getCommands().get(var2), BLANK_COMMAND)
                : BLANK_COMMAND;
        }
    }

    public List getCommands() {
        ArrayList var1 = Lists.newArrayList();

        for (int var2 = 0; var2 <= 8; var2++) {
            var1.add(this.getCommand(var2));
        }

        return var1;
    }

    public SpectatorMenuCommand getSelectedCommand() {
        return this.getCommand(this.selectedSlot);
    }

    public SpectatorMenuCommandGroup getCurrentGroup() {
        return this.currentGroup;
    }

    public void useCommand(int var1) {
        SpectatorMenuCommand var2 = this.getCommand(var1);
        if (var2 != BLANK_COMMAND) {
            if (this.selectedSlot == var1 && var2.isEnabled()) {
                var2.use(this);
            } else {
                this.selectedSlot = var1;
            }
        }
    }

    public void close() {
        this.closeCallback.close(this);
    }

    public int getSelectedSlot() {
        return this.selectedSlot;
    }

    public void selectElement(SpectatorMenuCommandGroup var1) {
        this.stateStack.add(this.getCurrentState());
        this.currentGroup = var1;
        this.selectedSlot = -1;
        this.page = 0;
    }

    public SpectatorMenuState getCurrentState() {
        return new SpectatorMenuState(this.currentGroup, this.getCommands(), this.selectedSlot);
    }
}

