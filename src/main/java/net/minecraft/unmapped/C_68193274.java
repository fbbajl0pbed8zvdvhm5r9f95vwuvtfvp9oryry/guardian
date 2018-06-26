package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSourceType;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;

@Environment(EnvType.CLIENT)
public class C_68193274 extends Screen {
    private static final List<Identifier> f_02115937 = ChunkGeneratorType.f_74508612
        .entrySet()
        .stream()
        .filter(identifier -> ChunkGeneratorType.f_74508612.get(identifier).isPublic())
        .collect(Collectors.toList());
    private final CreateWorldScreen f_67526450;
    private final List<Identifier> f_76240738 = Lists.newArrayList();
    private final Identifier[] f_10458329 = new Identifier[Biome.REGISTRY.entrySet().size()];
    private String f_28309324;
    private C_68193274.C_87341273 f_45529046;
    private int f_91690010;
    private ButtonWidget f_07870089;

    public C_68193274(CreateWorldScreen createWorldScreen, JsonElement jsonElement) {
        this.f_67526450 = createWorldScreen;
        int i = 0;

        for (Identifier identifier : Biome.REGISTRY.entrySet()) {
            this.f_10458329[i] = identifier;
            i++;
        }

        Arrays.sort(this.f_10458329, (identifierx, identifier2) -> {
            String string = Biome.REGISTRY.get(identifierx).getName().getString();
            String string2 = Biome.REGISTRY.get(identifier2).getName().getString();
            return string.compareTo(string2);
        });
        this.m_31221661(jsonElement);
    }

    private void m_31221661(JsonElement jsonElement) {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        if (jsonObject.has("chunk_generator") && jsonObject.getAsJsonObject("chunk_generator").has("type")) {
            Identifier identifier = new Identifier(jsonObject.getAsJsonObject("chunk_generator").getAsJsonPrimitive("type").getAsString());

            for (int i = 0; i < f_02115937.size(); i++) {
                if (f_02115937.get(i).equals(identifier)) {
                    this.f_91690010 = i;
                    break;
                }
            }
        }

        if (jsonObject.has("biome_source") && jsonObject.getAsJsonObject("biome_source").has("biomes")) {
            JsonArray jsonArray = jsonObject.getAsJsonObject("biome_source").getAsJsonArray("biomes");

            for (int j = 0; j < jsonArray.size(); j++) {
                this.f_76240738.add(new Identifier(jsonArray.get(j).getAsString()));
            }
        }
    }

    private JsonElement m_12347709() {
        JsonObject jsonObject = new JsonObject();
        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.addProperty("type", BiomeSourceType.REGISTRY.getKey(BiomeSourceType.FIXED).toString());
        JsonObject jsonObject3 = new JsonObject();
        JsonArray jsonArray = new JsonArray();

        for (Identifier identifier : this.f_76240738) {
            jsonArray.add(identifier.toString());
        }

        jsonObject3.add("biomes", jsonArray);
        jsonObject2.add("options", jsonObject3);
        JsonObject jsonObject4 = new JsonObject();
        JsonObject jsonObject5 = new JsonObject();
        jsonObject4.addProperty("type", f_02115937.get(this.f_91690010).toString());
        jsonObject5.addProperty("default_block", "minecraft:stone");
        jsonObject5.addProperty("default_fluid", "minecraft:water");
        jsonObject4.add("options", jsonObject5);
        jsonObject.add("biome_source", jsonObject2);
        jsonObject.add("chunk_generator", jsonObject4);
        return jsonObject;
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.f_45529046;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.f_28309324 = I18n.translate("createWorld.customize.buffet.title");
        this.f_45529046 = new C_68193274.C_87341273();
        this.children.add(this.f_45529046);
        this.addButton(
            new ButtonWidget(
                2,
                (this.width - 200) / 2,
                40,
                200,
                20,
                I18n.translate("createWorld.customize.buffet.generatortype")
                    + " "
                    + I18n.translate(Utils.makeTranslationKey("generator", f_02115937.get(this.f_91690010)))
            ) {
                @Override
                public void click(double d, double e) {
                    C_68193274.this.f_91690010++;
                    if (C_68193274.this.f_91690010 >= C_68193274.f_02115937.size()) {
                        C_68193274.this.f_91690010 = 0;
                    }

                    this.message = I18n.translate("createWorld.customize.buffet.generatortype")
                        + " "
                        + I18n.translate(Utils.makeTranslationKey("generator", C_68193274.f_02115937.get(C_68193274.this.f_91690010)));
                }
            }
        );
        this.f_07870089 = this.addButton(new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                C_68193274.this.f_67526450.generatorOptions = C_68193274.this.m_12347709();
                C_68193274.this.minecraft.openScreen(C_68193274.this.f_67526450);
            }
        });
        this.addButton(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                C_68193274.this.minecraft.openScreen(C_68193274.this.f_67526450);
            }
        });
        this.m_86083159();
    }

    public void m_86083159() {
        this.f_07870089.active = !this.f_76240738.isEmpty();
    }

    @Override
    public void render(int i, int j, float f) {
        this.drawBackgroundTexture(0);
        this.f_45529046.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.f_28309324, this.width / 2, 8, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.buffet.generator"), this.width / 2, 30, 10526880);
        this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.buffet.biome"), this.width / 2, 68, 10526880);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    class C_87341273 extends ListWidget {
        private C_87341273() {
            super(C_68193274.this.minecraft, C_68193274.this.width, C_68193274.this.height, 80, C_68193274.this.height - 37, 16);
        }

        @Override
        protected int size() {
            return C_68193274.this.f_10458329.length;
        }

        @Override
        protected boolean entryClicked(int i, int j, double d, double e) {
            C_68193274.this.f_76240738.clear();
            C_68193274.this.f_76240738.add(C_68193274.this.f_10458329[i]);
            C_68193274.this.m_86083159();
            return true;
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return C_68193274.this.f_76240738.contains(C_68193274.this.f_10458329[i]);
        }

        @Override
        protected void renderBackground() {
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
            this.drawString(C_68193274.this.textRenderer, Biome.REGISTRY.get(C_68193274.this.f_10458329[i]).getName().getString(), j + 5, k + 2, 16777215);
        }
    }
}

