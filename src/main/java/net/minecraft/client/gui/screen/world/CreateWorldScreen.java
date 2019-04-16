package net.minecraft.client.gui.screen.world;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.JsonOps;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.CustomizeFlatWorldScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_05162488;
import net.minecraft.unmapped.C_68193274;
import net.minecraft.world.GameMode;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.WorldGeneratorType;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class CreateWorldScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget displayNameField;
    private TextFieldWidget seedField;
    private String worldSaveName;
    private String gameModeName = "survival";
    private String savedGameModeName;
    private boolean structures = true;
    private boolean allowCommands;
    private boolean cheatsEnabled;
    private boolean bonusChest;
    private boolean hardcore;
    private boolean creatingLevel;
    private boolean moreOptionsOpen;
    private C_01559903 f_20344201;
    private C_01559903 gameMode;
    private C_01559903 moreWorldOptions;
    private C_01559903 generateStructures;
    private C_01559903 bonusChestButton;
    private C_01559903 mapTypeButton;
    private C_01559903 allowCommandsButton;
    private C_01559903 customizeButton;
    private String firstGameModeDescriptionLine;
    private String secondGameModeDescriptionLine;
    private String seed;
    private String worldName;
    private int generatorType;
    public NbtCompound f_71225390 = new NbtCompound();

    public CreateWorldScreen(Screen screen) {
        super(new TranslatableText("selectWorld.create"));
        this.parent = screen;
        this.seed = "";
        this.worldName = I18n.translate("selectWorld.newWorld");
    }

    @Override
    public void tick() {
        this.displayNameField.tick();
        this.seedField.tick();
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.displayNameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 60, 200, 20, I18n.translate("selectWorld.enterName"));
        this.displayNameField.setText(this.worldName);
        this.displayNameField.setResponder(string -> {
            this.worldName = string;
            this.f_20344201.active = !this.displayNameField.getText().isEmpty();
            this.getSaveDirectoryName();
        });
        this.children.add(this.displayNameField);
        this.gameMode = this.addButton(new C_01559903(this.width / 2 - 75, 115, 150, 20, I18n.translate("selectWorld.gameMode"), c_01559903 -> {
            if ("survival".equals(this.gameModeName)) {
                if (!this.cheatsEnabled) {
                    this.allowCommands = false;
                }

                this.hardcore = false;
                this.gameModeName = "hardcore";
                this.hardcore = true;
                this.allowCommandsButton.active = false;
                this.bonusChestButton.active = false;
                this.updateSettingsLabels();
            } else if ("hardcore".equals(this.gameModeName)) {
                if (!this.cheatsEnabled) {
                    this.allowCommands = true;
                }

                this.hardcore = false;
                this.gameModeName = "creative";
                this.updateSettingsLabels();
                this.hardcore = false;
                this.allowCommandsButton.active = true;
                this.bonusChestButton.active = true;
            } else {
                if (!this.cheatsEnabled) {
                    this.allowCommands = false;
                }

                this.gameModeName = "survival";
                this.updateSettingsLabels();
                this.allowCommandsButton.active = true;
                this.bonusChestButton.active = true;
                this.hardcore = false;
            }

            this.updateSettingsLabels();
        }));
        this.seedField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 60, 200, 20, I18n.translate("selectWorld.enterSeed"));
        this.seedField.setText(this.seed);
        this.seedField.setResponder(string -> this.seed = this.seedField.getText());
        this.children.add(this.seedField);
        this.generateStructures = this.addButton(new C_01559903(this.width / 2 - 155, 100, 150, 20, I18n.translate("selectWorld.mapFeatures"), c_01559903 -> {
            this.structures = !this.structures;
            this.updateSettingsLabels();
        }));
        this.generateStructures.visible = false;
        this.mapTypeButton = this.addButton(new C_01559903(this.width / 2 + 5, 100, 150, 20, I18n.translate("selectWorld.mapType"), c_01559903 -> {
            this.generatorType++;
            if (this.generatorType >= WorldGeneratorType.BY_ID.length) {
                this.generatorType = 0;
            }

            while (!this.canShowCurrentWorldGenerator()) {
                this.generatorType++;
                if (this.generatorType >= WorldGeneratorType.BY_ID.length) {
                    this.generatorType = 0;
                }
            }

            this.f_71225390 = new NbtCompound();
            this.updateSettingsLabels();
            this.setScreen(this.moreOptionsOpen);
        }));
        this.mapTypeButton.visible = false;
        this.customizeButton = this.addButton(new C_01559903(this.width / 2 + 5, 120, 150, 20, I18n.translate("selectWorld.customizeType"), c_01559903 -> {
            if (WorldGeneratorType.BY_ID[this.generatorType] == WorldGeneratorType.FLAT) {
                this.minecraft.openScreen(new CustomizeFlatWorldScreen(this, this.f_71225390));
            }

            if (WorldGeneratorType.BY_ID[this.generatorType] == WorldGeneratorType.BUFFET) {
                this.minecraft.openScreen(new C_68193274(this, this.f_71225390));
            }
        }));
        this.customizeButton.visible = false;
        this.allowCommandsButton = this.addButton(
            new C_01559903(this.width / 2 - 155, 151, 150, 20, I18n.translate("selectWorld.allowCommands"), c_01559903 -> {
                this.cheatsEnabled = true;
                this.allowCommands = !this.allowCommands;
                this.updateSettingsLabels();
            })
        );
        this.allowCommandsButton.visible = false;
        this.bonusChestButton = this.addButton(new C_01559903(this.width / 2 + 5, 151, 150, 20, I18n.translate("selectWorld.bonusItems"), c_01559903 -> {
            this.bonusChest = !this.bonusChest;
            this.updateSettingsLabels();
        }));
        this.bonusChestButton.visible = false;
        this.moreWorldOptions = this.addButton(
            new C_01559903(this.width / 2 - 75, 187, 150, 20, I18n.translate("selectWorld.moreWorldOptions"), c_01559903 -> this.toggleMoreOptions())
        );
        this.f_20344201 = this.addButton(
            new C_01559903(this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("selectWorld.create"), c_01559903 -> this.m_24676922())
        );
        this.addButton(
            new C_01559903(this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel"), c_01559903 -> this.minecraft.openScreen(this.parent))
        );
        this.setScreen(this.moreOptionsOpen);
        this.m_53778949(this.displayNameField);
        this.getSaveDirectoryName();
        this.updateSettingsLabels();
    }

    private void getSaveDirectoryName() {
        this.worldSaveName = this.displayNameField.getText().trim();
        if (this.worldSaveName.length() == 0) {
            this.worldSaveName = "World";
        }

        try {
            this.worldSaveName = C_05162488.m_67143748(this.minecraft.getWorldStorageSource().m_12179772(), this.worldSaveName, "");
        } catch (Exception exception) {
            this.worldSaveName = "World";

            try {
                this.worldSaveName = C_05162488.m_67143748(this.minecraft.getWorldStorageSource().m_12179772(), this.worldSaveName, "");
            } catch (Exception exception2) {
                throw new RuntimeException("Could not create save folder", exception2);
            }
        }
    }

    private void updateSettingsLabels() {
        this.gameMode.setMessage(I18n.translate("selectWorld.gameMode") + ": " + I18n.translate("selectWorld.gameMode." + this.gameModeName));
        this.firstGameModeDescriptionLine = I18n.translate("selectWorld.gameMode." + this.gameModeName + ".line1");
        this.secondGameModeDescriptionLine = I18n.translate("selectWorld.gameMode." + this.gameModeName + ".line2");
        this.generateStructures.setMessage(I18n.translate("selectWorld.mapFeatures") + ' ' + I18n.translate(this.structures ? "options.on" : "options.off"));
        this.bonusChestButton
            .setMessage(I18n.translate("selectWorld.bonusItems") + ' ' + I18n.translate(this.bonusChest && !this.hardcore ? "options.on" : "options.off"));
        this.mapTypeButton
            .setMessage(I18n.translate("selectWorld.mapType") + ' ' + I18n.translate(WorldGeneratorType.BY_ID[this.generatorType].getTranslationKey()));
        this.allowCommandsButton
            .setMessage(I18n.translate("selectWorld.allowCommands") + ' ' + I18n.translate(this.allowCommands && !this.hardcore ? "options.on" : "options.off"));
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    private void m_24676922() {
        this.minecraft.openScreen(null);
        if (!this.creatingLevel) {
            this.creatingLevel = true;
            long l = new Random().nextLong();
            String string = this.seedField.getText();
            if (!StringUtils.isEmpty(string)) {
                try {
                    long m = Long.parseLong(string);
                    if (m != 0L) {
                        l = m;
                    }
                } catch (NumberFormatException numberFormatException) {
                    l = string.hashCode();
                }
            }

            WorldSettings worldSettings = new WorldSettings(
                l, GameMode.byKey(this.gameModeName), this.structures, this.hardcore, WorldGeneratorType.BY_ID[this.generatorType]
            );
            worldSettings.setGeneratorOptions(Dynamic.convert(NbtOps.INSTANCE, JsonOps.INSTANCE, this.f_71225390));
            if (this.bonusChest && !this.hardcore) {
                worldSettings.enableBonusChest();
            }

            if (this.allowCommands && !this.hardcore) {
                worldSettings.enableCommands();
            }

            this.minecraft.startGame(this.worldSaveName, this.displayNameField.getText().trim(), worldSettings);
        }
    }

    private boolean canShowCurrentWorldGenerator() {
        WorldGeneratorType worldGeneratorType = WorldGeneratorType.BY_ID[this.generatorType];
        if (worldGeneratorType == null || !worldGeneratorType.isVisible()) {
            return false;
        } else {
            return worldGeneratorType == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES ? isShiftDown() : true;
        }
    }

    private void toggleMoreOptions() {
        this.setScreen(!this.moreOptionsOpen);
    }

    private void setScreen(boolean bl) {
        this.moreOptionsOpen = bl;
        if (WorldGeneratorType.BY_ID[this.generatorType] == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.gameMode.visible = !this.moreOptionsOpen;
            this.gameMode.active = false;
            if (this.savedGameModeName == null) {
                this.savedGameModeName = this.gameModeName;
            }

            this.gameModeName = "spectator";
            this.generateStructures.visible = false;
            this.bonusChestButton.visible = false;
            this.mapTypeButton.visible = this.moreOptionsOpen;
            this.allowCommandsButton.visible = false;
            this.customizeButton.visible = false;
        } else {
            this.gameMode.visible = !this.moreOptionsOpen;
            this.gameMode.active = true;
            if (this.savedGameModeName != null) {
                this.gameModeName = this.savedGameModeName;
                this.savedGameModeName = null;
            }

            this.generateStructures.visible = this.moreOptionsOpen && WorldGeneratorType.BY_ID[this.generatorType] != WorldGeneratorType.CUSTOMIZED;
            this.bonusChestButton.visible = this.moreOptionsOpen;
            this.mapTypeButton.visible = this.moreOptionsOpen;
            this.allowCommandsButton.visible = this.moreOptionsOpen;
            this.customizeButton.visible = this.moreOptionsOpen && WorldGeneratorType.BY_ID[this.generatorType].isCustomizable();
        }

        this.updateSettingsLabels();
        this.seedField.setVisible(this.moreOptionsOpen);
        this.displayNameField.setVisible(!this.moreOptionsOpen);
        if (this.moreOptionsOpen) {
            this.moreWorldOptions.setMessage(I18n.translate("gui.done"));
        } else {
            this.moreWorldOptions.setMessage(I18n.translate("selectWorld.moreWorldOptions"));
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        }

        if (i != 257 && i != 335) {
            return false;
        }

        this.m_24676922();
        return true;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 20, -1);
        if (this.moreOptionsOpen) {
            this.drawString(this.textRenderer, I18n.translate("selectWorld.enterSeed"), this.width / 2 - 100, 47, -6250336);
            this.drawString(this.textRenderer, I18n.translate("selectWorld.seedInfo"), this.width / 2 - 100, 85, -6250336);
            if (this.generateStructures.visible) {
                this.drawString(this.textRenderer, I18n.translate("selectWorld.mapFeatures.info"), this.width / 2 - 150, 122, -6250336);
            }

            if (this.allowCommandsButton.visible) {
                this.drawString(this.textRenderer, I18n.translate("selectWorld.allowCommands.info"), this.width / 2 - 150, 172, -6250336);
            }

            this.seedField.render(i, j, f);
            if (WorldGeneratorType.BY_ID[this.generatorType].hasInfo()) {
                this.textRenderer
                    .splitAndDraw(
                        I18n.translate(WorldGeneratorType.BY_ID[this.generatorType].getInfoTranslationKey()),
                        this.mapTypeButton.x + 2,
                        this.mapTypeButton.y + 22,
                        this.mapTypeButton.getWidth(),
                        10526880
                    );
            }
        } else {
            this.drawString(this.textRenderer, I18n.translate("selectWorld.enterName"), this.width / 2 - 100, 47, -6250336);
            this.drawString(this.textRenderer, I18n.translate("selectWorld.resultFolder") + " " + this.worldSaveName, this.width / 2 - 100, 85, -6250336);
            this.displayNameField.render(i, j, f);
            this.drawCenteredString(this.textRenderer, this.firstGameModeDescriptionLine, this.width / 2, 137, -6250336);
            this.drawCenteredString(this.textRenderer, this.secondGameModeDescriptionLine, this.width / 2, 149, -6250336);
        }

        super.render(i, j, f);
    }

    public void copyWorld(WorldData worldData) {
        this.worldName = worldData.getName();
        this.seed = worldData.getSeed() + "";
        WorldGeneratorType worldGeneratorType = worldData.getGeneratorType() == WorldGeneratorType.CUSTOMIZED
            ? WorldGeneratorType.DEFAULT
            : worldData.getGeneratorType();
        this.generatorType = worldGeneratorType.getId();
        this.f_71225390 = worldData.getGeneratorOptions();
        this.structures = worldData.allowStructures();
        this.allowCommands = worldData.allowCommands();
        if (worldData.isHardcore()) {
            this.gameModeName = "hardcore";
        } else if (worldData.getDefaultGameMode().isSurvival()) {
            this.gameModeName = "survival";
        } else if (worldData.getDefaultGameMode().isCreative()) {
            this.gameModeName = "creative";
        }
    }
}

