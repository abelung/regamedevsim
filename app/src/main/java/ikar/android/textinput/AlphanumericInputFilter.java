package ikar.android.textinput;

import android.text.InputFilter;
import android.text.Spanned;

final class AlphanumericInputFilter implements InputFilter {

    @Override
    public final CharSequence filter(
            CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
        return source.toString().matches("^[0-9a-zA-Z@\\.\\_\\-]+$") ? source : "";
    }
}
