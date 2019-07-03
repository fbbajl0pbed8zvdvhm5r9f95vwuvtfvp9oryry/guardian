package net.minecraft.client.options;

import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class FullscreenOption extends DoubleOption {
    public FullscreenOption(Window window) {
        this(window, window.m_28139680());
    }

    private FullscreenOption(Window window, @Nullable Monitor monitor) {
        super("options.fullscreen.resolution", -1.0, monitor != null ? monitor.getModeCount() - 1 : -1.0, 1.0F, gameOptions -> {
            if (monitor == null) {
                return -1.0;
            }

            Optional<VideoMode> optional = window.getPreferredFullscreenVideoMode();
            return optional.<Double>map(videoMode -> (double)monitor.getPreferredVideoModeIndex(videoMode)).orElse(-1.0);
        }, (gameOptions, double_) -> {
            if (monitor != null) {
                if (double_ == -1.0) {
                    window.setPreferredFullscreenVideoMode(Optional.empty());
                } else {
                    window.setPreferredFullscreenVideoMode(Optional.of(monitor.getMode(double_.intValue())));
                }
            }
        }, (gameOptions, doubleOption) -> {
            if (monitor == null) {
                return I18n.translate("options.fullscreen.unavailable");
            }

            double d = doubleOption.m_45739383(gameOptions);
            String string = doubleOption.getDisplayPrefix();
            return d == -1.0 ? string + I18n.translate("options.fullscreen.current") : monitor.getMode((int)d).toString();
        });
    }
}

