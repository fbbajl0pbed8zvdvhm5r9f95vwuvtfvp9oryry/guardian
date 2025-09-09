package net.minecraft.client.gui.screen.world;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.path.PathUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.storage.LevelSummary;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SelectWorldScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final GeneratorOptions DEBUG_GENERATOR_OPTIONS = new GeneratorOptions("test1".hashCode(), true, false);
    protected final Screen parent;
    private final ThreePartsLayoutWidget field_62187 = new ThreePartsLayoutWidget(this, 8 + 9 + 8 + 20 + 4, 60);
    @Nullable
    private ButtonWidget deleteButton;
    @Nullable
    private ButtonWidget selectButton;
    @Nullable
    private ButtonWidget editButton;
    @Nullable
    private ButtonWidget recreateButton;
    @Nullable
    protected TextFieldWidget searchBox;
    @Nullable
    private WorldListWidget levelList;

    public SelectWorldScreen(Screen screen) {
        super(Text.translatable("selectWorld.title"));
        this.parent = screen;
    }

    @Override
    protected void init() {
        DirectionalLayoutWidget directionalLayoutWidget = this.field_62187.addHeader(DirectionalLayoutWidget.vertical().spacing(4));
        directionalLayoutWidget.getMainPositioner().alignHorizontalCenter();
        directionalLayoutWidget.add(new TextWidget(this.title, this.textRenderer));
        DirectionalLayoutWidget directionalLayoutWidget2 = directionalLayoutWidget.add(DirectionalLayoutWidget.horizontal().spacing(4));
        if (SharedConstants.WORLD_RECREATE) {
            directionalLayoutWidget2.add(this.method_73450());
        }

        this.searchBox = directionalLayoutWidget2.add(
            new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 22, 200, 20, this.searchBox, Text.translatable("selectWorld.search"))
        );
        this.searchBox.setChangedListener(string -> {
            if (this.levelList != null) {
                this.levelList.setSearch(string);
            }
        });
        Consumer<WorldListWidget.WorldEntry> consumer = WorldListWidget.WorldEntry::play;
        this.levelList = this.field_62187
            .addBody(
                new WorldListWidget.Builder(this.client, this)
                    .width(this.width)
                    .height(this.field_62187.getContentHeight())
                    .search(this.searchBox.getText())
                    .predecessor(this.levelList)
                    .selectionCallback(this::worldSelected)
                    .confirmationCallback(consumer)
                    .toWidget()
            );
        this.method_74221(consumer, this.levelList);
        this.field_62187.forEachChild(element -> {
            ClickableWidget var10000 = this.addDrawableChild(element);
        });
        this.refreshWidgetPositions();
        this.worldSelected(null);
    }

    private void method_74221(Consumer<WorldListWidget.WorldEntry> consumer, WorldListWidget worldListWidget) {
        GridWidget gridWidget = this.field_62187.addFooter(new GridWidget().setColumnSpacing(8).setRowSpacing(4));
        gridWidget.getMainPositioner().alignHorizontalCenter();
        GridWidget.Adder adder = gridWidget.createAdder(4);
        this.selectButton = adder.add(
            ButtonWidget.builder(LevelSummary.SELECT_WORLD_TEXT, buttonWidget -> worldListWidget.getSelectedAsOptional().ifPresent(consumer)).build(), 2
        );
        adder.add(
            ButtonWidget.builder(Text.translatable("selectWorld.create"), buttonWidget -> CreateWorldScreen.show(this.client, worldListWidget::refresh))
                .build(),
            2
        );
        this.editButton = adder.add(
            ButtonWidget.builder(
                    Text.translatable("selectWorld.edit"), buttonWidget -> worldListWidget.getSelectedAsOptional().ifPresent(WorldListWidget.WorldEntry::edit)
                )
                .width(71)
                .build()
        );
        this.deleteButton = adder.add(
            ButtonWidget.builder(
                    Text.translatable("selectWorld.delete"),
                    buttonWidget -> worldListWidget.getSelectedAsOptional().ifPresent(WorldListWidget.WorldEntry::deleteIfConfirmed)
                )
                .width(71)
                .build()
        );
        this.recreateButton = adder.add(
            ButtonWidget.builder(
                    Text.translatable("selectWorld.recreate"),
                    buttonWidget -> worldListWidget.getSelectedAsOptional().ifPresent(WorldListWidget.WorldEntry::recreate)
                )
                .width(71)
                .build()
        );
        adder.add(ButtonWidget.builder(ScreenTexts.BACK, buttonWidget -> this.client.setScreen(this.parent)).width(71).build());
    }

    private ButtonWidget method_73450() {
        return ButtonWidget.builder(
                Text.literal("DEBUG recreate"),
                buttonWidget -> {
                    try {
                        String string = "DEBUG world";
                        if (this.levelList != null && !this.levelList.children().isEmpty()) {
                            WorldListWidget.Entry entry = this.levelList.children().getFirst();
                            if (entry instanceof WorldListWidget.WorldEntry worldEntry && worldEntry.getLevelDisplayName().equals("DEBUG world")) {
                                worldEntry.delete();
                            }
                        }

                        LevelInfo levelInfo = new LevelInfo(
                            "DEBUG world",
                            GameMode.SPECTATOR,
                            false,
                            Difficulty.NORMAL,
                            true,
                            new GameRules(DataConfiguration.SAFE_MODE.enabledFeatures()),
                            DataConfiguration.SAFE_MODE
                        );
                        String string2 = PathUtil.getNextUniqueName(this.client.getLevelStorage().getSavesDirectory(), "DEBUG world", "");
                        this.client
                            .createIntegratedServerLoader()
                            .createAndStart(string2, levelInfo, DEBUG_GENERATOR_OPTIONS, WorldPresets::createDemoOptions, this);
                    } catch (IOException iOException) {
                        LOGGER.error("Failed to recreate the debug world", iOException);
                    }
                }
            )
            .width(72)
            .build();
    }

    @Override
    protected void refreshWidgetPositions() {
        if (this.levelList != null) {
            this.levelList.position(this.width, this.field_62187);
        }

        this.field_62187.refreshPositions();
    }

    @Override
    protected void setInitialFocus() {
        if (this.searchBox != null) {
            this.setInitialFocus(this.searchBox);
        }
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }

    public void worldSelected(@Nullable LevelSummary levelSummary) {
        if (this.selectButton != null && this.editButton != null && this.recreateButton != null && this.deleteButton != null) {
            if (levelSummary == null) {
                this.selectButton.setMessage(LevelSummary.SELECT_WORLD_TEXT);
                this.selectButton.active = false;
                this.editButton.active = false;
                this.recreateButton.active = false;
                this.deleteButton.active = false;
            } else {
                this.selectButton.setMessage(levelSummary.getSelectWorldText());
                this.selectButton.active = levelSummary.isSelectable();
                this.editButton.active = levelSummary.isEditable();
                this.recreateButton.active = levelSummary.isRecreatable();
                this.deleteButton.active = levelSummary.isDeletable();
            }
        }
    }

    @Override
    public void removed() {
        if (this.levelList != null) {
            this.levelList.children().forEach(WorldListWidget.Entry::close);
        }
    }
}

