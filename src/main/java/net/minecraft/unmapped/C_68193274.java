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
public class C_68193274 extends Screen {
    private static final List<Identifier> f_02115937 = Registry.CHUNK_GENERATOR_TYPE
        .keySet()
        .stream()
        .filter(identifier -> Registry.CHUNK_GENERATOR_TYPE.getOrDefault(identifier).isPublic())
        .collect(Collectors.toList());
    private final CreateWorldScreen f_67526450;
    private final List<Identifier> f_76240738 = Lists.newArrayList();
    private final Identifier[] f_10458329 = new Identifier[Registry.BIOME.keySet().size()];
    private String f_28309324;
    private C_68193274.C_52739975 f_45529046;
    private int f_91690010;
    private C_01559903 f_07870089;

    public C_68193274(CreateWorldScreen createWorldScreen, NbtCompound nbtCompound) {
        this.f_67526450 = createWorldScreen;
        int i = 0;

        for (Identifier identifier : Registry.BIOME.keySet()) {
            this.f_10458329[i] = identifier;
            i++;
        }

        Arrays.sort(this.f_10458329, (identifierx, identifier2) -> {
            String string = Registry.BIOME.getOrDefault(identifierx).getName().getString();
            String string2 = Registry.BIOME.getOrDefault(identifier2).getName().getString();
            return string.compareTo(string2);
        });
        this.m_31221661(nbtCompound);
    }

    private void m_31221661(NbtCompound nbtCompound) {
        if (nbtCompound.contains("chunk_generator", 10) && nbtCompound.getCompound("chunk_generator").contains("type", 8)) {
            Identifier identifier = new Identifier(nbtCompound.getCompound("chunk_generator").getString("type"));

            for (int i = 0; i < f_02115937.size(); i++) {
                if (f_02115937.get(i).equals(identifier)) {
                    this.f_91690010 = i;
                    break;
                }
            }
        }

        if (nbtCompound.contains("biome_source", 10) && nbtCompound.getCompound("biome_source").contains("biomes", 9)) {
            NbtList nbtList = nbtCompound.getCompound("biome_source").getList("biomes", 8);

            for (int j = 0; j < nbtList.size(); j++) {
                this.f_76240738.add(new Identifier(nbtList.getString(j)));
            }
        }
    }

    private NbtCompound m_12347709() {
        NbtCompound nbtCompound = new NbtCompound();
        NbtCompound nbtCompound2 = new NbtCompound();
        nbtCompound2.putString("type", Registry.BIOME_SOURCE_TYPE.getKey(BiomeSourceType.FIXED).toString());
        NbtCompound nbtCompound3 = new NbtCompound();
        NbtList nbtList = new NbtList();

        for (Identifier identifier : this.f_76240738) {
            nbtList.add(new NbtString(identifier.toString()));
        }

        nbtCompound3.put("biomes", nbtList);
        nbtCompound2.put("options", nbtCompound3);
        NbtCompound nbtCompound4 = new NbtCompound();
        NbtCompound nbtCompound5 = new NbtCompound();
        nbtCompound4.putString("type", f_02115937.get(this.f_91690010).toString());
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
        this.f_28309324 = I18n.translate("createWorld.customize.buffet.title");
        this.addButton(
            new C_01559903(
                (this.width - 200) / 2,
                40,
                200,
                20,
                I18n.translate("createWorld.customize.buffet.generatortype")
                    + " "
                    + I18n.translate(Utils.makeTranslationKey("generator", f_02115937.get(this.f_91690010)))
            ) {
                @Override
                public void m_83430595() {
                    C_68193274.this.f_91690010++;
                    if (C_68193274.this.f_91690010 >= C_68193274.f_02115937.size()) {
                        C_68193274.this.f_91690010 = 0;
                    }

                    this.setMessage(
                        I18n.translate("createWorld.customize.buffet.generatortype")
                            + " "
                            + I18n.translate(Utils.makeTranslationKey("generator", C_68193274.f_02115937.get(C_68193274.this.f_91690010)))
                    );
                }
            }
        );
        this.f_45529046 = new C_68193274.C_52739975();
        this.children.add(this.f_45529046);
        this.f_07870089 = this.addButton(new C_01559903(this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void m_83430595() {
                C_68193274.this.f_67526450.generatorOptions = C_68193274.this.m_12347709();
                C_68193274.this.minecraft.openScreen(C_68193274.this.f_67526450);
            }
        });
        this.addButton(new C_01559903(this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void m_83430595() {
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
    class C_52739975 extends EntryListWidget<C_68193274.C_77261654> {
        private C_52739975() {
            super(C_68193274.this.minecraft, C_68193274.this.width, C_68193274.this.height, 80, C_68193274.this.height - 37, 16);

            for (int i = 0; i < C_68193274.this.f_10458329.length; i++) {
                this.add(C_68193274.this.new C_77261654());
            }
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return C_68193274.this.f_76240738.contains(C_68193274.this.f_10458329[i]);
        }

        @Override
        public boolean m_09071144() {
            return true;
        }

        @Override
        protected boolean m_19054968() {
            return C_68193274.this.getFocused() == this;
        }

        @Override
        public void changeFocus(boolean bl) {
            if (bl && C_68193274.this.f_76240738.isEmpty() && this.size() > 0) {
                C_68193274.this.f_76240738.add(C_68193274.this.f_10458329[0]);
            }
        }

        @Override
        protected void m_59847856(int i) {
            if (C_68193274.this.f_76240738.size() == 1) {
                C_68193274.this.f_76240738
                    .set(
                        0,
                        C_68193274.this.f_10458329[MathHelper.clamp(
                            ArrayUtils.indexOf(C_68193274.this.f_10458329, C_68193274.this.f_76240738.get(0)) + i, 0, this.size() - 1
                        )]
                    );
                this.m_05038732(this.getChildren().get(ArrayUtils.indexOf(C_68193274.this.f_10458329, C_68193274.this.f_76240738.get(0))));
                C_68193274.this.m_86083159();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_77261654 extends EntryListWidget.Entry<C_68193274.C_77261654> {
        private C_77261654() {
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            C_68193274.this.drawString(
                C_68193274.this.textRenderer,
                Registry.BIOME.getOrDefault(C_68193274.this.f_10458329[this.index]).getName().getString(),
                this.getX() + 5,
                this.getY() + 2,
                16777215
            );
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (i == 0) {
                C_68193274.this.f_76240738.clear();
                C_68193274.this.f_76240738.add(C_68193274.this.f_10458329[this.index]);
                C_68193274.this.m_86083159();
                return true;
            } else {
                return false;
            }
        }
    }
}

