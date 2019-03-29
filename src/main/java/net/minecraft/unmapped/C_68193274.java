package net.minecraft.unmapped;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.resource.Identifier;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.source.BiomeSourceType;

@Environment(EnvType.CLIENT)
public class C_68193274 extends Screen {
    private static final List<Identifier> f_02115937 = Registry.CHUNK_GENERATOR_TYPE
        .keySet()
        .stream()
        .filter(identifier -> Registry.CHUNK_GENERATOR_TYPE.getOrDefault(identifier).isPublic())
        .collect(Collectors.toList());
    private final CreateWorldScreen f_67526450;
    private final NbtCompound f_55190818;
    private C_68193274.C_52739975 f_45529046;
    private int f_91690010;
    private C_01559903 f_07870089;

    public C_68193274(CreateWorldScreen createWorldScreen, NbtCompound nbtCompound) {
        super(new TranslatableText("createWorld.customize.buffet.title"));
        this.f_67526450 = createWorldScreen;
        this.f_55190818 = nbtCompound;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.addButton(
            new C_01559903(
                (this.width - 200) / 2,
                40,
                200,
                20,
                I18n.translate("createWorld.customize.buffet.generatortype")
                    + " "
                    + I18n.translate(Utils.makeTranslationKey("generator", f_02115937.get(this.f_91690010))),
                c_01559903 -> {
                    this.f_91690010++;
                    if (this.f_91690010 >= f_02115937.size()) {
                        this.f_91690010 = 0;
                    }

                    c_01559903.setMessage(
                        I18n.translate("createWorld.customize.buffet.generatortype")
                            + " "
                            + I18n.translate(Utils.makeTranslationKey("generator", f_02115937.get(this.f_91690010)))
                    );
                }
            )
        );
        this.f_45529046 = new C_68193274.C_52739975();
        this.children.add(this.f_45529046);
        this.f_07870089 = this.addButton(new C_01559903(this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done"), c_01559903 -> {
            this.f_67526450.f_71225390 = this.m_12347709();
            this.minecraft.openScreen(this.f_67526450);
        }));
        this.addButton(
            new C_01559903(
                this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel"), c_01559903 -> this.minecraft.openScreen(this.f_67526450)
            )
        );
        this.m_31221661();
        this.m_86083159();
    }

    private void m_31221661() {
        if (this.f_55190818.contains("chunk_generator", 10) && this.f_55190818.getCompound("chunk_generator").contains("type", 8)) {
            Identifier identifier = new Identifier(this.f_55190818.getCompound("chunk_generator").getString("type"));

            for (int i = 0; i < f_02115937.size(); i++) {
                if (f_02115937.get(i).equals(identifier)) {
                    this.f_91690010 = i;
                    break;
                }
            }
        }

        if (this.f_55190818.contains("biome_source", 10) && this.f_55190818.getCompound("biome_source").contains("biomes", 9)) {
            NbtList nbtList = this.f_55190818.getCompound("biome_source").getList("biomes", 8);

            for (int j = 0; j < nbtList.size(); j++) {
                Identifier identifier2 = new Identifier(nbtList.getString(j));
                this.f_45529046
                    .m_50474999(
                        this.f_45529046
                            .getChildren()
                            .stream()
                            .filter(c_77261654 -> Objects.equals(c_77261654.f_78912079, identifier2))
                            .findFirst()
                            .orElse(null)
                    );
            }
        }

        this.f_55190818.remove("chunk_generator");
        this.f_55190818.remove("biome_source");
    }

    private NbtCompound m_12347709() {
        NbtCompound nbtCompound = new NbtCompound();
        NbtCompound nbtCompound2 = new NbtCompound();
        nbtCompound2.putString("type", Registry.BIOME_SOURCE_TYPE.getKey(BiomeSourceType.FIXED).toString());
        NbtCompound nbtCompound3 = new NbtCompound();
        NbtList nbtList = new NbtList();
        nbtList.add(new NbtString(this.f_45529046.getSelected().f_78912079.toString()));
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

    public void m_86083159() {
        this.f_07870089.active = this.f_45529046.getSelected() != null;
    }

    @Override
    public void render(int i, int j, float f) {
        this.drawBackgroundTexture(0);
        this.f_45529046.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 8, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.buffet.generator"), this.width / 2, 30, 10526880);
        this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.buffet.biome"), this.width / 2, 68, 10526880);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    class C_52739975 extends EntryListWidget<C_68193274.C_52739975.C_77261654> {
        private C_52739975() {
            super(C_68193274.this.minecraft, C_68193274.this.width, C_68193274.this.height, 80, C_68193274.this.height - 37, 16);
            Registry.BIOME
                .keySet()
                .stream()
                .sorted(Comparator.comparing(identifier -> Registry.BIOME.getOrDefault(identifier).getName().getString()))
                .forEach(identifier -> this.add(new C_68193274.C_52739975.C_77261654(identifier)));
        }

        @Override
        protected boolean m_11149223() {
            return C_68193274.this.m_47978329() == this;
        }

        public void m_50474999(@Nullable C_68193274.C_52739975.C_77261654 c_77261654) {
            super.setSelected(c_77261654);
            if (c_77261654 != null) {
                NarratorChatListener.INSTANCE
                    .m_23498058(new TranslatableText("narrator.select", Registry.BIOME.getOrDefault(c_77261654.f_78912079).getName().getString()).getString());
            }
        }

        @Override
        protected void m_64376010(int i) {
            super.m_64376010(i);
            C_68193274.this.m_86083159();
        }

        @Environment(EnvType.CLIENT)
        class C_77261654 extends EntryListWidget.Entry<C_68193274.C_52739975.C_77261654> {
            private final Identifier f_78912079;

            public C_77261654(Identifier identifier) {
                this.f_78912079 = identifier;
            }

            @Override
            public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                C_52739975.this.drawString(
                    C_68193274.this.textRenderer, Registry.BIOME.getOrDefault(this.f_78912079).getName().getString(), k + 5, j + 2, 16777215
                );
            }

            @Override
            public boolean mouseClicked(double d, double e, int i) {
                if (i == 0) {
                    C_52739975.this.m_50474999(this);
                    C_68193274.this.m_86083159();
                    return true;
                } else {
                    return false;
                }
            }
        }
    }
}

