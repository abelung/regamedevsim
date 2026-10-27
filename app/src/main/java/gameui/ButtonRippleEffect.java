package gameui;

import uilayer.UiLayer;
import uilayer.UiWidget;

/** g}. */
public final class ButtonRippleEffect {

    public UiLayer ownerUiLayer;

    public float posX;

    public float posY;

    public float velocityX;

    public float velocityY;

    public float gravity;

    public float friction;

    public long startTimeMs;

    public long componentId;

    public int animKind;

    public Object animPayload;

    protected long lastTickMs;

    public final void initButtonRipple(UiLayer ownerUiLayer, float rippleOriginX, float rippleOriginY, UiWidget hitWidget, Object animPayload) {
        this.ownerUiLayer = ownerUiLayer;
        this.animKind = 0;
        this.posX = rippleOriginX;
        this.posY = rippleOriginY;
        long nowMs = System.currentTimeMillis();
        this.lastTickMs = nowMs;
        this.startTimeMs = nowMs;
        this.animPayload = animPayload;
        this.componentId = 0L;
        if (hitWidget != null) {
            this.componentId = hitWidget.packKindAndCellIndex();
        }
        this.velocityY = 0.0f;
        this.velocityX = 0.0f;
        this.friction = 0.0f;
        this.gravity = 0.0f;
    }

    public final boolean tickRippleAnim() {
        if (((int) (System.currentTimeMillis() - this.startTimeMs)) / 50 >= 8) {
            return true;
        }
        double prevVelocityX = this.velocityX;
        double prevVelocityY = this.velocityY;
        double deltaSeconds = (System.currentTimeMillis() - this.lastTickMs) / 1000.0d;
        this.posX = (float) (this.posX + (this.velocityX * deltaSeconds));
        this.posY = (float) (this.posY + (this.velocityY * deltaSeconds));
        this.velocityX = (float) (this.velocityX + (this.gravity * deltaSeconds));
        this.velocityY = (float) ((deltaSeconds * this.friction) + this.velocityY);
        if ((prevVelocityX >= 0.0d && this.velocityX < 0.0f) || (this.velocityX >= 0.0f && prevVelocityX < 0.0d)) {
            this.velocityX = 0.0f;
        }
        if ((prevVelocityY >= 0.0d && this.velocityY < 0.0f) || (this.velocityY >= 0.0f && prevVelocityY < 0.0d)) {
            this.velocityY = 0.0f;
        }
        this.lastTickMs = System.currentTimeMillis();
        return false;
    }
}
