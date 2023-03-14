package net.minecraft.client.gui.screens;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.TabOrderedElement;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.ScreenNarrationCollector;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.joml.Matrix4f;
import org.joml.Vector2ic;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class Screen extends AbstractContainerEventHandler implements Renderable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> ALLOWED_PROTOCOLS = Sets.newHashSet("http", "https");
    private static final int EXTRA_SPACE_AFTER_FIRST_TOOLTIP_LINE = 2;
    private static final Component USAGE_NARRATION = Component.translatable("narrator.screen.usage");
    protected final Component title;
    private final List<GuiEventListener> children = Lists.newArrayList();
    private final List<NarratableEntry> narratables = Lists.newArrayList();
    @Nullable
    protected Minecraft minecraft;
    private boolean initialized;
    protected ItemRenderer itemRenderer;
    public int width;
    public int height;
    private final List<Renderable> renderables = Lists.newArrayList();
    public boolean passEvents;
    protected Font font;
    @Nullable
    private URI clickedLink;
    private static final long NARRATE_SUPPRESS_AFTER_INIT_TIME = TimeUnit.SECONDS.toMillis(2L);
    private static final long NARRATE_DELAY_NARRATOR_ENABLED = NARRATE_SUPPRESS_AFTER_INIT_TIME;
    private static final long NARRATE_DELAY_MOUSE_MOVE = 750L;
    private static final long NARRATE_DELAY_MOUSE_ACTION = 200L;
    private static final long NARRATE_DELAY_KEYBOARD_ACTION = 200L;
    private final ScreenNarrationCollector narrationState = new ScreenNarrationCollector();
    private long narrationSuppressTime = Long.MIN_VALUE;
    private long nextNarrationTime = Long.MAX_VALUE;
    @Nullable
    private NarratableEntry lastNarratable;
    @Nullable
    private Screen.DeferredTooltipRendering deferredTooltipRendering;

    protected Screen(Component title) {
        this.title = title;
    }

    public Component getTitle() {
        return this.title;
    }

    public Component getNarrationMessage() {
        return this.getTitle();
    }

    public final void renderWithTooltip(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.render(poseStack, mouseX, mouseY, partialTick);
        if (this.deferredTooltipRendering != null) {
            this.renderTooltip(poseStack, this.deferredTooltipRendering, mouseX, mouseY);
            this.deferredTooltipRendering = null;
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        for (Renderable renderable : this.renderables) {
            renderable.render(poseStack, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256 && this.shouldCloseOnEsc()) {
            this.onClose();
            return true;
        }

        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }

        FocusNavigationEvent focusNavigationEvent = switch (keyCode) {
            case 258 -> this.createTabEvent();
            default -> null;
            case 262 -> this.createArrowEvent(ScreenDirection.RIGHT);
            case 263 -> this.createArrowEvent(ScreenDirection.LEFT);
            case 264 -> this.createArrowEvent(ScreenDirection.DOWN);
            case 265 -> this.createArrowEvent(ScreenDirection.UP);
        };
        if (focusNavigationEvent != null) {
            ComponentPath componentPath = super.nextFocusPath(focusNavigationEvent);
            if (componentPath == null && focusNavigationEvent instanceof FocusNavigationEvent.TabNavigation) {
                this.clearFocus();
                componentPath = super.nextFocusPath(focusNavigationEvent);
            }

            if (componentPath != null) {
                this.changeFocus(componentPath);
            }
        }

        return false;
    }

    private FocusNavigationEvent.TabNavigation createTabEvent() {
        boolean bl = !hasShiftDown();
        return new FocusNavigationEvent.TabNavigation(bl);
    }

    private FocusNavigationEvent.ArrowNavigation createArrowEvent(ScreenDirection direction) {
        return new FocusNavigationEvent.ArrowNavigation(direction);
    }

    protected void setInitialFocus(GuiEventListener listener) {
        ComponentPath componentPath = ComponentPath.path(this, listener.nextFocusPath(new FocusNavigationEvent.InitialFocus()));
        if (componentPath != null) {
            this.changeFocus(componentPath);
        }
    }

    private void clearFocus() {
        ComponentPath componentPath = this.getCurrentFocusPath();
        if (componentPath != null) {
            componentPath.applyFocus(false);
        }
    }

    @VisibleForTesting
    protected void changeFocus(ComponentPath path) {
        this.clearFocus();
        path.applyFocus(true);
    }

    public boolean shouldCloseOnEsc() {
        return true;
    }

    public void onClose() {
        this.minecraft.setScreen(null);
    }

    protected <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget) {
        this.renderables.add(widget);
        return this.addWidget(widget);
    }

    protected <T extends Renderable> T addRenderableOnly(T renderable) {
        this.renderables.add(renderable);
        return renderable;
    }

    protected <T extends GuiEventListener & NarratableEntry> T addWidget(T listener) {
        this.children.add(listener);
        this.narratables.add(listener);
        return listener;
    }

    protected void removeWidget(GuiEventListener listener) {
        if (listener instanceof Renderable) {
            this.renderables.remove((Renderable)listener);
        }

        if (listener instanceof NarratableEntry) {
            this.narratables.remove((NarratableEntry)listener);
        }

        this.children.remove(listener);
    }

    protected void clearWidgets() {
        this.renderables.clear();
        this.children.clear();
        this.narratables.clear();
    }

    protected void renderTooltip(PoseStack poseStack, ItemStack itemStack, int mouseX, int mouseY) {
        this.renderTooltip(poseStack, this.getTooltipFromItem(itemStack), itemStack.getTooltipImage(), mouseX, mouseY);
    }

    public void renderTooltip(PoseStack poseStack, List<Component> tooltips, Optional<TooltipComponent> visualTooltipComponent, int mouseX, int mouseY) {
        List<ClientTooltipComponent> list = tooltips.stream()
            .map(Component::getVisualOrderText)
            .map(ClientTooltipComponent::create)
            .collect(Collectors.toList());
        visualTooltipComponent.ifPresent(component -> list.add(1, ClientTooltipComponent.create(component)));
        this.renderTooltipInternal(poseStack, list, mouseX, mouseY, DefaultTooltipPositioner.INSTANCE);
    }

    public List<Component> getTooltipFromItem(ItemStack itemStack) {
        return itemStack.getTooltipLines(
            this.minecraft.player, this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL
        );
    }

    public void renderTooltip(PoseStack poseStack, Component text, int mouseX, int mouseY) {
        this.renderTooltip(poseStack, Arrays.asList(text.getVisualOrderText()), mouseX, mouseY);
    }

    public void renderComponentTooltip(PoseStack poseStack, List<Component> tooltips, int mouseX, int mouseY) {
        this.renderTooltip(poseStack, Lists.transform(tooltips, Component::getVisualOrderText), mouseX, mouseY);
    }

    public void renderTooltip(PoseStack poseStack, List<? extends FormattedCharSequence> tooltips, int mouseX, int mouseY) {
        this.renderTooltipInternal(
            poseStack, tooltips.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()), mouseX, mouseY, DefaultTooltipPositioner.INSTANCE
        );
    }

    private void renderTooltip(PoseStack poseStack, Screen.DeferredTooltipRendering deferredTooltip, int mouseX, int mouseY) {
        this.renderTooltipInternal(
            poseStack,
            deferredTooltip.tooltip().stream().map(ClientTooltipComponent::create).collect(Collectors.toList()),
            mouseX,
            mouseY,
            deferredTooltip.positioner()
        );
    }

    private void renderTooltipInternal(PoseStack poseStack, List<ClientTooltipComponent> components, int mouseX, int mouseY, ClientTooltipPositioner positioner) {
        if (!components.isEmpty()) {
            int i = 0;
            int j = components.size() == 1 ? -2 : 0;

            for (ClientTooltipComponent clientTooltipComponent : components) {
                int k = clientTooltipComponent.getWidth(this.font);
                if (k > i) {
                    i = k;
                }

                j += clientTooltipComponent.getHeight();
            }

            int l = i;
            int m = j;
            Vector2ic vector2ic = positioner.positionTooltip(this, mouseX, mouseY, l, m);
            int n = vector2ic.x();
            int o = vector2ic.y();
            poseStack.pushPose();
            int p = 400;
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            Matrix4f matrix4f = poseStack.last().pose();
            TooltipRenderUtil.renderTooltipBackground(
                (matrix4fx, bufferBuilderx, ix, jx, k, lx, mx, nx, ox) -> GuiComponent.fillGradient(matrix4fx, bufferBuilderx, ix, jx, k, lx, mx, nx, ox),
                matrix4f,
                bufferBuilder,
                n,
                o,
                l,
                m,
                400
            );
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            BufferUploader.drawWithShader(bufferBuilder.end());
            MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
            poseStack.translate(0.0F, 0.0F, 400.0F);
            int q = o;

            for (int r = 0; r < components.size(); r++) {
                ClientTooltipComponent clientTooltipComponent2 = components.get(r);
                clientTooltipComponent2.renderText(this.font, n, q, matrix4f, bufferSource);
                q += clientTooltipComponent2.getHeight() + (r == 0 ? 2 : 0);
            }

            bufferSource.endBatch();
            q = o;

            for (int s = 0; s < components.size(); s++) {
                ClientTooltipComponent clientTooltipComponent3 = components.get(s);
                clientTooltipComponent3.renderImage(this.font, n, q, poseStack, this.itemRenderer);
                q += clientTooltipComponent3.getHeight() + (s == 0 ? 2 : 0);
            }

            poseStack.popPose();
        }
    }

    protected void renderComponentHoverEffect(PoseStack poseStack, @Nullable Style style, int mouseX, int mouseY) {
        if (style != null && style.getHoverEvent() != null) {
            HoverEvent hoverEvent = style.getHoverEvent();
            HoverEvent.ItemStackInfo itemStackInfo = hoverEvent.getValue(HoverEvent.Action.SHOW_ITEM);
            if (itemStackInfo != null) {
                this.renderTooltip(poseStack, itemStackInfo.getItemStack(), mouseX, mouseY);
            } else {
                HoverEvent.EntityTooltipInfo entityTooltipInfo = hoverEvent.getValue(HoverEvent.Action.SHOW_ENTITY);
                if (entityTooltipInfo != null) {
                    if (this.minecraft.options.advancedItemTooltips) {
                        this.renderComponentTooltip(poseStack, entityTooltipInfo.getTooltipLines(), mouseX, mouseY);
                    }
                } else {
                    Component component = hoverEvent.getValue(HoverEvent.Action.SHOW_TEXT);
                    if (component != null) {
                        this.renderTooltip(poseStack, this.minecraft.font.split(component, Math.max(this.width / 2, 200)), mouseX, mouseY);
                    }
                }
            }
        }
    }

    protected void insertText(String text, boolean overwrite) {
    }

    public boolean handleComponentClicked(@Nullable Style style) {
        if (style == null) {
            return false;
        }

        ClickEvent clickEvent = style.getClickEvent();
        if (hasShiftDown()) {
            if (style.getInsertion() != null) {
                this.insertText(style.getInsertion(), false);
            }
        } else if (clickEvent != null) {
            if (clickEvent.getAction() == ClickEvent.Action.OPEN_URL) {
                if (!this.minecraft.options.chatLinks().get()) {
                    return false;
                }

                try {
                    URI uRI = new URI(clickEvent.getValue());
                    String string = uRI.getScheme();
                    if (string == null) {
                        throw new URISyntaxException(clickEvent.getValue(), "Missing protocol");
                    }

                    if (!ALLOWED_PROTOCOLS.contains(string.toLowerCase(Locale.ROOT))) {
                        throw new URISyntaxException(clickEvent.getValue(), "Unsupported protocol: " + string.toLowerCase(Locale.ROOT));
                    }

                    if (this.minecraft.options.chatLinksPrompt().get()) {
                        this.clickedLink = uRI;
                        this.minecraft.setScreen(new ConfirmLinkScreen(this::confirmLink, clickEvent.getValue(), false));
                    } else {
                        this.openLink(uRI);
                    }
                } catch (URISyntaxException uRISyntaxException) {
                    LOGGER.error("Can't open url for {}", clickEvent, uRISyntaxException);
                }
            } else if (clickEvent.getAction() == ClickEvent.Action.OPEN_FILE) {
                URI uRI2 = new File(clickEvent.getValue()).toURI();
                this.openLink(uRI2);
            } else if (clickEvent.getAction() == ClickEvent.Action.SUGGEST_COMMAND) {
                this.insertText(SharedConstants.filterText(clickEvent.getValue()), true);
            } else if (clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
                String string2 = SharedConstants.filterText(clickEvent.getValue());
                if (string2.startsWith("/")) {
                    if (!this.minecraft.player.connection.sendUnsignedCommand(string2.substring(1))) {
                        LOGGER.error("Not allowed to run command with signed argument from click event: '{}'", string2);
                    }
                } else {
                    LOGGER.error("Failed to run command without '/' prefix from click event: '{}'", string2);
                }
            } else if (clickEvent.getAction() == ClickEvent.Action.COPY_TO_CLIPBOARD) {
                this.minecraft.keyboardHandler.setClipboard(clickEvent.getValue());
            } else {
                LOGGER.error("Don't know how to handle {}", clickEvent);
            }

            return true;
        }

        return false;
    }

    public final void init(Minecraft minecraft, int width, int height) {
        this.minecraft = minecraft;
        this.itemRenderer = minecraft.getItemRenderer();
        this.font = minecraft.font;
        this.width = width;
        this.height = height;
        if (!this.initialized) {
            this.init();
        } else {
            this.repositionElements();
        }

        this.initialized = true;
        this.triggerImmediateNarration(false);
        this.suppressNarration(NARRATE_SUPPRESS_AFTER_INIT_TIME);
    }

    protected void rebuildWidgets() {
        this.clearWidgets();
        this.clearFocus();
        this.init();
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return this.children;
    }

    protected void init() {
    }

    public void tick() {
    }

    public void removed() {
    }

    public void added() {
    }

    public void renderBackground(PoseStack poseStack) {
        if (this.minecraft.level != null) {
            fillGradient(poseStack, 0, 0, this.width, this.height, -1072689136, -804253680);
        } else {
            this.renderDirtBackground(poseStack);
        }
    }

    public void renderDirtBackground(PoseStack poseStack) {
        RenderSystem.setShaderTexture(0, BACKGROUND_LOCATION);
        RenderSystem.setShaderColor(0.25F, 0.25F, 0.25F, 1.0F);
        int i = 32;
        blit(poseStack, 0, 0, 0, 0.0F, 0.0F, this.width, this.height, 32, 32);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public boolean isPauseScreen() {
        return true;
    }

    private void confirmLink(boolean doOpen) {
        if (doOpen) {
            this.openLink(this.clickedLink);
        }

        this.clickedLink = null;
        this.minecraft.setScreen(this);
    }

    private void openLink(URI uri) {
        Util.getPlatform().openUri(uri);
    }

    public static boolean hasControlDown() {
        return Minecraft.ON_OSX
            ? InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 343)
                || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 347)
            : InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 341)
                || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 345);
    }

    public static boolean hasShiftDown() {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 340)
            || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 344);
    }

    public static boolean hasAltDown() {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 342)
            || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 346);
    }

    public static boolean isCut(int keyCode) {
        return keyCode == 88 && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    public static boolean isPaste(int keyCode) {
        return keyCode == 86 && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    public static boolean isCopy(int keyCode) {
        return keyCode == 67 && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    public static boolean isSelectAll(int keyCode) {
        return keyCode == 65 && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    protected void repositionElements() {
        this.rebuildWidgets();
    }

    public void resize(Minecraft minecraft, int width, int height) {
        this.width = width;
        this.height = height;
        this.repositionElements();
    }

    public static void wrapScreenError(Runnable action, String errorDesc, String screenName) {
        try {
            action.run();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, errorDesc);
            CrashReportCategory crashReportCategory = crashReport.addCategory("Affected screen");
            crashReportCategory.setDetail("Screen name", () -> screenName);
            throw new ReportedException(crashReport);
        }
    }

    protected boolean isValidCharacterForName(String text, char charTyped, int cursorPos) {
        int i = text.indexOf(58);
        int j = text.indexOf(47);
        if (charTyped == ':') {
            return (j == -1 || cursorPos <= j) && i == -1;
        } else {
            return charTyped == '/'
                ? cursorPos > i
                : charTyped == '_' || charTyped == '-' || charTyped >= 'a' && charTyped <= 'z' || charTyped >= '0' && charTyped <= '9' || charTyped == '.';
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return true;
    }

    public void onFilesDrop(List<Path> packs) {
    }

    private void scheduleNarration(long delay, boolean stopSuppression) {
        this.nextNarrationTime = Util.getMillis() + delay;
        if (stopSuppression) {
            this.narrationSuppressTime = Long.MIN_VALUE;
        }
    }

    private void suppressNarration(long time) {
        this.narrationSuppressTime = Util.getMillis() + time;
    }

    public void afterMouseMove() {
        this.scheduleNarration(750L, false);
    }

    public void afterMouseAction() {
        this.scheduleNarration(200L, true);
    }

    public void afterKeyboardAction() {
        this.scheduleNarration(200L, true);
    }

    private boolean shouldRunNarration() {
        return this.minecraft.getNarrator().isActive();
    }

    public void handleDelayedNarration() {
        if (this.shouldRunNarration()) {
            long l = Util.getMillis();
            if (l > this.nextNarrationTime && l > this.narrationSuppressTime) {
                this.runNarration(true);
                this.nextNarrationTime = Long.MAX_VALUE;
            }
        }
    }

    public void triggerImmediateNarration(boolean onlyNarrateNew) {
        if (this.shouldRunNarration()) {
            this.runNarration(onlyNarrateNew);
        }
    }

    private void runNarration(boolean onlyNarrateNew) {
        this.narrationState.update(this::updateNarrationState);
        String string = this.narrationState.collectNarrationText(!onlyNarrateNew);
        if (!string.isEmpty()) {
            this.minecraft.getNarrator().sayNow(string);
        }
    }

    protected boolean shouldNarrateNavigation() {
        return true;
    }

    protected void updateNarrationState(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.getNarrationMessage());
        if (this.shouldNarrateNavigation()) {
            output.add(NarratedElementType.USAGE, USAGE_NARRATION);
        }

        this.updateNarratedWidget(output);
    }

    protected void updateNarratedWidget(NarrationElementOutput narrationElementOutput) {
        List<NarratableEntry> list = this.narratables.stream().filter(NarratableEntry::isActive).collect(Collectors.toList());
        Collections.sort(list, Comparator.comparingInt(TabOrderedElement::getTabOrderGroup));
        Screen.NarratableSearchResult narratableSearchResult = findNarratableWidget(list, this.lastNarratable);
        if (narratableSearchResult != null) {
            if (narratableSearchResult.priority.isTerminal()) {
                this.lastNarratable = narratableSearchResult.entry;
            }

            if (list.size() > 1) {
                narrationElementOutput.add(
                    NarratedElementType.POSITION, Component.translatable("narrator.position.screen", narratableSearchResult.index + 1, list.size())
                );
                if (narratableSearchResult.priority == NarratableEntry.NarrationPriority.FOCUSED) {
                    narrationElementOutput.add(NarratedElementType.USAGE, Component.translatable("narration.component_list.usage"));
                }
            }

            narratableSearchResult.entry.updateNarration(narrationElementOutput.nest());
        }
    }

    @Nullable
    public static Screen.NarratableSearchResult findNarratableWidget(List<? extends NarratableEntry> entries, @Nullable NarratableEntry target) {
        Screen.NarratableSearchResult narratableSearchResult = null;
        Screen.NarratableSearchResult narratableSearchResult2 = null;
        int i = 0;

        for (int j = entries.size(); i < j; i++) {
            NarratableEntry narratableEntry = entries.get(i);
            NarratableEntry.NarrationPriority narrationPriority = narratableEntry.narrationPriority();
            if (narrationPriority.isTerminal()) {
                if (narratableEntry != target) {
                    return new Screen.NarratableSearchResult(narratableEntry, i, narrationPriority);
                }

                narratableSearchResult2 = new Screen.NarratableSearchResult(narratableEntry, i, narrationPriority);
            } else if (narrationPriority.compareTo(narratableSearchResult != null ? narratableSearchResult.priority : NarratableEntry.NarrationPriority.NONE)
                > 0) {
                narratableSearchResult = new Screen.NarratableSearchResult(narratableEntry, i, narrationPriority);
            }
        }

        return narratableSearchResult != null ? narratableSearchResult : narratableSearchResult2;
    }

    public void narrationEnabled() {
        this.scheduleNarration(NARRATE_DELAY_NARRATOR_ENABLED, false);
    }

    public void setTooltipForNextRenderPass(List<FormattedCharSequence> tooltip) {
        this.setTooltipForNextRenderPass(tooltip, DefaultTooltipPositioner.INSTANCE, true);
    }

    public void setTooltipForNextRenderPass(List<FormattedCharSequence> tooltip, ClientTooltipPositioner positioner, boolean override) {
        if (this.deferredTooltipRendering == null || override) {
            this.deferredTooltipRendering = new Screen.DeferredTooltipRendering(tooltip, positioner);
        }
    }

    protected void setTooltipForNextRenderPass(Component tooltip) {
        this.setTooltipForNextRenderPass(Tooltip.splitTooltip(this.minecraft, tooltip));
    }

    public void setTooltipForNextRenderPass(Tooltip tooltip, ClientTooltipPositioner positioner, boolean override) {
        this.setTooltipForNextRenderPass(tooltip.toCharSequence(this.minecraft), positioner, override);
    }

    protected static void hideWidgets(AbstractWidget... widgets) {
        for (AbstractWidget abstractWidget : widgets) {
            abstractWidget.visible = false;
        }
    }

    @Override
    public ScreenRectangle getRectangle() {
        return new ScreenRectangle(0, 0, this.width, this.height);
    }

    @Environment(EnvType.CLIENT)
    record DeferredTooltipRendering(List<FormattedCharSequence> tooltip, ClientTooltipPositioner positioner) {
    }

    @Environment(EnvType.CLIENT)
    public static class NarratableSearchResult {
        public final NarratableEntry entry;
        public final int index;
        public final NarratableEntry.NarrationPriority priority;

        public NarratableSearchResult(NarratableEntry entry, int index, NarratableEntry.NarrationPriority priority) {
            this.entry = entry;
            this.index = index;
            this.priority = priority;
        }
    }
}

