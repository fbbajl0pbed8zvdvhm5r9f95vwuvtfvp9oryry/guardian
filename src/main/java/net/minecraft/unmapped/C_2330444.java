package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.source.BiomeSourceType;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
public class C_2330444 extends Screen {
    private static final List<Identifier> f_3873140 = Registry.CHUNK_GENERATOR_TYPE
        .keySet()
        .stream()
        .filter(identifier -> Registry.CHUNK_GENERATOR_TYPE.getOrDefault(identifier).isPublic())
        .collect(Collectors.toList());
    private final CreateWorldScreen f_5124542;
    private final List<Identifier> f_2340390 = Lists.newArrayList();
    private final Identifier[] f_8693590 = new Identifier[Registry.BIOME.keySet().size()];
    private String f_2099059;
    private C_2330444.C_1060512 f_7471771;
    private int f_3691505;
    private C_0818095 f_4765971;

    public C_2330444(CreateWorldScreen createWorldScreen, NbtCompound nbtCompound) {
        this.f_5124542 = createWorldScreen;
        int i = 0;

        for (Identifier identifier : Registry.BIOME.keySet()) {
            this.f_8693590[i] = identifier;
            i++;
        }

        Arrays.sort(this.f_8693590, (identifierx, identifier2) -> {
            String string = Registry.BIOME.getOrDefault(identifierx).getName().getString();
            String string2 = Registry.BIOME.getOrDefault(identifier2).getName().getString();
            return string.compareTo(string2);
        });
        this.m_2487822(nbtCompound);
    }

    private void m_2487822(NbtCompound nbtCompound) {
        if (nbtCompound.contains("chunk_generator", 10) && nbtCompound.getCompound("chunk_generator").contains("type", 8)) {
            Identifier identifier = new Identifier(nbtCompound.getCompound("chunk_generator").getString("type"));

            for (int i = 0; i < f_3873140.size(); i++) {
                if (f_3873140.get(i).equals(identifier)) {
                    this.f_3691505 = i;
                    break;
                }
            }
        }

        if (nbtCompound.contains("biome_source", 10) && nbtCompound.getCompound("biome_source").contains("biomes", 9)) {
            NbtList nbtList = nbtCompound.getCompound("biome_source").getList("biomes", 8);

            for (int j = 0; j < nbtList.size(); j++) {
                this.f_2340390.add(new Identifier(nbtList.getString(j)));
            }
        }
    }

    private NbtCompound m_7559404() {
        NbtCompound nbtCompound = new NbtCompound();
        NbtCompound nbtCompound2 = new NbtCompound();
        nbtCompound2.putString("type", Registry.BIOME_SOURCE_TYPE.getKey(BiomeSourceType.FIXED).toString());
        NbtCompound nbtCompound3 = new NbtCompound();
        NbtList nbtList = new NbtList();

        for (Identifier identifier : this.f_2340390) {
            nbtList.add(new NbtString(identifier.toString()));
        }

        nbtCompound3.put("biomes", nbtList);
        nbtCompound2.put("options", nbtCompound3);
        NbtCompound nbtCompound4 = new NbtCompound();
        NbtCompound nbtCompound5 = new NbtCompound();
        nbtCompound4.putString("type", f_3873140.get(this.f_3691505).toString());
        nbtCompound5.putString("default_block", "minecraft:stone");
        nbtCompound5.putString("default_fluid", "minecraft:water");
        nbtCompound4.put("options", nbtCompound5);
        nbtCompound.put("biome_source", nbtCompound2);
        nbtCompound.put("chunk_generator", nbtCompound4);
        return nbtCompound;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.f_2099059 = I18n.translate("createWorld.customize.buffet.title");
        this.addButton(
            new C_0818095(
                (this.width - 200) / 2,
                40,
                200,
                20,
                I18n.translate("createWorld.customize.buffet.generatortype")
                    + " "
                    + I18n.translate(Utils.makeTranslationKey("generator", f_3873140.get(this.f_3691505)))
            ) {
                @Override
                public void m_9319498() {
                    C_2330444.this.f_3691505++;
                    if (C_2330444.this.f_3691505 >= C_2330444.f_3873140.size()) {
                        C_2330444.this.f_3691505 = 0;
                    }

                    this.setMessage(
                        I18n.translate("createWorld.customize.buffet.generatortype")
                            + " "
                            + I18n.translate(Utils.makeTranslationKey("generator", C_2330444.f_3873140.get(C_2330444.this.f_3691505)))
                    );
                }
            }
        );
        this.f_7471771 = new C_2330444.C_1060512();
        this.children.add(this.f_7471771);
        this.f_4765971 = this.addButton(new C_0818095(this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void m_9319498() {
                C_2330444.this.f_5124542.generatorOptions = C_2330444.this.m_7559404();
                C_2330444.this.minecraft.openScreen(C_2330444.this.f_5124542);
            }
        });
        this.addButton(new C_0818095(this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void m_9319498() {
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
    class C_1060512 extends EntryListWidget<C_2330444.C_9705940> {
        private C_1060512() {
            super(C_2330444.this.minecraft, C_2330444.this.width, C_2330444.this.height, 80, C_2330444.this.height - 37, 16);

            for (int i = 0; i < C_2330444.this.f_8693590.length; i++) {
                this.add(C_2330444.this.new C_9705940());
            }
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return C_2330444.this.f_2340390.contains(C_2330444.this.f_8693590[i]);
        }

        @Override
        public boolean m_9957849() {
            return true;
        }

        @Override
        protected boolean m_5773187() {
            return C_2330444.this.getFocused() == this;
        }

        @Override
        public void changeFocus(boolean bl) {
            if (bl && C_2330444.this.f_2340390.isEmpty() && this.size() > 0) {
                C_2330444.this.f_2340390.add(C_2330444.this.f_8693590[0]);
            }
        }

        @Override
        protected void m_4868929(int i) {
            if (C_2330444.this.f_2340390.size() == 1) {
                C_2330444.this.f_2340390
                    .set(
                        0,
                        C_2330444.this.f_8693590[MathHelper.clamp(
                            ArrayUtils.indexOf(C_2330444.this.f_8693590, C_2330444.this.f_2340390.get(0)) + i, 0, this.size() - 1
                        )]
                    );
                this.m_2598063(this.getChildren().get(ArrayUtils.indexOf(C_2330444.this.f_8693590, C_2330444.this.f_2340390.get(0))));
                C_2330444.this.m_3441902();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_9705940 extends EntryListWidget.Entry<C_2330444.C_9705940> {
        private C_9705940() {
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            C_2330444.this.drawString(
                C_2330444.this.textRenderer,
                Registry.BIOME.getOrDefault(C_2330444.this.f_8693590[this.index]).getName().getString(),
                this.getX() + 5,
                this.getY() + 2,
                16777215
            );
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (i == 0) {
                C_2330444.this.f_2340390.clear();
                C_2330444.this.f_2340390.add(C_2330444.this.f_8693590[this.index]);
                C_2330444.this.m_3441902();
                return true;
            } else {
                return false;
            }
        }
    }
}

