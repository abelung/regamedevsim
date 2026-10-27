package ikar.android.textinput;

import android.app.AlertDialog;
import android.text.InputFilter;
import android.widget.EditText;
import java.util.Vector;
import kui.IApplication;

final class TextInputWidgetShowRunnable implements Runnable {

    final TextInputWidgetController controller;

    TextInputWidgetShowRunnable(TextInputWidgetController controller) {
        this.controller = controller;
    }

    @Override
    public final void run() {
        IApplication app = IApplication.getInstance();
        TextInputWidgetController ctrl = this.controller;
        ctrl.platformEditText = new EditText(app);
        ctrl.platformEditText.setText(ctrl.editField.editText);
        Vector vector = new Vector();
        if (ctrl.editField.inputKind == 0) {
            ctrl.platformEditText.setInputType(2);
        }
        if (ctrl.editField.inputKind == 1) {
            ctrl.platformEditText.setInputType(32);
            vector.addElement(new AlphanumericInputFilter());
        }
        if (ctrl.editField.inputKind != 2 && ctrl.editField.maxLengthFilter > 0) {
            vector.addElement(new InputFilter.LengthFilter(ctrl.editField.maxLengthFilter));
        }
        if (vector.size() > 0) {
            InputFilter[] inputFilterArr = new InputFilter[vector.size()];
            for (int i = 0; i < inputFilterArr.length; i++) {
                inputFilterArr[i] = (InputFilter) vector.elementAt(i);
            }
            ctrl.platformEditText.setFilters(inputFilterArr);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(app);
        builder.setTitle(ctrl.dialogTitle.titleText);
        builder.setView(ctrl.platformEditText);
        builder.setPositiveButton(ctrl.positiveSoftkey.softkeyLabel, new TextInputWidgetPositiveListener(this));
        builder.setNegativeButton(ctrl.negativeSoftkey.softkeyLabel, new TextInputWidgetNegativeListener(this));
        builder.setOnCancelListener(new TextInputWidgetCancelListener(this));
        builder.setOnKeyListener(new TextInputWidgetKeyListener(this));
        builder.show();
    }
}
