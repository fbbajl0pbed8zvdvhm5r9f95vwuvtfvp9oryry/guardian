package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsTextureManager;
import com.mojang.realmsclient.util.TextRenderingUtils;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsSelectWorldTemplateScreen extends RealmsScreen {
    static final Logger LOGGER = LogUtils.getLogger();
    static final ResourceLocation LINK_ICON = new ResourceLocation("realms", "textures/gui/realms/link_icons.png");
    static final ResourceLocation TRAILER_ICON = new ResourceLocation("realms", "textures/gui/realms/trailer_icons.png");
    static final ResourceLocation SLOT_FRAME_LOCATION = new ResourceLocation("realms", "textures/gui/realms/slot_frame.png");
    static final Component PUBLISHER_LINK_TOOLTIP = Component.translatable("mco.template.info.tooltip");
    static final Component TRAILER_LINK_TOOLTIP = Component.translatable("mco.template.trailer.tooltip");
    private final Consumer<WorldTemplate> callback;
    RealmsSelectWorldTemplateScreen.WorldTemplateObjectSelectionList worldTemplateObjectSelectionList;
    int selectedTemplate = -1;
    private Button selectButton;
    private Button trailerButton;
    private Button publisherButton;
    @Nullable
    Component toolTip;
    @Nullable
    String currentLink;
    private final RealmsServer.WorldType worldType;
    int clicks;
    @Nullable
    private Component[] warning;
    private String warningURL;
    boolean displayWarning;
    private boolean hoverWarning;
    @Nullable
    List<TextRenderingUtils.Line> noTemplatesMessage;

    public RealmsSelectWorldTemplateScreen(Component title, Consumer<WorldTemplate> callback, RealmsServer.WorldType worldType) {
        this(title, callback, worldType, null);
    }

    public RealmsSelectWorldTemplateScreen(
        Component title, Consumer<WorldTemplate> callback, RealmsServer.WorldType worldType, @Nullable WorldTemplatePaginatedList worldTemplatePaginatedList
    ) {
        super(title);
        this.callback = callback;
        this.worldType = worldType;
        if (worldTemplatePaginatedList == null) {
            this.worldTemplateObjectSelectionList = new RealmsSelectWorldTemplateScreen.WorldTemplateObjectSelectionList();
            this.fetchTemplatesAsync(new WorldTemplatePaginatedList(10));
        } else {
            this.worldTemplateObjectSelectionList = new RealmsSelectWorldTemplateScreen.WorldTemplateObjectSelectionList(
                Lists.newArrayList(worldTemplatePaginatedList.templates)
            );
            this.fetchTemplatesAsync(worldTemplatePaginatedList);
        }
    }

    public void setWarning(Component... warning) {
        this.warning = warning;
        this.displayWarning = true;
    }

    /**
     * Called when a mouse button is clicked within the GUI element.
     * <p>
     * @return {@code true} if the event is consumed, {@code false} otherwise.
     * 
     * @param mouseX the X coordinate of the mouse.
     * @param mouseY the Y coordinate of the mouse.
     * @param button the button that was clicked.
     */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.hoverWarning && this.warningURL != null) {
            Util.getPlatform().openUri("https://www.minecraft.net/realms/adventure-maps-in-1-9");
            return true;
        } else {
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void init() {
        this.worldTemplateObjectSelectionList = new RealmsSelectWorldTemplateScreen.WorldTemplateObjectSelectionList(
            this.worldTemplateObjectSelectionList.getTemplates()
        );
        this.trailerButton = this.addRenderableWidget(
            Button.builder(Component.translatable("mco.template.button.trailer"), buttonx -> this.onTrailer())
                .bounds(this.width / 2 - 206, this.height - 32, 100, 20)
                .build()
        );
        this.selectButton = this.addRenderableWidget(
            Button.builder(Component.translatable("mco.template.button.select"), buttonx -> this.selectTemplate())
                .bounds(this.width / 2 - 100, this.height - 32, 100, 20)
                .build()
        );
        Component component = this.worldType == RealmsServer.WorldType.MINIGAME ? CommonComponents.GUI_CANCEL : CommonComponents.GUI_BACK;
        Button button = Button.builder(component, buttonx -> this.onClose()).bounds(this.width / 2 + 6, this.height - 32, 100, 20).build();
        this.addRenderableWidget(button);
        this.publisherButton = this.addRenderableWidget(
            Button.builder(Component.translatable("mco.template.button.publisher"), buttonx -> this.onPublish())
                .bounds(this.width / 2 + 112, this.height - 32, 100, 20)
                .build()
        );
        this.selectButton.active = false;
        this.trailerButton.visible = false;
        this.publisherButton.visible = false;
        this.addWidget(this.worldTemplateObjectSelectionList);
        this.magicalSpecialHackyFocus(this.worldTemplateObjectSelectionList);
    }

    @Override
    public Component getNarrationMessage() {
        List<Component> list = Lists.newArrayListWithCapacity(2);
        if (this.title != null) {
            list.add(this.title);
        }

        if (this.warning != null) {
            list.addAll(Arrays.asList(this.warning));
        }

        return CommonComponents.joinLines(list);
    }

    void updateButtonStates() {
        this.publisherButton.visible = this.shouldPublisherBeVisible();
        this.trailerButton.visible = this.shouldTrailerBeVisible();
        this.selectButton.active = this.shouldSelectButtonBeActive();
    }

    private boolean shouldSelectButtonBeActive() {
        return this.selectedTemplate != -1;
    }

    private boolean shouldPublisherBeVisible() {
        return this.selectedTemplate != -1 && !this.getSelectedTemplate().link.isEmpty();
    }

    private WorldTemplate getSelectedTemplate() {
        return this.worldTemplateObjectSelectionList.get(this.selectedTemplate);
    }

    private boolean shouldTrailerBeVisible() {
        return this.selectedTemplate != -1 && !this.getSelectedTemplate().trailer.isEmpty();
    }

    @Override
    public void tick() {
        super.tick();
        this.clicks--;
        if (this.clicks < 0) {
            this.clicks = 0;
        }
    }

    @Override
    public void onClose() {
        this.callback.accept(null);
    }

    void selectTemplate() {
        if (this.hasValidTemplate()) {
            this.callback.accept(this.getSelectedTemplate());
        }
    }

    private boolean hasValidTemplate() {
        return this.selectedTemplate >= 0 && this.selectedTemplate < this.worldTemplateObjectSelectionList.getItemCount();
    }

    private void onTrailer() {
        if (this.hasValidTemplate()) {
            WorldTemplate worldTemplate = this.getSelectedTemplate();
            if (!"".equals(worldTemplate.trailer)) {
                Util.getPlatform().openUri(worldTemplate.trailer);
            }
        }
    }

    private void onPublish() {
        if (this.hasValidTemplate()) {
            WorldTemplate worldTemplate = this.getSelectedTemplate();
            if (!"".equals(worldTemplate.link)) {
                Util.getPlatform().openUri(worldTemplate.link);
            }
        }
    }

    private void fetchTemplatesAsync(final WorldTemplatePaginatedList output) {
        (new Thread("realms-template-fetcher") {
                @Override
                public void run() {
                    WorldTemplatePaginatedList worldTemplatePaginatedList = output;
                    RealmsClient realmsClient = RealmsClient.create();

                    while (worldTemplatePaginatedList != null) {
                        Either<WorldTemplatePaginatedList, String> either = RealmsSelectWorldTemplateScreen.this.fetchTemplates(
                            worldTemplatePaginatedList, realmsClient
                        );
                        worldTemplatePaginatedList = RealmsSelectWorldTemplateScreen.this.minecraft
                            .submit(
                                () -> {
                                    if (either.right().isPresent()) {
                                        RealmsSelectWorldTemplateScreen.LOGGER.error("Couldn't fetch templates: {}", either.right().get());
                                        if (RealmsSelectWorldTemplateScreen.this.worldTemplateObjectSelectionList.isEmpty()) {
                                            RealmsSelectWorldTemplateScreen.this.noTemplatesMessage = TextRenderingUtils.decompose(
                                                I18n.get("mco.template.select.failure")
                                            );
                                        }

                                        return null;
                                    } else {
                                        WorldTemplatePaginatedList worldTemplatePaginatedListx = either.left().get();

                                        for (WorldTemplate worldTemplate : worldTemplatePaginatedListx.templates) {
                                            RealmsSelectWorldTemplateScreen.this.worldTemplateObjectSelectionList.addEntry(worldTemplate);
                                        }

                                        if (worldTemplatePaginatedListx.templates.isEmpty()) {
                                            if (RealmsSelectWorldTemplateScreen.this.worldTemplateObjectSelectionList.isEmpty()) {
                                                String string = I18n.get("mco.template.select.none", "%link");
                                                TextRenderingUtils.LineSegment lineSegment = TextRenderingUtils.LineSegment.link(
                                                    I18n.get("mco.template.select.none.linkTitle"), "https://aka.ms/MinecraftRealmsContentCreator"
                                                );
                                                RealmsSelectWorldTemplateScreen.this.noTemplatesMessage = TextRenderingUtils.decompose(string, lineSegment);
                                            }

                                            return null;
                                        } else {
                                            return worldTemplatePaginatedListx;
                                        }
                                    }
                                }
                            )
                            .join();
                    }
                }
            })
            .start();
    }

    Either<WorldTemplatePaginatedList, String> fetchTemplates(WorldTemplatePaginatedList worldTemplatePaginatedList, RealmsClient realmsClient) {
        try {
            return Either.left(realmsClient.fetchWorldTemplates(worldTemplatePaginatedList.page + 1, worldTemplatePaginatedList.size, this.worldType));
        } catch (RealmsServiceException realmsServiceException) {
            return Either.right(realmsServiceException.getMessage());
        }
    }

    /**
     * Renders the graphical user interface (GUI) element.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param mouseX the x-coordinate of the mouse cursor.
     * @param mouseY the y-coordinate of the mouse cursor.
     * @param partialTick the partial tick time.
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.toolTip = null;
        this.currentLink = null;
        this.hoverWarning = false;
        this.renderBackground(guiGraphics);
        this.worldTemplateObjectSelectionList.render(guiGraphics, mouseX, mouseY, partialTick);
        if (this.noTemplatesMessage != null) {
            this.renderMultilineMessage(guiGraphics, mouseX, mouseY, this.noTemplatesMessage);
        }

        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 13, 16777215);
        if (this.displayWarning) {
            Component[] components = this.warning;

            for (int i = 0; i < components.length; i++) {
                int j = this.font.width(components[i]);
                int k = this.width / 2 - j / 2;
                int l = row(-1 + i);
                if (mouseX >= k && mouseX <= k + j && mouseY >= l && mouseY <= l + 9) {
                    this.hoverWarning = true;
                }
            }

            for (int m = 0; m < components.length; m++) {
                Component component = components[m];
                int n = 10526880;
                if (this.warningURL != null) {
                    if (this.hoverWarning) {
                        n = 7107012;
                        component = component.copy().withStyle(ChatFormatting.STRIKETHROUGH);
                    } else {
                        n = 3368635;
                    }
                }

                guiGraphics.drawCenteredString(this.font, component, this.width / 2, row(-1 + m), n);
            }
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderMousehoverTooltip(guiGraphics, this.toolTip, mouseX, mouseY);
    }

    private void renderMultilineMessage(GuiGraphics guiGraphics, int x, int y, List<TextRenderingUtils.Line> lines) {
        for (int i = 0; i < lines.size(); i++) {
            TextRenderingUtils.Line line = lines.get(i);
            int j = row(4 + i);
            int k = line.segments.stream().mapToInt(lineSegmentx -> this.font.width(lineSegmentx.renderedText())).sum();
            int l = this.width / 2 - k / 2;

            for (TextRenderingUtils.LineSegment lineSegment : line.segments) {
                int m = lineSegment.isLink() ? 3368635 : 16777215;
                int n = guiGraphics.drawString(this.font, lineSegment.renderedText(), l, j, m);
                if (lineSegment.isLink() && x > l && x < n && y > j - 3 && y < j + 8) {
                    this.toolTip = Component.literal(lineSegment.getLinkUrl());
                    this.currentLink = lineSegment.getLinkUrl();
                }

                l = n;
            }
        }
    }

    protected void renderMousehoverTooltip(GuiGraphics guiGraphics, @Nullable Component tooltip, int mouseX, int mouseY) {
        if (tooltip != null) {
            int i = mouseX + 12;
            int j = mouseY - 12;
            int k = this.font.width(tooltip);
            guiGraphics.fillGradient(i - 3, j - 3, i + k + 3, j + 8 + 3, -1073741824, -1073741824);
            guiGraphics.drawString(this.font, tooltip, i, j, 16777215);
        }
    }

    @Environment(EnvType.CLIENT)
    class Entry extends ObjectSelectionList.Entry<RealmsSelectWorldTemplateScreen.Entry> {
        final WorldTemplate template;

        public Entry(WorldTemplate template) {
            this.template = template;
        }

        @Override
        public void render(
            GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick
        ) {
            this.renderWorldTemplateItem(guiGraphics, this.template, left, top, mouseX, mouseY);
        }

        private void renderWorldTemplateItem(GuiGraphics guiGraphics, WorldTemplate template, int x, int y, int mouseX, int mouseY) {
            int i = x + 45 + 20;
            guiGraphics.drawString(RealmsSelectWorldTemplateScreen.this.font, template.name, i, y + 2, 16777215, false);
            guiGraphics.drawString(RealmsSelectWorldTemplateScreen.this.font, template.author, i, y + 15, 7105644, false);
            guiGraphics.drawString(
                RealmsSelectWorldTemplateScreen.this.font,
                template.version,
                i + 227 - RealmsSelectWorldTemplateScreen.this.font.width(template.version),
                y + 1,
                7105644,
                false
            );
            if (!"".equals(template.link) || !"".equals(template.trailer) || !"".equals(template.recommendedPlayers)) {
                this.drawIcons(guiGraphics, i - 1, y + 25, mouseX, mouseY, template.link, template.trailer, template.recommendedPlayers);
            }

            this.drawImage(guiGraphics, x, y + 1, mouseX, mouseY, template);
        }

        private void drawImage(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY, WorldTemplate template) {
            guiGraphics.blit(RealmsTextureManager.worldTemplate(template.id, template.image), x + 1, y + 1, 0.0F, 0.0F, 38, 38, 38, 38);
            guiGraphics.blit(RealmsSelectWorldTemplateScreen.SLOT_FRAME_LOCATION, x, y, 0.0F, 0.0F, 40, 40, 40, 40);
        }

        private void drawIcons(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY, String link, String trailer, String recommendedPlayers) {
            if (!"".equals(recommendedPlayers)) {
                guiGraphics.drawString(RealmsSelectWorldTemplateScreen.this.font, recommendedPlayers, x, y + 4, 5000268, false);
            }

            int i = "".equals(recommendedPlayers) ? 0 : RealmsSelectWorldTemplateScreen.this.font.width(recommendedPlayers) + 2;
            boolean bl = false;
            boolean bl2 = false;
            boolean bl3 = "".equals(link);
            if (mouseX >= x + i
                && mouseX <= x + i + 32
                && mouseY >= y
                && mouseY <= y + 15
                && mouseY < RealmsSelectWorldTemplateScreen.this.height - 15
                && mouseY > 32) {
                if (mouseX <= x + 15 + i && mouseX > i) {
                    if (bl3) {
                        bl2 = true;
                    } else {
                        bl = true;
                    }
                } else if (!bl3) {
                    bl2 = true;
                }
            }

            if (!bl3) {
                float f = bl ? 15.0F : 0.0F;
                guiGraphics.blit(RealmsSelectWorldTemplateScreen.LINK_ICON, x + i, y, f, 0.0F, 15, 15, 30, 15);
            }

            if (!"".equals(trailer)) {
                int j = x + i + (bl3 ? 0 : 17);
                float g = bl2 ? 15.0F : 0.0F;
                guiGraphics.blit(RealmsSelectWorldTemplateScreen.TRAILER_ICON, j, y, g, 0.0F, 15, 15, 30, 15);
            }

            if (bl) {
                RealmsSelectWorldTemplateScreen.this.toolTip = RealmsSelectWorldTemplateScreen.PUBLISHER_LINK_TOOLTIP;
                RealmsSelectWorldTemplateScreen.this.currentLink = link;
            } else if (bl2 && !"".equals(trailer)) {
                RealmsSelectWorldTemplateScreen.this.toolTip = RealmsSelectWorldTemplateScreen.TRAILER_LINK_TOOLTIP;
                RealmsSelectWorldTemplateScreen.this.currentLink = trailer;
            }
        }

        @Override
        public Component getNarration() {
            Component component = CommonComponents.joinLines(
                Component.literal(this.template.name),
                Component.translatable("mco.template.select.narrate.authors", this.template.author),
                Component.literal(this.template.recommendedPlayers),
                Component.translatable("mco.template.select.narrate.version", this.template.version)
            );
            return Component.translatable("narrator.select", component);
        }
    }

    @Environment(EnvType.CLIENT)
    class WorldTemplateObjectSelectionList extends RealmsObjectSelectionList<RealmsSelectWorldTemplateScreen.Entry> {
        public WorldTemplateObjectSelectionList() {
            this(Collections.emptyList());
        }

        public WorldTemplateObjectSelectionList(Iterable<WorldTemplate> templates) {
            super(
                RealmsSelectWorldTemplateScreen.this.width,
                RealmsSelectWorldTemplateScreen.this.height,
                RealmsSelectWorldTemplateScreen.this.displayWarning ? RealmsSelectWorldTemplateScreen.row(1) : 32,
                RealmsSelectWorldTemplateScreen.this.height - 40,
                46
            );
            templates.forEach(this::addEntry);
        }

        public void addEntry(WorldTemplate template) {
            this.addEntry(RealmsSelectWorldTemplateScreen.this.new Entry(template));
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0 && mouseY >= this.y0 && mouseY <= this.y1) {
                int i = this.width / 2 - 150;
                if (RealmsSelectWorldTemplateScreen.this.currentLink != null) {
                    Util.getPlatform().openUri(RealmsSelectWorldTemplateScreen.this.currentLink);
                }

                int j = (int)Math.floor(mouseY - this.y0) - this.headerHeight + (int)this.getScrollAmount() - 4;
                int k = j / this.itemHeight;
                if (mouseX >= i && mouseX < this.getScrollbarPosition() && k >= 0 && j >= 0 && k < this.getItemCount()) {
                    this.selectItem(k);
                    this.itemClicked(j, k, mouseX, mouseY, this.width, button);
                    if (k >= RealmsSelectWorldTemplateScreen.this.worldTemplateObjectSelectionList.getItemCount()) {
                        return super.mouseClicked(mouseX, mouseY, button);
                    }

                    RealmsSelectWorldTemplateScreen.this.clicks += 7;
                    if (RealmsSelectWorldTemplateScreen.this.clicks >= 10) {
                        RealmsSelectWorldTemplateScreen.this.selectTemplate();
                    }

                    return true;
                }
            }

            return super.mouseClicked(mouseX, mouseY, button);
        }

        public void setSelected(@Nullable RealmsSelectWorldTemplateScreen.Entry selected) {
            super.setSelected(selected);
            RealmsSelectWorldTemplateScreen.this.selectedTemplate = this.children().indexOf(selected);
            RealmsSelectWorldTemplateScreen.this.updateButtonStates();
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 46;
        }

        @Override
        public int getRowWidth() {
            return 300;
        }

        @Override
        public void renderBackground(GuiGraphics guiGraphics) {
            RealmsSelectWorldTemplateScreen.this.renderBackground(guiGraphics);
        }

        public boolean isEmpty() {
            return this.getItemCount() == 0;
        }

        public WorldTemplate get(int index) {
            return this.children().get(index).template;
        }

        public List<WorldTemplate> getTemplates() {
            return this.children().stream().map(entry -> entry.template).collect(Collectors.toList());
        }
    }
}

