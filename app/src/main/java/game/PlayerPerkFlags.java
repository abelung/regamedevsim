package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Per-project dev milestone / random-event flags (20 ints in fixed save order).
 * Game code uses named fields; layout is encapsulated in {@link #readFrom}/{@link #writeTo}.
 */
public final class PlayerPerkFlags {

    public static final int FOCUS_STAT_DISABLED = -1;
    public int fanParade;

    public int reserved1;

    public int salesAward40;

    public int themeAward80;

    public int devBurnout;

    public int sequelFanMatch60;

    public int highStatUnlock;

    public int devCutsceneA;

    public int devCutsceneB;

    public int focusStat;

    public int reserved10;
    public int reserved11;
    public int reserved12;
    public int reserved13;
    public int reserved14;
    public int reserved15;
    public int reserved16;
    public int reserved17;
    public int reserved18;
    public int reserved19;

    public void clearAll() {
        fanParade = 0;
        reserved1 = 0;
        salesAward40 = 0;
        themeAward80 = 0;
        devBurnout = 0;
        sequelFanMatch60 = 0;
        highStatUnlock = 0;
        devCutsceneA = 0;
        devCutsceneB = 0;
        focusStat = 0;
        reserved10 = 0;
        reserved11 = 0;
        reserved12 = 0;
        reserved13 = 0;
        reserved14 = 0;
        reserved15 = 0;
        reserved16 = 0;
        reserved17 = 0;
        reserved18 = 0;
        reserved19 = 0;
    }

    public void readFrom(DataInputStream in) throws IOException {
        fanParade = in.readInt();
        reserved1 = in.readInt();
        salesAward40 = in.readInt();
        themeAward80 = in.readInt();
        devBurnout = in.readInt();
        sequelFanMatch60 = in.readInt();
        highStatUnlock = in.readInt();
        devCutsceneA = in.readInt();
        devCutsceneB = in.readInt();
        focusStat = in.readInt();
        reserved10 = in.readInt();
        reserved11 = in.readInt();
        reserved12 = in.readInt();
        reserved13 = in.readInt();
        reserved14 = in.readInt();
        reserved15 = in.readInt();
        reserved16 = in.readInt();
        reserved17 = in.readInt();
        reserved18 = in.readInt();
        reserved19 = in.readInt();
    }

    public void writeTo(DataOutputStream out) throws IOException {
        out.writeInt(fanParade);
        out.writeInt(reserved1);
        out.writeInt(salesAward40);
        out.writeInt(themeAward80);
        out.writeInt(devBurnout);
        out.writeInt(sequelFanMatch60);
        out.writeInt(highStatUnlock);
        out.writeInt(devCutsceneA);
        out.writeInt(devCutsceneB);
        out.writeInt(focusStat);
        out.writeInt(reserved10);
        out.writeInt(reserved11);
        out.writeInt(reserved12);
        out.writeInt(reserved13);
        out.writeInt(reserved14);
        out.writeInt(reserved15);
        out.writeInt(reserved16);
        out.writeInt(reserved17);
        out.writeInt(reserved18);
        out.writeInt(reserved19);
    }
}
