package net.minecraft.client.render.model.json;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_801$class_802;
import net.minecraft.class_801$class_803;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ItemModelGenerator {
    public static final List<String> LAYERS = Lists.newArrayList("layer0", "layer1", "layer2", "layer3", "layer4");

    public JsonUnbakedModel create(Function<Identifier, Sprite> textureGetter, JsonUnbakedModel blockModel) {
        Map<String, String> map = Maps.newHashMap();
        List<ModelElement> list = Lists.newArrayList();

        for (int i = 0; i < LAYERS.size(); i++) {
            String string = LAYERS.get(i);
            if (!blockModel.textureExists(string)) {
                break;
            }

            String string2 = blockModel.resolveTexture(string);
            map.put(string, string2);
            Sprite sprite = textureGetter.apply(new Identifier(string2));
            list.addAll(this.method_3480(i, string, sprite));
        }

        map.put("particle", blockModel.textureExists("particle") ? blockModel.resolveTexture("particle") : map.get("layer0"));
        JsonUnbakedModel jsonUnbakedModel = new JsonUnbakedModel(null, list, map, false, false, blockModel.getTransformations(), blockModel.getOverrides());
        jsonUnbakedModel.id = blockModel.id;
        return jsonUnbakedModel;
    }

    private List<ModelElement> method_3480(int i, String string, Sprite sprite) {
        Map<Direction, ModelElementFace> map = Maps.newHashMap();
        map.put(Direction.SOUTH, new ModelElementFace(null, i, string, new ModelElementTexture(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0)));
        map.put(Direction.NORTH, new ModelElementFace(null, i, string, new ModelElementTexture(new float[]{16.0F, 0.0F, 0.0F, 16.0F}, 0)));
        List<ModelElement> list = Lists.newArrayList();
        list.add(new ModelElement(new Vector3f(0.0F, 0.0F, 7.5F), new Vector3f(16.0F, 16.0F, 8.5F), map, null, true));
        list.addAll(this.method_3481(sprite, string, i));
        return list;
    }

    private List<ModelElement> method_3481(Sprite sprite, String string, int i) {
        float f = sprite.getWidth();
        float g = sprite.getHeight();
        List<ModelElement> list = Lists.newArrayList();

        for (class_801$class_802 lvt8 : this.method_3478(sprite)) {
            float h = 0.0F;
            float j = 0.0F;
            float k = 0.0F;
            float l = 0.0F;
            float m = 0.0F;
            float n = 0.0F;
            float o = 0.0F;
            float p = 0.0F;
            float q = 16.0F / f;
            float r = 16.0F / g;
            float s = lvt8.method_3487();
            float t = lvt8.method_3485();
            float u = lvt8.method_3486();
            class_801$class_803 enum_ = lvt8.method_3484();
            switch (enum_) {
                case field_4281:
                    m = s;
                    h = s;
                    k = n = t + 1.0F;
                    o = u;
                    j = u;
                    l = u;
                    p = u + 1.0F;
                    break;
                case field_4277:
                    o = u;
                    p = u + 1.0F;
                    m = s;
                    h = s;
                    k = n = t + 1.0F;
                    j = u + 1.0F;
                    l = u + 1.0F;
                    break;
                case field_4278:
                    m = u;
                    h = u;
                    k = u;
                    n = u + 1.0F;
                    p = s;
                    j = s;
                    l = o = t + 1.0F;
                    break;
                case field_4283:
                    m = u;
                    n = u + 1.0F;
                    h = u + 1.0F;
                    k = u + 1.0F;
                    p = s;
                    j = s;
                    l = o = t + 1.0F;
            }

            h *= q;
            k *= q;
            j *= r;
            l *= r;
            j = 16.0F - j;
            l = 16.0F - l;
            m *= q;
            n *= q;
            o *= r;
            p *= r;
            Map<Direction, ModelElementFace> map = Maps.newHashMap();
            map.put(enum_.method_3488(), new ModelElementFace(null, i, string, new ModelElementTexture(new float[]{m, o, n, p}, 0)));
            switch (enum_) {
                case field_4281:
                    list.add(new ModelElement(new Vector3f(h, j, 7.5F), new Vector3f(k, j, 8.5F), map, null, true));
                    break;
                case field_4277:
                    list.add(new ModelElement(new Vector3f(h, l, 7.5F), new Vector3f(k, l, 8.5F), map, null, true));
                    break;
                case field_4278:
                    list.add(new ModelElement(new Vector3f(h, j, 7.5F), new Vector3f(h, l, 8.5F), map, null, true));
                    break;
                case field_4283:
                    list.add(new ModelElement(new Vector3f(k, j, 7.5F), new Vector3f(k, l, 8.5F), map, null, true));
            }
        }

        return list;
    }

    private List<class_801$class_802> method_3478(Sprite sprite) {
        int i = sprite.getWidth();
        int j = sprite.getHeight();
        List<class_801$class_802> list = Lists.newArrayList();

        for (int k = 0; k < sprite.getFrameCount(); k++) {
            for (int l = 0; l < j; l++) {
                for (int m = 0; m < i; m++) {
                    boolean bl = !this.method_3477(sprite, k, m, l, i, j);
                    this.method_3476(class_801$class_803.field_4281, list, sprite, k, m, l, i, j, bl);
                    this.method_3476(class_801$class_803.field_4277, list, sprite, k, m, l, i, j, bl);
                    this.method_3476(class_801$class_803.field_4278, list, sprite, k, m, l, i, j, bl);
                    this.method_3476(class_801$class_803.field_4283, list, sprite, k, m, l, i, j, bl);
                }
            }
        }

        return list;
    }

    private void method_3476(class_801$class_803 enum_, List<class_801$class_802> list, Sprite sprite, int i, int j, int k, int l, int m, boolean bl) {
        boolean bl2 = this.method_3477(sprite, i, j + enum_.method_3490(), k + enum_.method_3489(), l, m) && bl;
        if (bl2) {
            this.method_3482(list, enum_, j, k);
        }
    }

    private void method_3482(List<class_801$class_802> list, class_801$class_803 enum_, int i, int j) {
        class_801$class_802 lvt5 = null;

        for (class_801$class_802 lvt7 : list) {
            if (lvt7.method_3484() == enum_) {
                int k = class_801$class_803.method_3492(enum_) ? j : i;
                if (lvt7.method_3486() == k) {
                    lvt5 = lvt7;
                    break;
                }
            }
        }

        int l = class_801$class_803.method_3492(enum_) ? j : i;
        int m = class_801$class_803.method_3492(enum_) ? i : j;
        if (lvt5 == null) {
            list.add(new class_801$class_802(enum_, m, l));
        } else {
            lvt5.method_3483(m);
        }
    }

    private boolean method_3477(Sprite sprite, int i, int j, int k, int l, int m) {
        return j >= 0 && k >= 0 && j < l && k < m ? sprite.isPixelTransparent(i, j, k) : true;
    }
}

