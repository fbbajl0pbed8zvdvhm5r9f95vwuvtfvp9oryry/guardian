package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4276;
import net.minecraft.block.BannerPattern;
import net.minecraft.client.texture.ColorMaskTexture;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public class class_2871 {
    public static final class_2871.class_2872 field_13540 = new class_2871.class_2872(
        "banner_", new Identifier("textures/entity/banner_base.png"), "textures/entity/banner/"
    );
    public static final class_2871.class_2872 field_13541 = new class_2871.class_2872(
        "shield_", new Identifier("textures/entity/shield_base.png"), "textures/entity/shield/"
    );
    public static final Identifier TEXTURE_SHIELD_BASE = new Identifier("textures/entity/shield_base_nopattern.png");
    public static final Identifier TEXTURE_BANNER_BASE = new Identifier("textures/entity/banner/base.png");

    @Environment(EnvType.CLIENT)
    static class class_2472 {
        public long field_11012;
        public Identifier field_11013;

        private class_2472() {
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_2872 {
        private final Map<String, class_2871.class_2472> field_13544 = Maps.newLinkedHashMap();
        private final Identifier field_13545;
        private final String field_13546;
        private final String field_13547;

        public class_2872(String string, Identifier identifier, String string2) {
            this.field_13547 = string;
            this.field_13545 = identifier;
            this.field_13546 = string2;
        }

        @Nullable
        public Identifier method_12344(String string, List<BannerPattern> list, List<DyeColor> list2) {
            if (string.isEmpty()) {
                return null;
            }

            if (!list.isEmpty() && !list2.isEmpty()) {
                string = this.field_13547 + string;
                class_2871.class_2472 lvt4 = this.field_13544.get(string);
                if (lvt4 == null) {
                    if (this.field_13544.size() >= 256 && !this.method_12343()) {
                        return class_2871.TEXTURE_BANNER_BASE;
                    }

                    List<String> list3 = Lists.newArrayList();

                    for (BannerPattern bannerPattern : list) {
                        list3.add(this.field_13546 + bannerPattern.getName() + ".png");
                    }

                    lvt4 = new class_2871.class_2472();
                    lvt4.field_11013 = new Identifier(string);
                    MinecraftClient.getInstance().getTextureManager().loadTexture(lvt4.field_11013, new ColorMaskTexture(this.field_13545, list3, list2));
                    this.field_13544.put(string, lvt4);
                }

                lvt4.field_11012 = Util.method_20227();
                return lvt4.field_11013;
            } else {
                return class_4276.method_19455();
            }
        }

        private boolean method_12343() {
            long l = Util.method_20227();
            Iterator<String> iterator = this.field_13544.keySet().iterator();

            while (iterator.hasNext()) {
                String string = iterator.next();
                class_2871.class_2472 lvt5 = this.field_13544.get(string);
                if (l - lvt5.field_11012 > 5000L) {
                    MinecraftClient.getInstance().getTextureManager().close(lvt5.field_11013);
                    iterator.remove();
                    return true;
                }
            }

            return this.field_13544.size() < 256;
        }
    }
}

