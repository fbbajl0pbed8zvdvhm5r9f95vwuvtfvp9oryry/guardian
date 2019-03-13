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
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_06708326;
import net.minecraft.unmapped.C_33807222;
import net.minecraft.unmapped.C_42092314;
import net.minecraft.world.Difficulty;

@Environment(EnvType.CLIENT)
public class OptionsScreen extends Screen {
    private static final Option[] RENDER_OPTIONS = new Option[]{Option.FOV};
    private final Screen parent;
    private final GameOptions options;
    private C_01559903 difficultyButton;
    private LockButtonWidget lockButton;
    private Difficulty f_76357678;
    protected String title = "Options";

    public OptionsScreen(Screen screen, GameOptions gameOptions) {
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    protected void init() {
        this.title = I18n.translate("options.title");
        int i = 0;

        for (Option option : RENDER_OPTIONS) {
            int j = this.width / 2 - 155 + i % 2 * 160;
            int k = this.height / 6 - 12 + 24 * (i >> 1);
            this.addButton(option.createButton(this.minecraft.options, j, k, 150));
            i++;
        }

        if (this.minecraft.world != null) {
            this.f_76357678 = this.minecraft.world.getDifficulty();
            this.difficultyButton = new C_01559903(
                this.width / 2 - 155 + i % 2 * 160, this.height / 6 - 12 + 24 * (i >> 1), 150, 20, this.getButtonLabel(this.f_76357678)
            ) {
                @Override
                public void m_83430595() {
                    OptionsScreen.this.f_76357678 = Difficulty.byId(OptionsScreen.this.f_76357678.getId() + 1);
                    OptionsScreen.this.minecraft.getNetworkHandler().sendPacket(new C_42092314(OptionsScreen.this.f_76357678));
                    OptionsScreen.this.difficultyButton.setMessage(OptionsScreen.this.getButtonLabel(OptionsScreen.this.f_76357678));
                }
            };
            this.addButton(this.difficultyButton);
            if (this.minecraft.isSingleplayer() && !this.minecraft.world.getData().isHardcore()) {
                this.difficultyButton.setWidth(this.difficultyButton.getWidth() - 20);
                this.lockButton = new LockButtonWidget(this.difficultyButton.x + this.difficultyButton.getWidth(), this.difficultyButton.y) {
                    @Override
                    public void m_83430595() {
                        TranslatableText translatableText = new TranslatableText("difficulty.lock.title");
                        TranslatableText translatableText2 = new TranslatableText(
                            "options.difficulty." + OptionsScreen.this.minecraft.world.getData().getDifficulty().getKey()
                        );
                        TranslatableText translatableText3 = new TranslatableText("difficulty.lock.question", translatableText2);
                        ConfirmScreen confirmScreen = new ConfirmScreen(
                            OptionsScreen.this, translatableText.getFormattedString(), translatableText3.getFormattedString(), 109
                        );
                        OptionsScreen.this.minecraft.openScreen(confirmScreen);
                    }
                };
                this.addButton(this.lockButton);
                this.lockButton.setLocked(this.minecraft.world.getData().isDifficultyLocked());
                this.lockButton.active = !this.lockButton.isLocked();
                this.difficultyButton.active = !this.lockButton.isLocked();
            } else {
                this.difficultyButton.active = false;
            }
        } else {
            this.addButton(
                new OptionButtonWidget(
                    this.width / 2 - 155 + i % 2 * 160,
                    this.height / 6 - 12 + 24 * (i >> 1),
                    150,
                    20,
                    Option.REALMS_NOTIFICATIONS,
                    Option.REALMS_NOTIFICATIONS.m_71416015(this.options)
                ) {
                    @Override
                    public void m_83430595() {
                        Option.REALMS_NOTIFICATIONS.m_79837481(OptionsScreen.this.options);
                        OptionsScreen.this.options.save();
                        this.setMessage(Option.REALMS_NOTIFICATIONS.m_71416015(OptionsScreen.this.options));
                    }
                }
            );
        }

        this.addButton(new C_01559903(this.width / 2 - 155, this.height / 6 + 48 - 6, 150, 20, I18n.translate("options.skinCustomisation")) {
            @Override
            public void m_83430595() {
                OptionsScreen.this.minecraft.openScreen(new SkinCustomizationScreen(OptionsScreen.this));
            }
        });
        this.addButton(new C_01559903(this.width / 2 + 5, this.height / 6 + 48 - 6, 150, 20, I18n.translate("options.sounds")) {
            @Override
            public void m_83430595() {
                OptionsScreen.this.minecraft.openScreen(new SoundsScreen(OptionsScreen.this, OptionsScreen.this.options));
            }
        });
        this.addButton(new C_01559903(this.width / 2 - 155, this.height / 6 + 72 - 6, 150, 20, I18n.translate("options.video")) {
            @Override
            public void m_83430595() {
                OptionsScreen.this.minecraft.openScreen(new VideoOptionsScreen(OptionsScreen.this, OptionsScreen.this.options));
            }
        });
        this.addButton(new C_01559903(this.width / 2 + 5, this.height / 6 + 72 - 6, 150, 20, I18n.translate("options.controls")) {
            @Override
            public void m_83430595() {
                OptionsScreen.this.minecraft.openScreen(new ControlsOptionsScreen(OptionsScreen.this, OptionsScreen.this.options));
            }
        });
        this.addButton(
            new C_01559903(this.width / 2 - 155, this.height / 6 + 96 - 6, 150, 20, I18n.translate("options.language")) {
                @Override
                public void m_83430595() {
                    OptionsScreen.this.minecraft
                        .openScreen(
                            new LanguageOptionsScreen(OptionsScreen.this, OptionsScreen.this.options, OptionsScreen.this.minecraft.getLanguageManager())
                        );
                }
            }
        );
        this.addButton(new C_01559903(this.width / 2 + 5, this.height / 6 + 96 - 6, 150, 20, I18n.translate("options.chat.title")) {
            @Override
            public void m_83430595() {
                OptionsScreen.this.minecraft.openScreen(new ChatOptionsScreen(OptionsScreen.this, OptionsScreen.this.options));
            }
        });
        this.addButton(new C_01559903(this.width / 2 - 155, this.height / 6 + 120 - 6, 150, 20, I18n.translate("options.resourcepack")) {
            @Override
            public void m_83430595() {
                OptionsScreen.this.minecraft.openScreen(new ResourcePacksScreen(OptionsScreen.this));
            }
        });
        this.addButton(new C_01559903(this.width / 2 + 5, this.height / 6 + 120 - 6, 150, 20, I18n.translate("options.accessibility.title")) {
            @Override
            public void m_83430595() {
                OptionsScreen.this.minecraft.openScreen(new C_33807222(OptionsScreen.this, OptionsScreen.this.options));
            }
        });
        this.addButton(new C_01559903(this.width / 2 - 100, this.height / 6 + 168, I18n.translate("gui.done")) {
            @Override
            public void m_83430595() {
                OptionsScreen.this.minecraft.openScreen(OptionsScreen.this.parent);
            }
        });
    }

    public String getButtonLabel(Difficulty difficulty) {
        return new TranslatableText("options.difficulty").append(": ").append(difficulty.getDisplayName()).getFormattedString();
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        this.minecraft.openScreen(this);
        if (i == 109 && bl && this.minecraft.world != null) {
            this.minecraft.getNetworkHandler().sendPacket(new C_06708326(true));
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
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 15, 16777215);
        super.render(i, j, f);
    }
}

