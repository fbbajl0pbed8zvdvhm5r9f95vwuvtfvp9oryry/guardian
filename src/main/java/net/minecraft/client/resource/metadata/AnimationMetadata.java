package net.minecraft.client.resource.metadata;

import com.google.common.base.Splitter;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationMetadata {
    private static final Splitter COMMA_SPLITTER = Splitter.on(',').omitEmptyStrings();
    private List frames = new ArrayList();

    public AnimationMetadata deserialize(InputStream var1) {
        BufferedReader var2 = new BufferedReader(new InputStreamReader(var1));

        String var3;
        while ((var3 = var2.readLine()) != null) {
            var3 = var3.trim();

            for (String var5 : COMMA_SPLITTER.split(var3)) {
                int var7 = var5.indexOf(42);
                AnimationMetadata__AnimationFrame var6;
                if (var7 > 0) {
                    int var8 = Integer.valueOf(var5.substring(0, var7));
                    int var9 = Integer.valueOf(var5.substring(var7 + 1));
                    var6 = new AnimationMetadata__AnimationFrame(var8, var9, null);
                } else {
                    var6 = new AnimationMetadata__AnimationFrame(Integer.valueOf(var5), 1, null);
                }

                if (AnimationMetadata__AnimationFrame.m_79621267(var6) < 0) {
                    throw new RuntimeException("Invalid negative frame-index");
                }

                if (AnimationMetadata__AnimationFrame.m_09793240(var6) <= 0) {
                    throw new RuntimeException("Invalid non-positive frame-time");
                }

                this.frames.add(var6);
            }
        }

        return this;
    }

    public int getFrameCount() {
        return this.frames.size();
    }

    public int getFrameTime(int var1) {
        return AnimationMetadata__AnimationFrame.m_09793240((AnimationMetadata__AnimationFrame)this.frames.get(var1));
    }

    public int getFrameIndex(int var1) {
        return AnimationMetadata__AnimationFrame.m_79621267((AnimationMetadata__AnimationFrame)this.frames.get(var1));
    }
}

