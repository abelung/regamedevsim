package ikar.android.scene;

import uilayer.ScriptFormFieldBridge;
import kui.IkarCanvas;
import kui.IkarSurfaceView;

public abstract class IkarScene implements ScriptFormFieldBridge {

    protected int sceneKindId;

    protected String pendingSoftkeyLeft = "";

    protected String pendingSoftkeyRight = "";

    protected int sceneLifecycleState;

    protected IkarSceneRunner sceneStackRunner;

    protected int sceneTickFrameCount;

    public IkarScene(int sceneKindId) {
        this.sceneKindId = sceneKindId;
    }

    public abstract void renderScene(IkarCanvas canvas);

    public abstract boolean initScene();

    public final boolean replaceWithScene(IkarScene replacementScene) {
        if (this.sceneStackRunner == null) {
            return true;
        }
        this.sceneStackRunner.replaceScene(this, replacementScene);
        return true;
    }

    public abstract boolean tickScene();

    public abstract boolean destroyScene();

    public final void setSoftkeyLabels(String leftLabel, String rightLabel) {
        boolean sceneActive;
        if (this.sceneStackRunner == null) {
            sceneActive = false;
        } else {
            sceneActive = IkarSceneRunner.isSceneActive(this);
        }
        if (sceneActive) {
            this.pendingSoftkeyLeft = leftLabel;
            this.pendingSoftkeyRight = rightLabel;
            IkarSurfaceView.getInstance().setSoftkeyLabels(leftLabel, rightLabel);
        }
    }

    public final boolean popSelfFromStack() {
        if (this.sceneStackRunner == null) {
            return true;
        }
        this.sceneStackRunner.popScene(this);
        return true;
    }

    public final int getSceneKindId() {
        return this.sceneKindId;
    }

    public enum SceneKind {
        BOOT_LOAD(0),
        TITLE_OFFICE(1),
        GAME_SIMULATION(2),
        SAVE_UPLOAD(3),
        GAME_SCREEN(4),
        UNKNOWN(-1);

        public final int id;

        SceneKind(int id) {
            this.id = id;
        }

        public static SceneKind fromId(int id) {
            for (SceneKind kind : values()) {
                if (kind.id == id) {
                    return kind;
                }
            }
            return UNKNOWN;
        }
    }
}
