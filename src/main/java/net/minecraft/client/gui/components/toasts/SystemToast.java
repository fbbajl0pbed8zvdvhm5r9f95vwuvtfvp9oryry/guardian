package net.minecraft.client.gui.components.toasts;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public class SystemToast implements Toast {
    private static final ResourceLocation BACKGROUND_SPRITE = new ResourceLocation("toast/system");
    private static final int MAX_LINE_SIZE = 200;
    private static final int LINE_SPACING = 12;
    private static final int MARGIN = 10;
    private final SystemToastIds id;
    private Component title;
    private List<FormattedCharSequence> messageLines;
    private long lastChanged;
    private boolean changed;
    private final int width;

    public SystemToast(SystemToastIds systemToastIds, Component component, @Nullable Component component2) {
        this(systemToastIds, component, nullToEmpty(component2), Math.max(160, 30 + Math.max(Minecraft.getInstance().font.width((FormattedText)component), component2 == null ? 0 : Minecraft.getInstance().font.width((FormattedText)component2))));
    }

    public static SystemToast multiline(Minecraft minecraft, SystemToastIds systemToastIds, Component component, Component component2) {
        Font font = minecraft.font;
        List<FormattedCharSequence> list = font.split(component2, 200);
        Stream var10001 = list.stream();
        Objects.requireNonNull(font);
        int i = Math.max(200, var10001.mapToInt(font::width).max().orElse(200));
        return new SystemToast(systemToastIds, component, list, i + 30);
    }

    private SystemToast(SystemToastIds systemToastIds, Component component, List<FormattedCharSequence> list, int i) {
        this.id = systemToastIds;
        this.title = component;
        this.messageLines = list;
        this.width = i;
    }

    private static ImmutableList<FormattedCharSequence> nullToEmpty(@Nullable Component component) {
        return component == null ? ImmutableList.of() : ImmutableList.of(component.getVisualOrderText());
    }

    public int width() {
        return this.width;
    }

    public int height() {
        return 20 + Math.max(this.messageLines.size(), 1) * 12;
    }

    public Toast.Visibility render(GuiGraphics guiGraphics, ToastComponent toastComponent, long l) {
        if (this.changed) {
            this.lastChanged = l;
            this.changed = false;
        }

        int i = this.width();
        int o;
        if (i == 160 && this.messageLines.size() <= 1) {
            guiGraphics.blitSprite(BACKGROUND_SPRITE, 0, 0, i, this.height());
        } else {
            o = this.height();
            int k = true;
            int m = Math.min(4, o - 28);
            this.renderBackgroundRow(guiGraphics, i, 0, 0, 28);

            for(int n = 28; n < o - m; n += 10) {
                this.renderBackgroundRow(guiGraphics, i, 16, n, Math.min(16, o - n - m));
            }

            this.renderBackgroundRow(guiGraphics, i, 32 - m, o - m, m);
        }

        if (this.messageLines == null) {
            guiGraphics.drawString(toastComponent.getMinecraft().font, (Component)this.title, 18, 12, -256, false);
        } else {
            guiGraphics.drawString(toastComponent.getMinecraft().font, (Component)this.title, 18, 7, -256, false);

            for(o = 0; o < this.messageLines.size(); ++o) {
                guiGraphics.drawString(toastComponent.getMinecraft().font, (FormattedCharSequence)((FormattedCharSequence)this.messageLines.get(o)), 18, 18 + o * 12, -1, false);
            }
        }

        return (double)(l - this.lastChanged) < (double)this.id.displayTime * toastComponent.getNotificationDisplayTimeMultiplier() ? Toast.Visibility.SHOW : Toast.Visibility.HIDE;
    }

    private void renderBackgroundRow(GuiGraphics guiGraphics, int i, int j, int k, int l) {
        int m = j == 0 ? 20 : 5;
        int n = Math.min(60, i - m);
        ResourceLocation resourceLocation = BACKGROUND_SPRITE;
        guiGraphics.blitSprite(resourceLocation, 160, 32, 0, j, 0, k, m, l);

        for(int o = m; o < i - n; o += 64) {
            guiGraphics.blitSprite(resourceLocation, 160, 32, 32, j, o, k, Math.min(64, i - o - n), l);
        }

        guiGraphics.blitSprite(resourceLocation, 160, 32, 160 - n, j, i - n, k, n, l);
    }

    public void reset(Component component, @Nullable Component component2) {
        this.title = component;
        this.messageLines = nullToEmpty(component2);
        this.changed = true;
    }

    public SystemToastIds getToken() {
        return this.id;
    }

    public static void add(ToastComponent toastComponent, SystemToastIds systemToastIds, Component component, @Nullable Component component2) {
        toastComponent.addToast(new SystemToast(systemToastIds, component, component2));
    }

    public static void addOrUpdate(ToastComponent toastComponent, SystemToastIds systemToastIds, Component component, @Nullable Component component2) {
        SystemToast systemToast = (SystemToast)toastComponent.getToast(SystemToast.class, systemToastIds);
        if (systemToast == null) {
            add(toastComponent, systemToastIds, component, component2);
        } else {
            systemToast.reset(component, component2);
        }

    }

    public static void onWorldAccessFailure(Minecraft minecraft, String string) {
        add(minecraft.getToasts(), SystemToast.SystemToastIds.WORLD_ACCESS_FAILURE, Component.translatable("selectWorld.access_failure"), Component.literal(string));
    }

    public static void onWorldDeleteFailure(Minecraft minecraft, String string) {
        add(minecraft.getToasts(), SystemToast.SystemToastIds.WORLD_ACCESS_FAILURE, Component.translatable("selectWorld.delete_failure"), Component.literal(string));
    }

    public static void onPackCopyFailure(Minecraft minecraft, String string) {
        add(minecraft.getToasts(), SystemToast.SystemToastIds.PACK_COPY_FAILURE, Component.translatable("pack.copyFailure"), Component.literal(string));
    }

    @Environment(EnvType.CLIENT)
    public static enum SystemToastIds {
        TUTORIAL_HINT,
        NARRATOR_TOGGLE,
        WORLD_BACKUP,
        PACK_LOAD_FAILURE,
        WORLD_ACCESS_FAILURE,
        PACK_COPY_FAILURE,
        PERIODIC_NOTIFICATION,
        UNSECURE_SERVER_WARNING(10000L);

        final long displayTime;

        private SystemToastIds(long l) {
            this.displayTime = l;
        }

        private SystemToastIds() {
            this(5000L);
        }
    }
}

