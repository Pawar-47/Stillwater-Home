package app.tabletlauncher.ui;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Floating folder editor: launch, rename, add, remove, ungroup and drag-reorder. */
public final class FolderPanel extends PanelDialog {
    private final UiHost host;
    private final String folderId;
    private boolean editMode;
    private boolean closed;

    public FolderPanel(Activity activity, UiHost host, String folderId) {
        super(activity, 560, 0.86f);
        this.host = host;
        this.folderId = folderId;
        rebuild();
    }

    public String folderId() {
        return folderId;
    }

    public void rebuild() {
        List<String> children = host.folderChildren(folderId);
        String title = host.folderTitle(folderId);
        if (title == null || children == null || children.isEmpty() || closed) {
            if (isShowing()) {
                dismiss();
            }
            return;
        }
        List<String> installed = new ArrayList<>();
        for (String key : children) {
            if (host.app(key) != null) {
                installed.add(key);
            }
        }
        if (installed.isEmpty()) {
            if (isShowing()) {
                dismiss();
            }
            return;
        }
        body.removeAllViews();
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(Ui.dp(activity, 22), Ui.dp(activity, 18), Ui.dp(activity, 16), Ui.dp(activity, 8));
        TextView titleView = Ui.semibold(activity, title, 22f, Ui.textPrimary(activity));
        titleView.setMaxLines(1);
        titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(titleView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView editButton = PanelUi.pillButton(activity, editMode ? "Done" : "Edit", true);
        editButton.setOnClickListener(v -> {
            editMode = !editMode;
            rebuild();
        });
        header.addView(editButton);
        body.addView(header);

        LinearLayout toolbar = new LinearLayout(activity);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(Ui.dp(activity, 16), 0, Ui.dp(activity, 16), Ui.dp(activity, 8));
        TextView rename = PanelUi.pillButton(activity, "Rename", false);
        rename.setOnClickListener(v -> renameFolder());
        toolbar.addView(rename);
        TextView add = PanelUi.pillButton(activity, "Add apps", false);
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        addParams.leftMargin = Ui.dp(activity, 8);
        toolbar.addView(add, addParams);
        add.setOnClickListener(v -> {
            dismissImmediately();
            host.pickAppsForFolder(folderId);
        });
        TextView ungroup = PanelUi.pillButton(activity, "Ungroup", false);
        LinearLayout.LayoutParams ungroupParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ungroupParams.leftMargin = Ui.dp(activity, 8);
        toolbar.addView(ungroup, ungroupParams);
        ungroup.setOnClickListener(v -> {
            host.ungroupFolder(folderId);
            closed = true;
            dismissImmediately();
        });
        body.addView(toolbar);

        if (editMode) {
            TextView hint = Ui.text(activity, "Tap an app to move it back to Home. Drag to reorder.", 13f,
                    Ui.textSecondary(activity));
            hint.setPadding(Ui.dp(activity, 22), 0, Ui.dp(activity, 22), Ui.dp(activity, 8));
            body.addView(hint);
        } else {
            TextView hint = Ui.text(activity, "Hold and drag to reorder. Long-press after holding for options.", 12.5f,
                    Ui.textSecondary(activity));
            hint.setPadding(Ui.dp(activity, 22), 0, Ui.dp(activity, 22), Ui.dp(activity, 8));
            body.addView(hint);
        }
        body.addView(PanelUi.divider(activity));

        ScrollView scroll = new ScrollView(activity) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int max = Math.round(getResources().getDisplayMetrics().heightPixels * 0.50f);
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setPadding(Ui.dp(activity, 8), Ui.dp(activity, 8), Ui.dp(activity, 8), Ui.dp(activity, 10));
        FolderGridView grid = new FolderGridView(activity, host, folderId, installed, editMode, this::refreshAfterEdit);
        scroll.addView(grid, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        body.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        if (isShowing()) {
            refreshPanelLayout();
        }
    }

    private void renameFolder() {
        String title = host.folderTitle(folderId);
        new TextPromptPanel(activity, "Rename folder", title == null ? "" : title, "Folder name",
                40, text -> {
            host.renameFolder(folderId, text);
            rebuild();
        }).show();
    }

    private void refreshAfterEdit() {
        if (closed) {
            return;
        }
        if (host.folderTitle(folderId) == null) {
            closed = true;
            dismiss();
            return;
        }
        rebuild();
    }

    @Override
    public void dismiss() {
        closed = true;
        super.dismiss();
    }

    @Override
    public void dismissImmediately() {
        closed = true;
        super.dismissImmediately();
    }
}
