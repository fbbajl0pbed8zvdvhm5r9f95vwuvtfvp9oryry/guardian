package net.minecraft.client.resource;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@Environment(EnvType.CLIENT)
public class ResourceDownloader extends Thread {
    public File resourcesDir;
    private Minecraft minecraft;
    private boolean stopped = false;

    public ResourceDownloader(File var1, Minecraft var2) {
        this.minecraft = var2;
        this.setName("Resource download thread");
        this.setDaemon(true);
        this.resourcesDir = new File(var1, "resources/");
        if (!this.resourcesDir.exists() && !this.resourcesDir.mkdirs()) {
            throw new RuntimeException("The working directory could not be created: " + this.resourcesDir);
        }
    }

    @Override
    public void run() {
        try {
            URL var1 = new URL("http://s3.amazonaws.com/MinecraftResources/");
            DocumentBuilderFactory var2 = DocumentBuilderFactory.newInstance();
            DocumentBuilder var3 = var2.newDocumentBuilder();
            Document var4 = var3.parse(var1.openStream());
            NodeList var5 = var4.getElementsByTagName("Contents");

            for (int var6 = 0; var6 < 2; var6++) {
                for (int var7 = 0; var7 < var5.getLength(); var7++) {
                    Node var8 = var5.item(var7);
                    if (var8.getNodeType() == 1) {
                        Element var9 = (Element)var8;
                        String var10 = var9.getElementsByTagName("Key").item(0).getChildNodes().item(0).getNodeValue();
                        long var11 = Long.parseLong(var9.getElementsByTagName("Size").item(0).getChildNodes().item(0).getNodeValue());
                        if (var11 > 0L) {
                            this.download(var1, var10, var11, var6);
                            if (this.stopped) {
                                return;
                            }
                        }
                    }
                }
            }
        } catch (Exception var13) {
            this.loadResources(this.resourcesDir, "");
            var13.printStackTrace();
        }
    }

    public void forceReload() {
        this.loadResources(this.resourcesDir, "");
    }

    private void loadResources(File var1, String var2) {
        File[] var3 = var1.listFiles();

        for (int var4 = 0; var4 < var3.length; var4++) {
            if (var3[var4].isDirectory()) {
                this.loadResources(var3[var4], var2 + var3[var4].getName() + "/");
            } else {
                try {
                    this.minecraft.loadResource(var2 + var3[var4].getName(), var3[var4]);
                } catch (Exception var6) {
                    this.minecraft.getLogger().warning("Failed to add " + var2 + var3[var4].getName() + " in resources");
                }
            }
        }
    }

    private void download(URL var1, String var2, long var3, int var5) {
        try {
            int var6 = var2.indexOf("/");
            String var7 = var2.substring(0, var6);
            if (var7.equalsIgnoreCase("sound3")) {
                if (var5 != 0) {
                    return;
                }
            } else if (var5 != 1) {
                return;
            }

            File var8 = new File(this.resourcesDir, var2);
            if (!var8.exists() || var8.length() != var3) {
                var8.getParentFile().mkdirs();
                String var9 = var2.replaceAll(" ", "%20");
                this.download(new URL(var1, var9), var8, var3);
                if (this.stopped) {
                    return;
                }
            }

            this.minecraft.loadResource(var2, var8);
        } catch (Exception var10) {
            var10.printStackTrace();
        }
    }

    private void download(URL var1, File var2, long var3) {
        byte[] var5 = new byte[4096];
        DataInputStream var6 = new DataInputStream(var1.openStream());
        DataOutputStream var7 = new DataOutputStream(new FileOutputStream(var2));
        int var8 = 0;

        while ((var8 = var6.read(var5)) >= 0) {
            var7.write(var5, 0, var8);
            if (this.stopped) {
                return;
            }
        }

        var6.close();
        var7.close();
    }

    public void shutdown() {
        this.stopped = true;
    }
}

