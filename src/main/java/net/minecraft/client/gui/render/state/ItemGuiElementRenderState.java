package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public final class ItemGuiElementRenderState implements GuiElementRenderState {
    private final String field_60991;
    private final Matrix3x2f field_60992;
    private final ItemRenderState field_60993;
    private final int field_60994;
    private final int field_60995;
    @Nullable
    private final ScreenRect field_60996;
    @Nullable
    private final ScreenRect field_60997;
    @Nullable
    private final ScreenRect field_60998;

    public ItemGuiElementRenderState(String string, Matrix3x2f matrix3x2f, ItemRenderState itemRenderState, int i, int j, @Nullable ScreenRect screenRect) {
        this.field_60991 = string;
        this.field_60992 = matrix3x2f;
        this.field_60993 = itemRenderState;
        this.field_60994 = i;
        this.field_60995 = j;
        this.field_60996 = screenRect;
        this.field_60997 = this.method_72121().isOversizedInGui() ? this.method_72126() : null;
        this.field_60998 = this.method_72119(this.field_60997 != null ? this.field_60997 : new ScreenRect(this.field_60994, this.field_60995, 16, 16));
    }

    @Nullable
    private ScreenRect method_72126() {
        Box box = this.field_60993.getModelBoundingBox();
        int i = MathHelper.ceil(box.getLengthX() * 16.0);
        int j = MathHelper.ceil(box.getLengthY() * 16.0);
        if (i <= 16 && j <= 16) {
            return null;
        }

        float f = (float)(box.minX * 16.0);
        float g = (float)(box.maxY * 16.0);
        int k = MathHelper.floor(f);
        int l = MathHelper.floor(g);
        int m = this.field_60994 + k + 8;
        int n = this.field_60995 - l + 8;
        return new ScreenRect(m, n, i, j);
    }

    @Nullable
    private ScreenRect method_72119(ScreenRect screenRect) {
        ScreenRect screenRect2 = screenRect.transformEachVertex(this.field_60992);
        return this.field_60996 != null ? this.field_60996.intersection(screenRect2) : screenRect2;
    }

    public String method_72118() {
        return this.field_60991;
    }

    public Matrix3x2f method_72120() {
        return this.field_60992;
    }

    public ItemRenderState method_72121() {
        return this.field_60993;
    }

    public int method_72122() {
        return this.field_60994;
    }

    public int method_72123() {
        return this.field_60995;
    }

    @Nullable
    public ScreenRect method_72124() {
        return this.field_60996;
    }

    @Nullable
    public ScreenRect method_72125() {
        return this.field_60997;
    }

    @Nullable
    @Override
    public ScreenRect bounds() {
        return this.field_60998;
    }
}

