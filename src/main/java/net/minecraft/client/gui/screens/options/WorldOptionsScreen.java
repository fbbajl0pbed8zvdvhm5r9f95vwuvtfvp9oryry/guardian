package net.minecraft.client.gui.screens.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.EqualSpacingLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.Difficulty;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class WorldOptionsScreen extends Screen {
    private static final Component TITLE = Component.translatable("options.worldOptions.title");
    private static final Component GAME_RULES = Component.translatable("editGamerule.inGame.button");
    private static final Tooltip GAMERULES_DISABLED_TOOLTIP = Tooltip.create(Component.translatable("editGamerule.inGame.disabled.tooltip"));
    private @Nullable CycleButton<Difficulty> difficultyButton;
    private @Nullable LockIconButton lockButton;
    private final Screen lastScreen;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

    public WorldOptionsScreen(final Screen lastScreen) {
        super(TITLE);
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        this.layout.addToHeader(new StringWidget(TITLE, this.font), LayoutSettings::alignHorizontallyCenter);
        LinearLayout content = this.layout.addToContents(LinearLayout.horizontal().spacing(8));
        content.addChild(this.createDifficultyButtons());
        content.addChild(this.createGameRulesButton());
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).width(200).build());
        WorldOptionsScreen var2 = this;
        this.layout.visitWidgets(x$0 -> var2.addRenderableWidget(x$0));
        this.repositionElements();
    }

    private Button createGameRulesButton() {
        Button gameRulesButton = Button.builder(GAME_RULES, button -> {
            if (this.minecraft.player != null) {
                this.minecraft.setScreen(new InWorldGameRulesScreen(this.minecraft.player.connection, result -> this.minecraft.setScreen(this)));
            }
        }).width(150).build();
        if (this.minecraft.player == null || !this.minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            gameRulesButton.active = false;
            gameRulesButton.setTooltip(GAMERULES_DISABLED_TOOLTIP);
        }

        return gameRulesButton;
    }

    private LayoutElement createDifficultyButtons() {
        this.difficultyButton = CycleButton.builder(Difficulty::getDisplayName, this.minecraft.level.getDifficulty())
            .withValues(Difficulty.values())
            .create(
                0,
                0,
                150,
                20,
                Component.translatable("options.difficulty"),
                (button, value) -> this.minecraft.getConnection().send(new ServerboundChangeDifficultyPacket(value))
            );
        if (!this.minecraft.level.getLevelData().isHardcore()) {
            this.lockButton = new LockIconButton(
                0,
                0,
                button -> this.minecraft
                    .setScreen(
                        new ConfirmScreen(
                            this::lockCallback,
                            Component.translatable("difficulty.lock.title"),
                            Component.translatable("difficulty.lock.question", this.minecraft.level.getLevelData().getDifficulty().getDisplayName())
                        )
                    )
            );
            this.difficultyButton.setWidth(this.difficultyButton.getWidth() - this.lockButton.getWidth());
            this.lockButton.setLocked(this.minecraft.level.getLevelData().isDifficultyLocked());
            this.lockButton.active = !this.lockButton.isLocked();
            this.difficultyButton.active = !this.lockButton.isLocked();
            EqualSpacingLayout linearLayout = new EqualSpacingLayout(150, 0, EqualSpacingLayout.Orientation.HORIZONTAL);
            linearLayout.addChild(this.difficultyButton);
            linearLayout.addChild(this.lockButton);
            return linearLayout;
        } else {
            this.difficultyButton.active = false;
            return this.difficultyButton;
        }
    }

    private void lockCallback(final boolean result) {
        this.minecraft.setScreen(this);
        if (result && this.minecraft.level != null && this.lockButton != null && this.difficultyButton != null) {
            this.minecraft.getConnection().send(new ServerboundLockDifficultyPacket(true));
            this.lockButton.setLocked(true);
            this.lockButton.active = false;
            this.difficultyButton.active = false;
        }
    }

    @Override
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.lastScreen);
    }
}

