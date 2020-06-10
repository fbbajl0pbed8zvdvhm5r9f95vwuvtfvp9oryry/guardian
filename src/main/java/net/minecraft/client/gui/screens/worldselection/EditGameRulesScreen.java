package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;

@Environment(EnvType.CLIENT)
public class EditGameRulesScreen extends Screen {
    private final Consumer<Optional<GameRules>> exitCallback;
    private RuleList rules;
    private final Set<RuleEntry> invalidEntries = Sets.newHashSet();
    private Button doneButton;
    @Nullable
    private List<FormattedText> tooltip;
    private final GameRules gameRules;

    public EditGameRulesScreen(GameRules gameRules, Consumer<Optional<GameRules>> consumer) {
        super(new TranslatableComponent("editGamerule.title"));
        this.gameRules = gameRules;
        this.exitCallback = consumer;
    }

    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        super.init();
        this.rules = new RuleList(this.gameRules);
        this.children.add(this.rules);
        this.addButton(new Button(this.width / 2 - 155 + 160, this.height - 29, 150, 20, CommonComponents.GUI_CANCEL, (button) -> {
            this.exitCallback.accept(Optional.empty());
        }));
        this.doneButton = (Button)this.addButton(new Button(this.width / 2 - 155, this.height - 29, 150, 20, CommonComponents.GUI_DONE, (button) -> {
            this.exitCallback.accept(Optional.of(this.gameRules));
        }));
    }

    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    public void onClose() {
        this.exitCallback.accept(Optional.empty());
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.tooltip = null;
        this.rules.render(poseStack, i, j, f);
        this.drawCenteredString(poseStack, this.font, this.title, this.width / 2, 20, 16777215);
        super.render(poseStack, i, j, f);
        if (this.tooltip != null) {
            this.renderTooltip(poseStack, this.tooltip, i, j);
        }

    }

    private void setTooltip(@Nullable List<FormattedText> list) {
        this.tooltip = list;
    }

    private void updateDoneButton() {
        this.doneButton.active = this.invalidEntries.isEmpty();
    }

    private void markInvalid(RuleEntry ruleEntry) {
        this.invalidEntries.add(ruleEntry);
        this.updateDoneButton();
    }

    private void clearInvalid(RuleEntry ruleEntry) {
        this.invalidEntries.remove(ruleEntry);
        this.updateDoneButton();
    }

    @Environment(EnvType.CLIENT)
    public class RuleList extends ContainerObjectSelectionList<RuleEntry> {
        public RuleList(final GameRules gameRules) {
            super(EditGameRulesScreen.this.minecraft, EditGameRulesScreen.this.width, EditGameRulesScreen.this.height, 43, EditGameRulesScreen.this.height - 32, 24);
            final Map<GameRules.Category, Map<GameRules.Key<?>, RuleEntry>> map = Maps.newHashMap();
            GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
                public void visitBoolean(GameRules.Key<GameRules.BooleanValue> key, GameRules.Type<GameRules.BooleanValue> type) {
                    this.addEntry(key, (component, list, string, booleanValue) -> {
                        return EditGameRulesScreen.thisx.new BooleanRuleEntry(component, list, string, booleanValue);
                    });
                }

                public void visitInteger(GameRules.Key<GameRules.IntegerValue> key, GameRules.Type<GameRules.IntegerValue> type) {
                    this.addEntry(key, (component, list, string, integerValue) -> {
                        return EditGameRulesScreen.thisx.new IntegerRuleEntry(component, list, string, integerValue);
                    });
                }

                private <T extends GameRules.Value<T>> void addEntry(GameRules.Key<T> key, EntryFactory<T> entryFactory) {
                    Component component = new TranslatableComponent(key.getDescriptionId());
                    Component component2 = (new TextComponent(key.getId())).withStyle(ChatFormatting.YELLOW);
                    T value = gameRules.getRule(key);
                    String string = value.serialize();
                    Component component3 = (new TranslatableComponent("editGamerule.default", new Object[]{new TextComponent(string)})).withStyle(ChatFormatting.GRAY);
                    String string2 = key.getDescriptionId() + ".description";
                    ImmutableList list2;
                    String string4;
                    if (I18n.exists(string2)) {
                        ImmutableList.Builder<FormattedText> builder = ImmutableList.builder().add((Object)component2);
                        Component component4 = new TranslatableComponent(string2);
                        EditGameRulesScreen.this.font.split(component4, 150).forEach(builder::add);
                        list2 = builder.add((Object)component3).build();
                        string4 = component4.getString() + "\n" + component3.getString();
                    } else {
                        list2 = ImmutableList.of(component2, component3);
                        string4 = component3.getString();
                    }

                    ((Map)map.computeIfAbsent(key.getCategory(), (category) -> {
                        return Maps.newHashMap();
                    })).put(key, entryFactory.create(component, list2, string4, value));
                }
            });
            map.entrySet().stream().sorted(Entry.comparingByKey()).forEach((entry) -> {
                this.addEntry(EditGameRulesScreen.this.new CategoryRuleEntry((new TranslatableComponent(((GameRules.Category)entry.getKey()).getDescriptionId())).withStyle(new ChatFormatting[]{ChatFormatting.BOLD, ChatFormatting.YELLOW})));
                ((Map)entry.getValue()).entrySet().stream().sorted(Entry.comparingByKey(Comparator.comparing(GameRules.Key::getId))).forEach((entryx) -> {
                    this.addEntry((AbstractSelectionList.Entry)entryx.getValue());
                });
            });
        }

        public void render(PoseStack poseStack, int i, int j, float f) {
            super.render(poseStack, i, j, f);
            if (this.isMouseOver((double)i, (double)j)) {
                RuleEntry ruleEntry = (RuleEntry)this.getEntryAtPosition((double)i, (double)j);
                if (ruleEntry != null) {
                    EditGameRulesScreen.this.setTooltip(ruleEntry.tooltip);
                }
            }

        }
    }

    @Environment(EnvType.CLIENT)
    public class IntegerRuleEntry extends GameRuleEntry {
        private final EditBox input;

        public IntegerRuleEntry(Component component, List<FormattedText> list, String string, GameRules.IntegerValue integerValue) {
            super(list, component);
            this.input = new EditBox(EditGameRulesScreen.this.minecraft.font, 10, 5, 42, 20, component.copy().append("\n").append(string).append("\n"));
            this.input.setValue(Integer.toString(integerValue.get()));
            this.input.setResponder((stringx) -> {
                if (integerValue.tryDeserialize(stringx)) {
                    this.input.setTextColor(14737632);
                    EditGameRulesScreen.this.clearInvalid(this);
                } else {
                    this.input.setTextColor(16711680);
                    EditGameRulesScreen.this.markInvalid(this);
                }

            });
            this.children.add(this.input);
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.renderLabel(poseStack, j, k);
            this.input.x = k + l - 44;
            this.input.y = j;
            this.input.render(poseStack, n, o, f);
        }
    }

    @Environment(EnvType.CLIENT)
    public class BooleanRuleEntry extends GameRuleEntry {
        private final Button checkbox;

        public BooleanRuleEntry(final Component component, List<FormattedText> list, final String string, final GameRules.BooleanValue booleanValue) {
            super(list, component);
            this.checkbox = new Button(10, 5, 44, 20, CommonComponents.optionStatus(booleanValue.get()), (button) -> {
                boolean bl = !booleanValue.get();
                booleanValue.set(bl, (MinecraftServer)null);
                button.setMessage(CommonComponents.optionStatus(booleanValue.get()));
            }) {
                protected MutableComponent createNarrationMessage() {
                    return BooleanRuleEntry.this.createFullMessage(component, booleanValue.get()).copy().append("\n").append(string);
                }
            };
            this.children.add(this.checkbox);
        }

        private MutableComponent createFullMessage(Component component, boolean bl) {
            return (new TextComponent("")).append(component).append(": ").append(CommonComponents.optionStatus(bl));
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.renderLabel(poseStack, j, k);
            this.checkbox.x = k + l - 45;
            this.checkbox.y = j;
            this.checkbox.render(poseStack, n, o, f);
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract class GameRuleEntry extends RuleEntry {
        private final List<FormattedText> label;
        protected final List<GuiEventListener> children = Lists.newArrayList();

        public GameRuleEntry(List<FormattedText> list, @Nullable Component component) {
            super(list);
            this.label = EditGameRulesScreen.this.minecraft.font.split(component, 175);
        }

        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        protected void renderLabel(PoseStack poseStack, int i, int j) {
            if (this.label.size() == 1) {
                EditGameRulesScreen.this.minecraft.font.draw(poseStack, (FormattedText)this.label.get(0), (float)j, (float)(i + 5), 16777215);
            } else if (this.label.size() >= 2) {
                EditGameRulesScreen.this.minecraft.font.draw(poseStack, (FormattedText)this.label.get(0), (float)j, (float)i, 16777215);
                EditGameRulesScreen.this.minecraft.font.draw(poseStack, (FormattedText)this.label.get(1), (float)j, (float)(i + 10), 16777215);
            }

        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface EntryFactory<T extends GameRules.Value<T>> {
        RuleEntry create(Component var1, List<FormattedText> var2, String var3, T var4);
    }

    @Environment(EnvType.CLIENT)
    public class CategoryRuleEntry extends RuleEntry {
        private final Component label;

        public CategoryRuleEntry(Component component) {
            super((List)null);
            this.label = component;
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            EditGameRulesScreen.this.drawCenteredString(poseStack, EditGameRulesScreen.this.minecraft.font, this.label, k + l / 2, j + 5, 16777215);
        }

        public List<? extends GuiEventListener> children() {
            return ImmutableList.of();
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract class RuleEntry extends ContainerObjectSelectionList.Entry<RuleEntry> {
        @Nullable
        private final List<FormattedText> tooltip;

        public RuleEntry(List<FormattedText> list) {
            this.tooltip = list;
        }
    }
}

