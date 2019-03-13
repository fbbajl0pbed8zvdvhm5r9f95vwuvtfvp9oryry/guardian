package net.minecraft.unmapped;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ContainerEventHandler;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public interface C_5751893 extends ContainerEventHandler {
    List<? extends GuiEventListener> getChildren();

    boolean isDragging();

    void setDragging(boolean bl);

    void setFocused(@Nullable GuiEventListener guiEventListener);

    @Nullable
    @Override
    default GuiEventListener m_8598532(double d, double e) {
        for (GuiEventListener guiEventListener : this.getChildren()) {
            if (guiEventListener.m_7947581(d, e)) {
                return guiEventListener;
            }
        }

        return null;
    }

    @Override
    default boolean mouseClicked(double d, double e, int i) {
        for (GuiEventListener guiEventListener : this.getChildren()) {
            boolean bl = guiEventListener.mouseClicked(d, e, i);
            if (bl) {
                this.m_2748959(guiEventListener);
                if (i == 0) {
                    this.setDragging(true);
                }

                return true;
            }
        }

        return false;
    }

    @Override
    default boolean keyPressed(int i, int j, int k) {
        return ContainerEventHandler.super.keyPressed(i, j, k);
    }

    @Override
    default boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.getFocused() != null && this.isDragging() && i == 0 ? this.getFocused().mouseDragged(d, e, i, f, g) : false;
    }

    @Override
    default boolean mouseReleased(double d, double e, int i) {
        this.setDragging(false);
        return ContainerEventHandler.super.mouseReleased(d, e, i);
    }

    default void m_2748959(@Nullable GuiEventListener guiEventListener) {
        this.m_2200208(guiEventListener, this.getChildren().indexOf(this.getFocused()));
    }

    default void m_6816632() {
        int i = this.getChildren().indexOf(this.getFocused());
        int j = i == -1 ? 0 : (i + 1) % this.getChildren().size();
        this.m_2200208(this.m_7361427(j), i);
    }

    default void m_2101779() {
        int i = this.getChildren().indexOf(this.getFocused());
        int j = i == -1 ? this.getChildren().size() - 1 : MathHelper.floorMod(i - 1, this.getChildren().size());
        this.m_2200208(this.m_5080476(j), i);
    }

    @Nullable
    default GuiEventListener m_7361427(int i) {
        List<? extends GuiEventListener> list = this.getChildren();
        int j = list.size();

        for (int k = 0; k < j; k++) {
            GuiEventListener guiEventListener = list.get((i + k) % j);
            if (guiEventListener.m_9957849()) {
                return guiEventListener;
            }
        }

        return null;
    }

    @Nullable
    default GuiEventListener m_5080476(int i) {
        List<? extends GuiEventListener> list = this.getChildren();
        int j = list.size();

        for (int k = 0; k < j; k++) {
            GuiEventListener guiEventListener = list.get(MathHelper.floorMod(i - k, j));
            if (guiEventListener.m_9957849()) {
                return guiEventListener;
            }
        }

        return null;
    }

    default void m_2200208(@Nullable GuiEventListener guiEventListener, int i) {
        GuiEventListener guiEventListener2 = i == -1 ? null : this.getChildren().get(i);
        if (guiEventListener2 != guiEventListener) {
            if (guiEventListener2 != null) {
                guiEventListener2.changeFocus(false);
            }

            if (guiEventListener != null) {
                guiEventListener.changeFocus(true);
            }

            this.setFocused(guiEventListener);
        }
    }
}

