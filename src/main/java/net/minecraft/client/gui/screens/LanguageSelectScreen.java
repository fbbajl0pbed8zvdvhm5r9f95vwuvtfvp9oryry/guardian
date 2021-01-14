package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Option;
import net.minecraft.client.Options;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.OptionButton;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

@Environment(EnvType.CLIENT)
public class LanguageSelectScreen extends OptionsSubScreen {
    private static final Component WARNING_LABEL = new TextComponent("(")
        .append(new TranslatableComponent("options.languageWarning"))
        .append(")")
        .withStyle(ChatFormatting.GRAY);
    /**
     * The List GuiSlot object reference.
     */
    private LanguageSelectScreen.LanguageSelectionList packSelectionList;
    /**
     * Reference to the LanguageManager object.
     */
    private final LanguageManager languageManager;
    private OptionButton forceUnicodeButton;
    private Button doneButton;

    public LanguageSelectScreen(Screen screen, Options options, LanguageManager languageManager) {
        super(screen, options, new TranslatableComponent("options.language"));
        this.languageManager = languageManager;
    }

    @Override
    protected void init() {
        this.packSelectionList = new LanguageSelectScreen.LanguageSelectionList(this.minecraft);
        this.children.add(this.packSelectionList);
        this.forceUnicodeButton = this.addButton(
            new OptionButton(
                this.width / 2 - 155, this.height - 38, 150, 20, Option.FORCE_UNICODE_FONT, Option.FORCE_UNICODE_FONT.getMessage(this.options), button -> {
                    Option.FORCE_UNICODE_FONT.toggle(this.options);
                    this.options.save();
                    button.setMessage(Option.FORCE_UNICODE_FONT.getMessage(this.options));
                    this.minecraft.resizeDisplay();
                }
            )
        );
        this.doneButton = this.addButton(new Button(this.width / 2 - 155 + 160, this.height - 38, 150, 20, CommonComponents.GUI_DONE, button -> {
            LanguageSelectScreen.LanguageSelectionList.Entry entry = this.packSelectionList.getSelected();
            if (entry != null && !entry.language.getCode().equals(this.languageManager.getSelected().getCode())) {
                this.languageManager.setSelected(entry.language);
                this.options.languageCode = entry.language.getCode();
                this.minecraft.reloadResourcePacks();
                this.doneButton.setMessage(CommonComponents.GUI_DONE);
                this.forceUnicodeButton.setMessage(Option.FORCE_UNICODE_FONT.getMessage(this.options));
                this.options.save();
            }

            this.minecraft.setScreen(this.lastScreen);
        }));
        super.init();
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.packSelectionList.render(matrixStack, mouseX, mouseY, partialTicks);
        drawCenteredString(matrixStack, this.font, this.title, this.width / 2, 16, 16777215);
        drawCenteredString(matrixStack, this.font, WARNING_LABEL, this.width / 2, this.height - 56, 8421504);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Environment(EnvType.CLIENT)
    class LanguageSelectionList extends ObjectSelectionList<LanguageSelectScreen.LanguageSelectionList.Entry> {
        public LanguageSelectionList(Minecraft minecraft) {
            super(minecraft, LanguageSelectScreen.this.width, LanguageSelectScreen.this.height, 32, LanguageSelectScreen.this.height - 65 + 4, 18);

            for (LanguageInfo languageInfo : LanguageSelectScreen.this.languageManager.getLanguages()) {
                LanguageSelectScreen.LanguageSelectionList.Entry entry = new LanguageSelectScreen.LanguageSelectionList.Entry(languageInfo);
                this.addEntry(entry);
                if (LanguageSelectScreen.this.languageManager.getSelected().getCode().equals(languageInfo.getCode())) {
                    this.setSelected(entry);
                }
            }

            if (this.getSelected() != null) {
                this.centerScrollOn(this.getSelected());
            }
        }

        @Override
        protected int getScrollbarPosition() {
            return super.getScrollbarPosition() + 20;
        }

        @Override
        public int getRowWidth() {
            return super.getRowWidth() + 50;
        }

        public void setSelected(@Nullable LanguageSelectScreen.LanguageSelectionList.Entry entry) {
            super.setSelected(entry);
            if (entry != null) {
                NarratorChatListener.INSTANCE.sayNow(new TranslatableComponent("narrator.select", entry.language).getString());
            }
        }

        @Override
        protected void renderBackground(PoseStack matrixStack) {
            LanguageSelectScreen.this.renderBackground(matrixStack);
        }

        @Override
        protected boolean isFocused() {
            return LanguageSelectScreen.this.getFocused() == this;
        }

        @Environment(EnvType.CLIENT)
        public class Entry extends ObjectSelectionList.Entry<LanguageSelectScreen.LanguageSelectionList.Entry> {
            private final LanguageInfo language;

            public Entry(LanguageInfo language) {
                this.language = language;
            }

            @Override
            public void render(
                PoseStack matrixStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTicks
            ) {
                String string = this.language.toString();
                LanguageSelectScreen.this.font
                    .drawShadow(
                        matrixStack, string, LanguageSelectionList.this.width / 2 - LanguageSelectScreen.this.font.width(string) / 2, top + 1, 16777215, true
                    );
            }

            @Override
            public boolean mouseClicked(double mouseX, double mouseY, int button) {
                if (button == 0) {
                    this.select();
                    return true;
                } else {
                    return false;
                }
            }

            private void select() {
                LanguageSelectionList.this.setSelected(this);
            }
        }
    }
}

