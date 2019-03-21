package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SkinCustomizationScreen;
import net.minecraft.client.gui.screen.SoundsScreen;
import net.minecraft.client.gui.screen.VideoOptionsScreen;
import net.minecraft.client.gui.widget.LockButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0040056;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.unmapped.C_7489071;
import net.minecraft.unmapped.C_8068111;
import net.minecraft.unmapped.C_9895931;
import net.minecraft.world.Difficulty;

@Environment(EnvType.CLIENT)
public class OptionsScreen extends Screen {
    private static final Option[] RENDER_OPTIONS = new Option[]{Option.FOV};
    private final Screen parent;
    private final GameOptions options;
    private C_0818095 difficultyButton;
    private LockButtonWidget lockButton;
    private Difficulty f_6911935;

    public OptionsScreen(Screen screen, GameOptions gameOptions) {
        super(new TranslatableText("options.title"));
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    protected void init() {
        int i = 0;

        for (Option option : RENDER_OPTIONS) {
            int j = this.width / 2 - 155 + i % 2 * 160;
            int k = this.height / 6 - 12 + 24 * (i >> 1);
            this.addButton(option.createButton(this.minecraft.options, j, k, 150));
            i++;
        }

        if (this.minecraft.world != null) {
            this.f_6911935 = this.minecraft.world.getDifficulty();
            this.difficultyButton = this.addButton(
                new C_0818095(
                    this.width / 2 - 155 + i % 2 * 160, this.height / 6 - 12 + 24 * (i >> 1), 150, 20, this.getButtonLabel(this.f_6911935), c_0818095 -> {
                        this.f_6911935 = Difficulty.byId(this.f_6911935.getId() + 1);
                        this.minecraft.getNetworkHandler().sendPacket(new C_7489071(this.f_6911935));
                        this.difficultyButton.setMessage(this.getButtonLabel(this.f_6911935));
                    }
                )
            );
            if (this.minecraft.isSingleplayer() && !this.minecraft.world.getData().isHardcore()) {
                this.difficultyButton.setWidth(this.difficultyButton.getWidth() - 20);
                this.lockButton = this.addButton(
                    new LockButtonWidget(
                        this.difficultyButton.x + this.difficultyButton.getWidth(),
                        this.difficultyButton.y,
                        c_0818095 -> this.minecraft
                            .openScreen(
                                new ConfirmScreen(
                                    this,
                                    new TranslatableText("difficulty.lock.title"),
                                    new TranslatableText(
                                        "difficulty.lock.question",
                                        new TranslatableText("options.difficulty." + this.minecraft.world.getData().getDifficulty().getKey())
                                    ),
                                    109
                                )
                            )
                    )
                );
                this.lockButton.setLocked(this.minecraft.world.getData().isDifficultyLocked());
                this.lockButton.active = !this.lockButton.isLocked();
                this.difficultyButton.active = !this.lockButton.isLocked();
            } else {
                this.difficultyButton.active = false;
            }
        } else {
            this.addButton(
                new C_0040056(
                    this.width / 2 - 155 + i % 2 * 160,
                    this.height / 6 - 12 + 24 * (i >> 1),
                    150,
                    20,
                    Option.REALMS_NOTIFICATIONS,
                    Option.REALMS_NOTIFICATIONS.m_1698520(this.options),
                    c_0818095 -> {
                        Option.REALMS_NOTIFICATIONS.m_4316885(this.options);
                        this.options.save();
                        c_0818095.setMessage(Option.REALMS_NOTIFICATIONS.m_1698520(this.options));
                    }
                )
            );
        }

        this.addButton(
            new C_0818095(
                this.width / 2 - 155,
                this.height / 6 + 48 - 6,
                150,
                20,
                I18n.translate("options.skinCustomisation"),
                c_0818095 -> this.minecraft.openScreen(new SkinCustomizationScreen(this))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 + 5,
                this.height / 6 + 48 - 6,
                150,
                20,
                I18n.translate("options.sounds"),
                c_0818095 -> this.minecraft.openScreen(new SoundsScreen(this, this.options))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 - 155,
                this.height / 6 + 72 - 6,
                150,
                20,
                I18n.translate("options.video"),
                c_0818095 -> this.minecraft.openScreen(new VideoOptionsScreen(this, this.options))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 + 5,
                this.height / 6 + 72 - 6,
                150,
                20,
                I18n.translate("options.controls"),
                c_0818095 -> this.minecraft.openScreen(new ControlsOptionsScreen(this, this.options))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 - 155,
                this.height / 6 + 96 - 6,
                150,
                20,
                I18n.translate("options.language"),
                c_0818095 -> this.minecraft.openScreen(new LanguageOptionsScreen(this, this.options, this.minecraft.getLanguageManager()))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 + 5,
                this.height / 6 + 96 - 6,
                150,
                20,
                I18n.translate("options.chat.title"),
                c_0818095 -> this.minecraft.openScreen(new ChatOptionsScreen(this, this.options))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 - 155,
                this.height / 6 + 120 - 6,
                150,
                20,
                I18n.translate("options.resourcepack"),
                c_0818095 -> this.minecraft.openScreen(new ResourcePacksScreen(this))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 + 5,
                this.height / 6 + 120 - 6,
                150,
                20,
                I18n.translate("options.accessibility.title"),
                c_0818095 -> this.minecraft.openScreen(new C_8068111(this, this.options))
            )
        );
        this.addButton(
            new C_0818095(this.width / 2 - 100, this.height / 6 + 168, 200, 20, I18n.translate("gui.done"), c_0818095 -> this.minecraft.openScreen(this.parent))
        );
    }

    public String getButtonLabel(Difficulty difficulty) {
        return new TranslatableText("options.difficulty").append(": ").append(difficulty.getDisplayName()).getFormattedString();
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        this.minecraft.openScreen(this);
        if (i == 109 && bl && this.minecraft.world != null) {
            this.minecraft.getNetworkHandler().sendPacket(new C_9895931(true));
            this.lockButton.setLocked(true);
            this.lockButton.active = false;
            this.difficultyButton.active = false;
        }
    }

    @Override
    public void removed() {
        this.options.save();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 15, 16777215);
        super.render(i, j, f);
    }
}

