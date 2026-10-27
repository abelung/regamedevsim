package uilayer;

/**
 * Script form-field access for UI widgets ({@code GameDataArchive} grid cells).
 * Implemented by {@link ikar.android.scene.IkarScene} subclasses.
 */
public interface ScriptFormFieldBridge {
    int readScriptFormField(int fieldMask, int subFieldIndex);

    void writeScriptFormField(int fieldMask, int value);
}
