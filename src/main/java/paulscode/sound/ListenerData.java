package paulscode.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ListenerData {
    public Vector3D position;
    public Vector3D lookAt;
    public Vector3D field_4099;
    public Vector3D velocity;
    public float angle = 0.0F;

    public ListenerData() {
        this.position = new Vector3D(0.0F, 0.0F, 0.0F);
        this.lookAt = new Vector3D(0.0F, 0.0F, -1.0F);
        this.field_4099 = new Vector3D(0.0F, 1.0F, 0.0F);
        this.velocity = new Vector3D(0.0F, 0.0F, 0.0F);
        this.angle = 0.0F;
    }

    public ListenerData(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10) {
        this.position = new Vector3D(var1, var2, var3);
        this.lookAt = new Vector3D(var4, var5, var6);
        this.field_4099 = new Vector3D(var7, var8, var9);
        this.velocity = new Vector3D(0.0F, 0.0F, 0.0F);
        this.angle = var10;
    }

    public ListenerData(Vector3D var1, Vector3D var2, Vector3D var3, float var4) {
        this.position = var1.clone();
        this.lookAt = var2.clone();
        this.field_4099 = var3.clone();
        this.velocity = new Vector3D(0.0F, 0.0F, 0.0F);
        this.angle = var4;
    }

    public void setData(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10) {
        this.position.field_4100 = var1;
        this.position.field_4101 = var2;
        this.position.field_4102 = var3;
        this.lookAt.field_4100 = var4;
        this.lookAt.field_4101 = var5;
        this.lookAt.field_4102 = var6;
        this.field_4099.field_4100 = var7;
        this.field_4099.field_4101 = var8;
        this.field_4099.field_4102 = var9;
        this.angle = var10;
    }

    public void setData(Vector3D var1, Vector3D var2, Vector3D var3, float var4) {
        this.position.field_4100 = var1.field_4100;
        this.position.field_4101 = var1.field_4101;
        this.position.field_4102 = var1.field_4102;
        this.lookAt.field_4100 = var2.field_4100;
        this.lookAt.field_4101 = var2.field_4101;
        this.lookAt.field_4102 = var2.field_4102;
        this.field_4099.field_4100 = var3.field_4100;
        this.field_4099.field_4101 = var3.field_4101;
        this.field_4099.field_4102 = var3.field_4102;
        this.angle = var4;
    }

    public void setData(ListenerData var1) {
        this.position.field_4100 = var1.position.field_4100;
        this.position.field_4101 = var1.position.field_4101;
        this.position.field_4102 = var1.position.field_4102;
        this.lookAt.field_4100 = var1.lookAt.field_4100;
        this.lookAt.field_4101 = var1.lookAt.field_4101;
        this.lookAt.field_4102 = var1.lookAt.field_4102;
        this.field_4099.field_4100 = var1.field_4099.field_4100;
        this.field_4099.field_4101 = var1.field_4099.field_4101;
        this.field_4099.field_4102 = var1.field_4099.field_4102;
        this.angle = var1.angle;
    }

    public void setPosition(float var1, float var2, float var3) {
        this.position.field_4100 = var1;
        this.position.field_4101 = var2;
        this.position.field_4102 = var3;
    }

    public void setPosition(Vector3D var1) {
        this.position.field_4100 = var1.field_4100;
        this.position.field_4101 = var1.field_4101;
        this.position.field_4102 = var1.field_4102;
    }

    public void setOrientation(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.lookAt.field_4100 = var1;
        this.lookAt.field_4101 = var2;
        this.lookAt.field_4102 = var3;
        this.field_4099.field_4100 = var4;
        this.field_4099.field_4101 = var5;
        this.field_4099.field_4102 = var6;
    }

    public void setOrientation(Vector3D var1, Vector3D var2) {
        this.lookAt.field_4100 = var1.field_4100;
        this.lookAt.field_4101 = var1.field_4101;
        this.lookAt.field_4102 = var1.field_4102;
        this.field_4099.field_4100 = var2.field_4100;
        this.field_4099.field_4101 = var2.field_4101;
        this.field_4099.field_4102 = var2.field_4102;
    }

    public void setVelocity(Vector3D var1) {
        this.velocity.field_4100 = var1.field_4100;
        this.velocity.field_4101 = var1.field_4101;
        this.velocity.field_4102 = var1.field_4102;
    }

    public void setVelocity(float var1, float var2, float var3) {
        this.velocity.field_4100 = var1;
        this.velocity.field_4101 = var2;
        this.velocity.field_4102 = var3;
    }

    public void setAngle(float var1) {
        this.angle = var1;
        this.lookAt.field_4100 = -1.0F * (float)Math.sin(this.angle);
        this.lookAt.field_4102 = -1.0F * (float)Math.cos(this.angle);
    }
}

