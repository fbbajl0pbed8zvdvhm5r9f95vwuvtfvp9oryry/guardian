package net.minecraft.client.gui.screens;

import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;

@Environment(EnvType.CLIENT)
public class OnlineOptionsScreen extends SimpleOptionsSubScreen {
    private static final Component TITLE = Component.translatable("options.online.title");
    @Nullable
    private final OptionInstance<Unit> difficultyDisplay;

    public static OnlineOptionsScreen createOnlineOptionsScreen(Minecraft minecraft, Screen lastScreen, Options smallOptions) {
        List<OptionInstance<?>> list = new ArrayList<>();
        list.add(smallOptions.realmsNotifications());
        list.add(smallOptions.allowServerListing());
        OptionInstance<Unit> optionInstance = Optionull.map(
            minecraft.level,
            clientLevel -> {
                Difficulty difficulty = clientLevel.getDifficulty();
                return new OptionInstance<>(
                    "options.difficulty.online",
                    OptionInstance.noTooltip(),
                    (component, unit) -> difficulty.getDisplayName(),
                    new OptionInstance.Enum<>(List.of(Unit.INSTANCE), Codec.EMPTY.codec()),
                    Unit.INSTANCE,
                    unit -> {}
                );
            }
        );
        if (optionInstance != null) {
            list.add(optionInstance);
        }

        return new OnlineOptionsScreen(lastScreen, smallOptions, list.toArray(new OptionInstance[0]), optionInstance);
    }

    private OnlineOptionsScreen(Screen lastScreen, Options options, OptionInstance<?>[] smallOptions, @Nullable OptionInstance<Unit> diffucultyDisplay) {
        super(lastScreen, options, TITLE, smallOptions);
        this.difficultyDisplay = diffucultyDisplay;
    }

    @Override
    protected void init() {
        super.init();
        if (this.difficultyDisplay != null) {
            AbstractWidget abstractWidget = this.list.findOption(this.difficultyDisplay);
            if (abstractWidget != null) {
                abstractWidget.active = false;
            }
        }

        AbstractWidget abstractWidget2 = this.list.findOption(this.options.telemetryOptInExtra());
        if (abstractWidget2 != null) {
            abstractWidget2.active = this.minecraft.extraTelemetryAvailable();
        }
    }
}

