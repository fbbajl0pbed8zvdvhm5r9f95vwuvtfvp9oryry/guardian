package net.minecraft.client;

import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

@Environment(EnvType.CLIENT)
public class FullscreenResolutionProgressOption extends ProgressOption {
    private static final double CURRENT_MODE = -1.0;

    public FullscreenResolutionProgressOption(Window window) {
        this(window, window.findBestMonitor());
    }

    private FullscreenResolutionProgressOption(Window window, @Nullable Monitor monitor) {
        super(
            "options.fullscreen.resolution",
            -1.0,
            monitor != null ? monitor.getModeCount() - 1 : -1.0,
            1.0F,
            options -> {
                if (monitor == null) {
                    return -1.0;
                }

                Optional<VideoMode> optional = window.getPreferredFullscreenVideoMode();
                return optional.<Double>map(videoMode -> (double)monitor.getVideoModeIndex(videoMode)).orElse(-1.0);
            },
            (options, progress) -> {
                if (monitor != null) {
                    if (progress == -1.0) {
                        window.setPreferredFullscreenVideoMode(Optional.empty());
                    } else {
                        window.setPreferredFullscreenVideoMode(Optional.of(monitor.getMode(progress.intValue())));
                    }
                }
            },
            (options, progress) -> {
                if (monitor == null) {
                    return new TranslatableComponent("options.fullscreen.unavailable");
                }

                double d = progress.get(options);
                return d == -1.0
                    ? progress.genericValueLabel(new TranslatableComponent("options.fullscreen.current"))
                    : progress.genericValueLabel(new TextComponent(monitor.getMode((int)d).toString()));
            }
        );
    }
}

