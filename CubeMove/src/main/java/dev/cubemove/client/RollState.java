package dev.cubemove.client;

/** Состояние переката одного игрока на клиенте. */
public class RollState {
    public final float dirYaw;
    public int tick;

    public RollState(float dirYaw) {
        this.dirYaw = dirYaw;
    }
}
