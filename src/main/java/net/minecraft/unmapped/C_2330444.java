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
public class C_2330444 extends Screen {
    private static final List<Identifier> f_3873140 = Registry.CHUNK_GENERATOR_TYPE
        .keySet()
        .stream()
        .filter(identifier -> Registry.CHUNK_GENERATOR_TYPE.getOrDefault(identifier).isPublic())
        .collect(Collectors.toList());
    private final CreateWorldScreen f_5124542;
    private final NbtCompound f_6768170;
    private C_2330444.C_1060512 f_7471771;
    private int f_3691505;
    private C_0818095 f_4765971;

    public C_2330444(CreateWorldScreen createWorldScreen, NbtCompound nbtCompound) {
        super(new TranslatableText("createWorld.customize.buffet.title"));
        this.f_5124542 = createWorldScreen;
        this.f_6768170 = nbtCompound;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.addButton(
            new C_0818095(
                (this.width - 200) / 2,
                40,
                200,
                20,
                I18n.translate("createWorld.customize.buffet.generatortype")
                    + " "
                    + I18n.translate(Utils.makeTranslationKey("generator", f_3873140.get(this.f_3691505))),
                c_0818095 -> {
                    this.f_3691505++;
                    if (this.f_3691505 >= f_3873140.size()) {
                        this.f_3691505 = 0;
                    }

                    c_0818095.setMessage(
                        I18n.translate("createWorld.customize.buffet.generatortype")
                            + " "
                            + I18n.translate(Utils.makeTranslationKey("generator", f_3873140.get(this.f_3691505)))
                    );
                }
            )
        );
        this.f_7471771 = new C_2330444.C_1060512();
        this.children.add(this.f_7471771);
        this.f_4765971 = this.addButton(new C_0818095(this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done"), c_0818095 -> {
            this.f_5124542.f_9214224 = this.m_7559404();
            this.minecraft.openScreen(this.f_5124542);
        }));
        this.addButton(
            new C_0818095(this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel"), c_0818095 -> this.minecraft.openScreen(this.f_5124542))
        );
        this.m_2487822();
        this.m_3441902();
    }

    private void m_2487822() {
        if (this.f_6768170.contains("chunk_generator", 10) && this.f_6768170.getCompound("chunk_generator").contains("type", 8)) {
            Identifier identifier = new Identifier(this.f_6768170.getCompound("chunk_generator").getString("type"));

            for (int i = 0; i < f_3873140.size(); i++) {
                if (f_3873140.get(i).equals(identifier)) {
                    this.f_3691505 = i;
                    break;
                }
            }
        }

        if (this.f_6768170.contains("biome_source", 10) && this.f_6768170.getCompound("biome_source").contains("biomes", 9)) {
            NbtList nbtList = this.f_6768170.getCompound("biome_source").getList("biomes", 8);

            for (int j = 0; j < nbtList.size(); j++) {
                Identifier identifier2 = new Identifier(nbtList.getString(j));
                this.f_7471771
                    .setSelected(
                        this.f_7471771.children().stream().filter(c_3043124 -> Objects.equals(c_3043124.f_2642462, identifier2)).findFirst().orElse(null)
                    );
            }
        }

        this.f_6768170.remove("chunk_generator");
        this.f_6768170.remove("biome_source");
    }

    private NbtCompound m_7559404() {
        NbtCompound nbtCompound = new NbtCompound();
        NbtCompound nbtCompound2 = new NbtCompound();
        nbtCompound2.putString("type", Registry.BIOME_SOURCE_TYPE.getKey(BiomeSourceType.FIXED).toString());
        NbtCompound nbtCompound3 = new NbtCompound();
        NbtList nbtList = new NbtList();
        nbtList.add(new NbtString(this.f_7471771.getSelected().f_2642462.toString()));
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

    public void m_3441902() {
        this.f_4765971.active = this.f_7471771.getSelected() != null;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderDirtBackground(0);
        this.f_7471771.render(i, j, f);
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 8, 16777215);
        this.drawCenteredString(this.font, I18n.translate("createWorld.customize.buffet.generator"), this.width / 2, 30, 10526880);
        this.drawCenteredString(this.font, I18n.translate("createWorld.customize.buffet.biome"), this.width / 2, 68, 10526880);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    class C_1060512 extends EntryListWidget<C_2330444.C_1060512.C_3043124> {
        private C_1060512() {
            super(C_2330444.this.minecraft, C_2330444.this.width, C_2330444.this.height, 80, C_2330444.this.height - 37, 16);
            Registry.BIOME
                .keySet()
                .stream()
                .sorted(Comparator.comparing(identifier -> Registry.BIOME.getOrDefault(identifier).getName().getString()))
                .forEach(identifier -> this.add(new C_2330444.C_1060512.C_3043124(identifier)));
        }

        @Override
        protected boolean m_8025042() {
            return C_2330444.this.getFocused() == this;
        }

        public void setSelected(@Nullable C_2330444.C_1060512.C_3043124 c_3043124) {
            super.setSelected(c_3043124);
            if (c_3043124 != null) {
                NarratorChatListener.INSTANCE
                    .m_5113231(new TranslatableText("narrator.select", Registry.BIOME.getOrDefault(c_3043124.f_2642462).getName().getString()).getString());
            }
        }

        @Override
        protected void m_5530595(int i) {
            super.m_5530595(i);
            C_2330444.this.m_3441902();
        }

        @Environment(EnvType.CLIENT)
        class C_3043124 extends EntryListWidget.Entry<C_2330444.C_1060512.C_3043124> {
            private final Identifier f_2642462;

            public C_3043124(Identifier identifier) {
                this.f_2642462 = identifier;
            }

            @Override
            public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                C_1060512.this.drawString(C_2330444.this.font, Registry.BIOME.getOrDefault(this.f_2642462).getName().getString(), k + 5, j + 2, 16777215);
            }

            @Override
            public boolean mouseClicked(double d, double e, int i) {
                if (i == 0) {
                    C_1060512.this.setSelected(this);
                    C_2330444.this.m_3441902();
                    return true;
                } else {
                    return false;
                }
            }
        }
    }
}

