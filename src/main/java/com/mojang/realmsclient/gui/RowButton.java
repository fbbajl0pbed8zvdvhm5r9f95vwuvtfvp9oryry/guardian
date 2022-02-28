package com.mojang.realmsclient.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.realms.RealmsObjectSelectionList;

@Environment(EnvType.CLIENT)
public abstract class RowButton {
    public final int width;
    public final int height;
    public final int xOffset;
    public final int yOffset;

    public RowButton(int width, int height, int xOffset, int yOffset) {
        this.width = width;
        this.height = height;
        this.xOffset = xOffset;
        this.yOffset = yOffset;
    }

    public void drawForRowAt(PoseStack poseStack, int x, int y, int i, int j) {
        int k = x + this.xOffset;
        int l = y + this.yOffset;
        boolean bl = i >= k && i <= k + this.width && j >= l && j <= l + this.height;
        this.draw(poseStack, k, l, bl);
    }

    protected abstract void draw(PoseStack poseStack, int x, int y, boolean showTooltip);

    public int getRight() {
        return this.xOffset + this.width;
    }

    public int getBottom() {
        return this.yOffset + this.height;
    }

    public abstract void onClick(int i);

    public static void drawButtonsInRow(
        PoseStack poseStack, List<RowButton> buttons, RealmsObjectSelectionList<?> pendingInvitations, int x, int y, int i, int j
    ) {
        for (RowButton rowButton : buttons) {
            if (pendingInvitations.getRowWidth() > rowButton.getRight()) {
                rowButton.drawForRowAt(poseStack, x, y, i, j);
            }
        }
    }

    public static void rowButtonMouseClicked(
        RealmsObjectSelectionList<?> realmsObjectSelectionList, ObjectSelectionList.Entry<?> entry, List<RowButton> list, int i, double d, double e
    ) {
        if (i == 0) {
            int j = realmsObjectSelectionList.children().indexOf(entry);
            if (j > -1) {
                realmsObjectSelectionList.selectItem(j);
                int k = realmsObjectSelectionList.getRowLeft();
                int l = realmsObjectSelectionList.getRowTop(j);
                int m = (int)(d - k);
                int n = (int)(e - l);

                for (RowButton rowButton : list) {
                    if (m >= rowButton.xOffset && m <= rowButton.getRight() && n >= rowButton.yOffset && n <= rowButton.getBottom()) {
                        rowButton.onClick(j);
                    }
                }
            }
        }
    }
}

