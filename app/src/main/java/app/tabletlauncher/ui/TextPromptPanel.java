package app.tabletlauncher.ui;

import android.app.Activity;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Small rounded panel prompting for a single line of text (folder rename/create). */
public final class TextPromptPanel extends PanelDialog {
    public interface OnSubmit {
        void onSubmit(String text);
    }

    public TextPromptPanel(Activity activity, String title, String initial, String hint,
                           int maxLength, OnSubmit submit) {
        super(activity, 420, 0.7f);
        int pad = Ui.dp(activity, 22);
        TextView titleView = Ui.semibold(activity, title, 20f, Ui.textPrimary(activity));
        titleView.setPadding(pad, Ui.dp(activity, 20), pad, Ui.dp(activity, 12));
        body.addView(titleView);

        EditText input = new EditText(activity);
        input.setText(initial == null ? "" : initial);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setTextSize(17f);
        input.setTextColor(Ui.textPrimary(activity));
        input.setHintTextColor(Ui.textSecondary(activity));
        input.setBackground(Ui.roundedStroke(Ui.fieldColor(activity), Ui.dp(activity, 14),
                Math.max(1, Ui.dp(activity, 0.8f)), Ui.cardBorder(activity)));
        input.setPadding(Ui.dp(activity, 14), Ui.dp(activity, 12), Ui.dp(activity, 14), Ui.dp(activity, 12));
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Math.max(1, maxLength))});
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setSelectAllOnFocus(true);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(activity, 50));
        inputParams.setMargins(pad, 0, pad, 0);
        body.addView(input, inputParams);

        TextView error = Ui.text(activity, "Enter a name.", 13f, Ui.destructive(activity));
        error.setPadding(pad, Ui.dp(activity, 6), pad, 0);
        error.setVisibility(View.GONE);
        body.addView(error);

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(0, Ui.dp(activity, 12), Ui.dp(activity, 14), Ui.dp(activity, 14));
        TextView cancel = PanelUi.pillButton(activity, "Cancel", false);
        cancel.setOnClickListener(v -> dismiss());
        buttons.addView(cancel);
        TextView save = PanelUi.pillButton(activity, "Save", true);
        save.setOnClickListener(v -> submit(input, error, submit));
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        saveParams.leftMargin = Ui.dp(activity, 10);
        buttons.addView(save, saveParams);
        body.addView(buttons);

        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit(input, error, submit);
                return true;
            }
            return false;
        });
    }

    private void submit(EditText input, TextView error, OnSubmit callback) {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) {
            error.setVisibility(View.VISIBLE);
            input.requestFocus();
            return;
        }
        dismissImmediately();
        callback.onSubmit(text);
    }
}
