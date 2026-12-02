package com.cubeglider.proxy;

public class CommonProxy {
    public void preInit() {
    }

    public void init() {
    }

    /** Called on the network thread (client only). */
    public void handleGlideState(int entityId, boolean gliding) {
    }

    /** Called on the network thread (client only). */
    public void handleStamina(float stamina) {
    }
}
