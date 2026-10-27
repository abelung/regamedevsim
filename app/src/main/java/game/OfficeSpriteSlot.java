package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** One office sprite pool slot (128 slots). Save field order is fixed. */
public final class OfficeSpriteSlot {

    public int screenX;
    public int screenY;
    public int srcX;
    public int srcY;
    public int width;
    public int height;
    public int walkOffsetX;
    public int walkOffsetY;
    public int flipFlag;
    public int inUse;
    public int faceVisible;
    public int imageId;
    public int bodyFrameIndex;
    public int staffIndex;

    public void readSavePayload(DataInputStream in, int[] depthSortOrder, int slotIndex) throws IOException {
        screenX = in.readInt();
        screenY = in.readInt();
        srcX = in.readInt();
        srcY = in.readInt();
        width = in.readInt();
        height = in.readInt();
        walkOffsetX = in.readInt();
        walkOffsetY = in.readInt();
        flipFlag = in.readInt();
        inUse = in.readInt();
        faceVisible = in.readInt();
        depthSortOrder[slotIndex] = in.readInt();
        imageId = in.readInt();
        bodyFrameIndex = in.readInt();
        staffIndex = in.readInt();
    }

    public void writeSavePayload(DataOutputStream out, int depthSortOrder) throws IOException {
        out.writeInt(screenX);
        out.writeInt(screenY);
        out.writeInt(srcX);
        out.writeInt(srcY);
        out.writeInt(width);
        out.writeInt(height);
        out.writeInt(walkOffsetX);
        out.writeInt(walkOffsetY);
        out.writeInt(flipFlag);
        out.writeInt(inUse);
        out.writeInt(faceVisible);
        out.writeInt(depthSortOrder);
        out.writeInt(imageId);
        out.writeInt(bodyFrameIndex);
        out.writeInt(staffIndex);
    }
}
