package gameui;

import uilayer.UiLayer;
import uilayer.UiWidget;
import ikar.android.util.ObjectList;

/** h}. */
public final class UiEffectRuntime {

    protected static UiEffectRuntime instance;

    public ObjectList<ButtonRippleEffect> activeEffects = new ObjectList<>();

    private ObjectList<ButtonRippleEffect> effectPool = new ObjectList<>();

    private UiEffectRuntime() {
    }

    public static UiEffectRuntime getInstance() {
        if (instance != null) {
            return instance;
        }
        UiEffectRuntime effectRuntime = new UiEffectRuntime();
        instance = effectRuntime;
        return effectRuntime;
    }

    public final ButtonRippleEffect spawnButtonRipple(UiLayer ownerUiLayer, float rippleOriginX, float rippleOriginY, UiWidget hitWidget, Object animPayload) {
        ButtonRippleEffect ripple = null;
        for (int poolIndex = 0; poolIndex < this.effectPool.size; poolIndex++) {
            ripple = this.effectPool.getAt(poolIndex);
            if (!this.activeEffects.contains(ripple)) {
                break;
            }
            ripple = null;
        }
        if (ripple == null) {
            ripple = new ButtonRippleEffect();
            this.effectPool.add(ripple);
        }
        ripple.initButtonRipple(ownerUiLayer, rippleOriginX, rippleOriginY, hitWidget, animPayload);
        this.activeEffects.add(ripple);
        return ripple;
    }

    public final void clearEffectsForLayer(UiLayer uiLayer) {
        for (int effectIndex = this.activeEffects.size - 1; effectIndex >= 0; effectIndex--) {
            if (this.activeEffects.getAt(effectIndex).ownerUiLayer == uiLayer) {
                this.activeEffects.removeAt(effectIndex);
            }
        }
    }
}
