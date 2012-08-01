package net.minecraft.network;

class ShutdownThread extends Thread {
    ShutdownThread(OutboundConnection var1) {
        this.field_2342 = var1;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(5000L);
            if (OutboundConnection.getReadThread(this.field_2342).isAlive()) {
                try {
                    OutboundConnection.getReadThread(this.field_2342).stop();
                } catch (Throwable var3) {
                }
            }

            if (OutboundConnection.getWriteThread(this.field_2342).isAlive()) {
                try {
                    OutboundConnection.getWriteThread(this.field_2342).stop();
                } catch (Throwable var2) {
                }
            }
        } catch (InterruptedException var4) {
            var4.printStackTrace();
        }
    }
}

