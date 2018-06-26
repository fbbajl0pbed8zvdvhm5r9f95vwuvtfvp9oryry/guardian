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
public class C_2330444 extends Screen {
    private static final List<Identifier> f_3873140 = ChunkGeneratorType.f_9802205
        .entrySet()
        .stream()
        .filter(identifier -> ChunkGeneratorType.f_9802205.get(identifier).isPublic())
        .collect(Collectors.toList());
    private final CreateWorldScreen f_5124542;
    private final List<Identifier> f_2340390 = Lists.newArrayList();
    private final Identifier[] f_8693590 = new Identifier[Biome.REGISTRY.entrySet().size()];
    private String f_2099059;
    private C_2330444.C_6216142 f_7471771;
    private int f_3691505;
    private ButtonWidget f_4765971;

    public C_2330444(CreateWorldScreen createWorldScreen, JsonElement jsonElement) {
        this.f_5124542 = createWorldScreen;
        int i = 0;

        for (Identifier identifier : Biome.REGISTRY.entrySet()) {
            this.f_8693590[i] = identifier;
            i++;
        }

        Arrays.sort(this.f_8693590, (identifierx, identifier2) -> {
            String string = Biome.REGISTRY.get(identifierx).getName().getString();
            String string2 = Biome.REGISTRY.get(identifier2).getName().getString();
            return string.compareTo(string2);
        });
        this.m_2487822(jsonElement);
    }

    private void m_2487822(JsonElement jsonElement) {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        if (jsonObject.has("chunk_generator") && jsonObject.getAsJsonObject("chunk_generator").has("type")) {
            Identifier identifier = new Identifier(jsonObject.getAsJsonObject("chunk_generator").getAsJsonPrimitive("type").getAsString());

            for (int i = 0; i < f_3873140.size(); i++) {
                if (f_3873140.get(i).equals(identifier)) {
                    this.f_3691505 = i;
                    break;
                }
            }
        }

        if (jsonObject.has("biome_source") && jsonObject.getAsJsonObject("biome_source").has("biomes")) {
            JsonArray jsonArray = jsonObject.getAsJsonObject("biome_source").getAsJsonArray("biomes");

            for (int j = 0; j < jsonArray.size(); j++) {
                this.f_2340390.add(new Identifier(jsonArray.get(j).getAsString()));
            }
        }
    }

    private JsonElement m_7559404() {
        JsonObject jsonObject = new JsonObject();
        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.addProperty("type", BiomeSourceType.REGISTRY.getKey(BiomeSourceType.FIXED).toString());
        JsonObject jsonObject3 = new JsonObject();
        JsonArray jsonArray = new JsonArray();

        for (Identifier identifier : this.f_2340390) {
            jsonArray.add(identifier.toString());
        }

        jsonObject3.add("biomes", jsonArray);
        jsonObject2.add("options", jsonObject3);
        JsonObject jsonObject4 = new JsonObject();
        JsonObject jsonObject5 = new JsonObject();
        jsonObject4.addProperty("type", f_3873140.get(this.f_3691505).toString());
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
        return this.f_7471771;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.f_2099059 = I18n.translate("createWorld.customize.buffet.title");
        this.f_7471771 = new C_2330444.C_6216142();
        this.children.add(this.f_7471771);
        this.addButton(
            new ButtonWidget(
                2,
                (this.width - 200) / 2,
                40,
                200,
                20,
                I18n.translate("createWorld.customize.buffet.generatortype")
                    + " "
                    + I18n.translate(Utils.makeTranslationKey("generator", f_3873140.get(this.f_3691505)))
            ) {
                @Override
                public void click(double d, double e) {
                    C_2330444.this.f_3691505++;
                    if (C_2330444.this.f_3691505 >= C_2330444.f_3873140.size()) {
                        C_2330444.this.f_3691505 = 0;
                    }

                    this.message = I18n.translate("createWorld.customize.buffet.generatortype")
                        + " "
                        + I18n.translate(Utils.makeTranslationKey("generator", C_2330444.f_3873140.get(C_2330444.this.f_3691505)));
                }
            }
        );
        this.f_4765971 = this.addButton(new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                C_2330444.this.f_5124542.generatorOptions = C_2330444.this.m_7559404();
                C_2330444.this.minecraft.openScreen(C_2330444.this.f_5124542);
            }
        });
        this.addButton(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                C_2330444.this.minecraft.openScreen(C_2330444.this.f_5124542);
            }
        });
        this.m_3441902();
    }

    public void m_3441902() {
        this.f_4765971.active = !this.f_2340390.isEmpty();
    }

    @Override
    public void render(int i, int j, float f) {
        this.drawBackgroundTexture(0);
        this.f_7471771.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.f_2099059, this.width / 2, 8, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.buffet.generator"), this.width / 2, 30, 10526880);
        this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.buffet.biome"), this.width / 2, 68, 10526880);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    class C_6216142 extends ListWidget {
        private C_6216142() {
            super(C_2330444.this.minecraft, C_2330444.this.width, C_2330444.this.height, 80, C_2330444.this.height - 37, 16);
        }

        @Override
        protected int size() {
            return C_2330444.this.f_8693590.length;
        }

        @Override
        protected boolean entryClicked(int i, int j, double d, double e) {
            C_2330444.this.f_2340390.clear();
            C_2330444.this.f_2340390.add(C_2330444.this.f_8693590[i]);
            C_2330444.this.m_3441902();
            return true;
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return C_2330444.this.f_2340390.contains(C_2330444.this.f_8693590[i]);
        }

        @Override
        protected void renderBackground() {
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
            this.drawString(C_2330444.this.textRenderer, Biome.REGISTRY.get(C_2330444.this.f_8693590[i]).getName().getString(), j + 5, k + 2, 16777215);
        }
    }
}

