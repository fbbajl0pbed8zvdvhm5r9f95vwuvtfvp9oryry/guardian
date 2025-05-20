package net.minecraft.client.gui.screens.dialog;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.ClickAction;
import net.minecraft.server.dialog.SimpleDialog;

@Environment(EnvType.CLIENT)
public class SimpleDialogScreen<T extends SimpleDialog> extends DialogScreen<T> {
    public SimpleDialogScreen(@Nullable Screen screen, T simpleDialog, DialogConnectionAccess dialogConnectionAccess) {
        super(screen, simpleDialog, dialogConnectionAccess);
    }

    protected void updateHeaderAndFooter(HeaderAndFooterLayout headerAndFooterLayout, T simpleDialog, DialogConnectionAccess dialogConnectionAccess) {
        super.updateHeaderAndFooter(headerAndFooterLayout, simpleDialog, dialogConnectionAccess);
        LinearLayout linearLayout = LinearLayout.horizontal().spacing(8);

        for (ClickAction clickAction : simpleDialog.mainActions()) {
            linearLayout.addChild(this.createClickActionButton(clickAction).build());
        }

        headerAndFooterLayout.addToFooter(linearLayout);
    }
}

