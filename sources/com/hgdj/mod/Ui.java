package com.hgdj.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;


final class Ui {
    private static final String[] AUTHOR_URLS = {Config.AUTHOR_HOME_URL, "coolmarket://u/708253"};
    static final int BG = -855305;
    static final int CARD = -1;
    static final int DANGER = -50384;
    static final int DBG = -855305;
    static final int DCARD = -1;
    static final int DDANGER = -50384;
    static final int DDIVIDER = -1710614;
    static final int DIVIDER = -1710614;
    static final int DOK = -13318311;
    static final int DPRIMARY = -16745729;
    static final int DTEXT = -15658732;
    static final int DTEXT_MUTE = -7434605;
    static final int DTEXT_SUB = -12829629;
    static final float FS_ARROW = 19.0f;
    static final float FS_BTN = 14.5f;
    static final float FS_CHIP = 11.5f;
    static final float FS_DESC = 12.5f;
    static final float FS_HEADER = 16.5f;
    static final float FS_MONO = 12.0f;
    static final float FS_PAGE = 30.0f;
    static final float FS_ROW = 15.5f;
    static final float FS_SECTION = 14.5f;
    static final float FS_TIP = 12.0f;
    static final int IOS_BLUE = -16745729;
    static final int IOS_GREEN = -13318311;
    static final int IOS_RED = -50384;
    static final int MAC_ACCENT = -16745729;
    static final int MAC_BORDER = -3684404;
    static final int MAC_BORDER_DARK = -12961220;
    static final int MAC_CARD_DARK = -14935010;
    static final int MAC_GREEN = -14104512;
    static final int MAC_PAGE_DARK = -16777216;
    static final int MAC_RED = -41129;
    static final int MAC_SUB_DARK = -6776674;
    static final int MAC_TEXT_DARK = -1;
    static final int MAC_YELLOW = -82898;
    static final int OK = -13318311;
    static final int PRIMARY = -16745729;
    static final int SWITCH_ON = -16745729;
    static final int TEXT = -15658732;
    static final int TEXT_MUTE = -7434605;
    static final int TEXT_SUB = -12829629;

    private Ui() {
    }

    static int dp(Context context, float f) {
        return Math.round(TypedValue.applyDimension(1, f, context.getResources().getDisplayMetrics()));
    }

    static LinearLayout page(Context context) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(-855305);
        int iDp = dp(context, 16.0f);
        linearLayout.setPadding(iDp, iDp, iDp, iDp);
        return linearLayout;
    }

    static LinearLayout card(Context context) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-1);
        gradientDrawable.setCornerRadius(dp(context, 14.0f));
        gradientDrawable.setStroke(dp(context, 1.0f), -1710614);
        linearLayout.setBackground(gradientDrawable);
        int iDp = dp(context, 12.0f);
        linearLayout.setPadding(iDp, iDp, iDp, iDp);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(context, 8.0f);
        linearLayout.setLayoutParams(layoutParams);
        return linearLayout;
    }

    static LinearLayout macHeader(Context context, String str) {
        return macHeader(context, str, false);
    }

    static LinearLayout macHeader(Context context, String str, boolean z) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(0, dp(context, 2.0f), 0, dp(context, 12.0f));
        linearLayout.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        TextView textViewText = text(context, str, FS_HEADER, z ? -1 : -15658732);
        textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        textViewText.setGravity(17);
        textViewText.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(textViewText);
        return linearLayout;
    }

    private static View macDot(Context context, int i) {
        View view = new View(context);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(i);
        view.setBackground(gradientDrawable);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(context, 11.0f), dp(context, 11.0f));
        layoutParams.rightMargin = dp(context, 7.0f);
        view.setLayoutParams(layoutParams);
        return view;
    }

    static View macHeaderMac(Context context, String str) {
        return macHeaderMac(context, str, false);
    }

    static View macHeaderMac(Context context, String str, boolean z) {
        FrameLayout frameLayout = new FrameLayout(context);
        frameLayout.setPadding(0, dp(context, 2.0f), 0, dp(context, 12.0f));
        frameLayout.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.addView(macDot(context, MAC_RED));
        linearLayout.addView(macDot(context, MAC_YELLOW));
        linearLayout.addView(macDot(context, MAC_GREEN));
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 8388627;
        linearLayout.setLayoutParams(layoutParams);
        frameLayout.addView(linearLayout);
        TextView textViewText = text(context, str, FS_HEADER, z ? -1 : -15658732);
        textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        textViewText.setGravity(17);
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-1, -2);
        layoutParams2.gravity = 17;
        textViewText.setLayoutParams(layoutParams2);
        frameLayout.addView(textViewText);
        return frameLayout;
    }

    static View header(Context context, String str, boolean z, boolean z2) {
        return z2 ? macHeaderMac(context, str, z) : macHeader(context, str, z);
    }

    static View macHair(Context context) {
        View view = new View(context);
        view.setBackgroundColor(-1710614);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Math.max(1, dp(context, 0.6f)));
        layoutParams.topMargin = dp(context, 2.0f);
        layoutParams.bottomMargin = dp(context, 8.0f);
        view.setLayoutParams(layoutParams);
        return view;
    }

    static LinearLayout macCard(Context context) {
        return macCard(context, false);
    }

    static LinearLayout macCard(Context context, boolean z) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(z ? MAC_CARD_DARK : -1);
        gradientDrawable.setCornerRadius(dp(context, 10.0f));
        gradientDrawable.setStroke(dp(context, 1.0f), z ? MAC_BORDER_DARK : -1710614);
        linearLayout.setBackground(gradientDrawable);
        int iDp = dp(context, 12.0f);
        linearLayout.setPadding(iDp, iDp, iDp, iDp);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(context, 10.0f);
        linearLayout.setLayoutParams(layoutParams);
        return linearLayout;
    }

    static TextView macBtn(Context context, String str, boolean z) {
        return macBtn(context, str, z, false);
    }

    static TextView macBtn(Context context, String str, boolean z, boolean z2) {
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextSize(14.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setSingleLine(true);
        textView.setPadding(dp(context, 8.0f), dp(context, 6.0f), dp(context, 8.0f), dp(context, 6.0f));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(context, 6.0f));
        if (z) {
            gradientDrawable.setColor(-16745729);
            textView.setTextColor(-1);
        } else {
            gradientDrawable.setColor(0);
            gradientDrawable.setStroke(dp(context, 1.0f), z2 ? MAC_BORDER_DARK : MAC_BORDER);
            textView.setTextColor(z2 ? -1 : -15658732);
        }
        textView.setBackground(gradientDrawable);
        textView.setClickable(true);
        textView.setFocusable(true);
        textView.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(context, 34.0f)));
        return textView;
    }

    static TextView text(Context context, String str, float f, int i) {
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextSize(f);
        textView.setTextColor(i);
        textView.setLineSpacing(dp(context, 3.0f), 1.0f);
        return textView;
    }

    static TextView title(Context context, String str) {
        TextView textViewText = text(context, str, FS_HEADER, -15658732);
        textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        return textViewText;
    }

    static TextView section(Context context, String str) {
        TextView textViewText = text(context, str, 14.5f, -12829629);
        textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        textViewText.setPadding(dp(context, 4.0f), dp(context, 4.0f), 0, dp(context, 8.0f));
        return textViewText;
    }

    static TextView divider(Context context) {
        TextView textView = new TextView(context);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Math.max(1, dp(context, 0.7f)));
        layoutParams.topMargin = dp(context, 8.0f);
        layoutParams.bottomMargin = dp(context, 8.0f);
        textView.setLayoutParams(layoutParams);
        textView.setBackgroundColor(-1710614);
        return textView;
    }

    static TextView button(Context context, String str, int i, boolean z) {
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextSize(14.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        int iDp = dp(context, 10.0f);
        int iDp2 = dp(context, 12.0f);
        textView.setPadding(iDp2, iDp, iDp2, iDp);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(context, 12.0f));
        if (z) {
            gradientDrawable.setColor(i);
            textView.setTextColor(-1);
        } else {
            gradientDrawable.setColor(0);
            gradientDrawable.setStroke(dp(context, 1.0f), i);
            textView.setTextColor(i);
        }
        textView.setBackground(gradientDrawable);
        textView.setClickable(true);
        textView.setFocusable(true);
        return textView;
    }

    static TextView chip(Context context, String str, int i) {
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextSize(FS_CHIP);
        textView.setGravity(17);
        int iDp = dp(context, 2.0f);
        int iDp2 = dp(context, 7.0f);
        textView.setPadding(iDp2, iDp, iDp2, iDp);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(context, 6.0f));
        gradientDrawable.setColor((16777215 & i) | 855638016);
        textView.setBackground(gradientDrawable);
        textView.setTextColor(i);
        return textView;
    }

    static TextView mono(Context context, String str) {
        TextView textViewText = text(context, str, 12.0f, -12829629);
        textViewText.setTypeface(Typeface.MONOSPACE);
        textViewText.setLineSpacing(dp(context, 4.0f), 1.0f);
        return textViewText;
    }

    static void darkDialog(Dialog dialog, Context context) {
        if (dialog == null) {
            return;
        }
        if (dialog.getWindow() == null) {
            return;
        }
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-855305);
        gradientDrawable.setCornerRadius(dp(context, 12.0f));
        gradientDrawable.setStroke(dp(context, 1.0f), -1710614);
        dialog.getWindow().setBackgroundDrawable(gradientDrawable);
        try {
            if (dialog instanceof AlertDialog) {
                AlertDialog alertDialog = (AlertDialog) dialog;
                Button button = alertDialog.getButton(-1);
                if (button != null) {
                    button.setTextColor(-16745729);
                }
                Button button2 = alertDialog.getButton(-2);
                if (button2 != null) {
                    button2.setTextColor(-12829629);
                }
                Button button3 = alertDialog.getButton(-3);
                if (button3 != null) {
                    button3.setTextColor(-12829629);
                }
            }
            View viewFindViewById = dialog.findViewById(android.R.id.message);
            if (viewFindViewById instanceof TextView) {
                ((TextView) viewFindViewById).setTextColor(-12829629);
            }
            View viewFindViewById2 = dialog.findViewById(android.R.id.custom);
            if (viewFindViewById2 != null && (viewFindViewById2.getParent() instanceof ViewGroup)) {
                final ViewGroup viewGroup = (ViewGroup) viewFindViewById2.getParent();
                dialog.getWindow().getDecorView().post(new Runnable() { // from class: com.hgdj.mod.Ui.1
                    @Override // java.lang.Runnable
                    public void run() {
                        for (int i = 0; i < viewGroup.getChildCount(); i++) {
                            try {
                                View childAt = viewGroup.getChildAt(i);
                                if ((childAt instanceof TextView) && !(childAt instanceof Button)) {
                                    TextView textView = (TextView) childAt;
                                    textView.setTextColor(-15658732);
                                    textView.setTypeface(Typeface.DEFAULT_BOLD);
                                }
                            } catch (Throwable th) {
                                return;
                            }
                        }
                    }
                });
            }
        } catch (Throwable th) {
        }
    }

    static IosSwitch iosSwitch(Context context) {
        return new IosSwitch(context, -16745729);
    }

    static void iosProgress(ProgressBar progressBar, Context context, int i) {
        try {
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(-1710614);
            gradientDrawable.setCornerRadius(dp(context, 3.0f));
            GradientDrawable gradientDrawable2 = new GradientDrawable();
            gradientDrawable2.setColor(i);
            gradientDrawable2.setCornerRadius(dp(context, 3.0f));
            LayerDrawable layerDrawable = new LayerDrawable(new Drawable[]{gradientDrawable, new ClipDrawable(gradientDrawable2, 3, 1)});
            layerDrawable.setId(0, android.R.id.background);
            layerDrawable.setId(1, android.R.id.progress);
            progressBar.setProgressDrawable(layerDrawable);
            progressBar.setPadding(0, 0, 0, 0);
        } catch (Throwable th) {
        }
    }

    static class IosSwitch extends Switch {
        private final int onColor;
        private final Paint p;

        IosSwitch(Context context, int i) {
            super(context);
            this.p = new Paint(1);
            this.onColor = i;
            try {
                setShowText(false);
                setBackground(null);
                setButtonDrawable((Drawable) null);
                setThumbDrawable(null);
                setTrackDrawable(null);
                setMinimumWidth(0);
                setMinimumHeight(0);
            } catch (Throwable th) {
            }
        }

        @Override // android.widget.Switch, android.widget.TextView, android.view.View
        public void onMeasure(int i, int i2) {
            float f = getResources().getDisplayMetrics().density;
            setMeasuredDimension((int) (52.0f * f), (int) (f * 32.0f));
        }

        @Override // android.widget.Switch, android.widget.CompoundButton, android.widget.Checkable
        public void setChecked(boolean z) {
            super.setChecked(z);
            invalidate();
        }

        @Override // android.widget.Switch, android.widget.CompoundButton, android.widget.Checkable
        public void toggle() {
            super.toggle();
            invalidate();
        }

        @Override // android.widget.Switch, android.widget.CompoundButton, android.widget.TextView, android.view.View
        protected void onDraw(Canvas canvas) {
            try {
                float width = getWidth();
                float height = getHeight();
                if (width > 0.0f && height > 0.0f) {
                    float f = height / 2.0f;
                    boolean zIsChecked = isChecked();
                    this.p.setStyle(Paint.Style.FILL);
                    this.p.setColor(zIsChecked ? this.onColor : Ui.MAC_BORDER);
                    canvas.drawRoundRect(new RectF(0.0f, 0.0f, width, height), f, f, this.p);
                    float fMax = f - Math.max(1.5f, height * 0.07f);
                    float f2 = zIsChecked ? width - f : f;
                    this.p.setColor(-1);
                    canvas.drawCircle(f2, f, fMax, this.p);
                }
            } catch (Throwable th) {
            }
        }
    }

    static void clickDeep(View view, View.OnClickListener onClickListener) {
        if (view == null || onClickListener == null) {
            return;
        }
        try {
            view.setOnClickListener(onClickListener);
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i = 0; i < childCount; i++) {
                    clickDeep(viewGroup.getChildAt(i), onClickListener);
                }
            }
        } catch (Throwable th) {
        }
    }

    
    public static void postDelayed(long j, Runnable runnable) {
        try {
            new Handler(Looper.getMainLooper()).postDelayed(runnable, j);
        } catch (Throwable th) {
            runnable.run();
        }
    }

    static boolean submit(Activity activity, String str) {
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(str));
            intent.addFlags(268435456);
            activity.startActivity(intent);
            HookKit.log("Ui: 已提交隐式 Intent -> " + str);
            return true;
        } catch (Throwable th) {
            HookKit.log("Ui: 隐式 Intent 失败(" + str + ") " + th);
            return false;
        }
    }

    static boolean startFirstResolved(Activity activity, String str) {
        try {
            List<ResolveInfo> listQueryIntentActivities = activity.getPackageManager().queryIntentActivities(new Intent("android.intent.action.VIEW", Uri.parse(str)), 0);
            StringBuilder sb = new StringBuilder("Ui: 可见候选(" + (listQueryIntentActivities == null ? 0 : listQueryIntentActivities.size()) + "): ");
            if (listQueryIntentActivities != null) {
                for (ResolveInfo resolveInfo : listQueryIntentActivities) {
                    if (resolveInfo.activityInfo != null) {
                        sb.append(resolveInfo.activityInfo.packageName).append(' ');
                    }
                }
            }
            HookKit.log(sb.toString());
            if (listQueryIntentActivities == null) {
                return false;
            }
            for (ResolveInfo resolveInfo2 : listQueryIntentActivities) {
                if (resolveInfo2.activityInfo != null) {
                    try {
                        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(str));
                        intent.setClassName(resolveInfo2.activityInfo.packageName, resolveInfo2.activityInfo.name);
                        intent.addFlags(268435456);
                        activity.startActivity(intent);
                        HookKit.log("Ui: 已显式启动 " + resolveInfo2.activityInfo.packageName + "/" + resolveInfo2.activityInfo.name);
                        return true;
                    } catch (Throwable th) {
                        HookKit.log("Ui: 显式启动失败 " + resolveInfo2.activityInfo.packageName + " " + th);
                    }
                }
            }
            return false;
        } catch (Throwable th2) {
            HookKit.log("Ui: queryIntentActivities 失败 " + th2);
        }
    }

    private static void toast(Activity activity, String str) {
        try {
            Toast.makeText(activity, str, 0).show();
        } catch (Throwable th) {
        }
    }

    static void openAuthorHome(Activity activity) {
        if (activity == null) {
            return;
        }
        HookKit.log("Ui: 作者主页被点击");
        toast(activity, "正在打开作者主页…");
        tryUrlChain(activity, 0);
    }

    
    public static void tryUrlChain(final Activity activity, final int i) {
        String[] strArr = AUTHOR_URLS;
        if (i >= strArr.length) {
            HookKit.log("Ui: 所有方式都没跳走，改用内置页面");
            showWebPage(activity, Config.AUTHOR_HOME_URL);
            return;
        }
        final String str = strArr[i];
        if (!submit(activity, str)) {
            tryUrlChain(activity, i + 1);
        } else {
            postDelayed(1200L, new Runnable() { // from class: com.hgdj.mod.Ui.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (activity.isFinishing()) {
                            return;
                        }
                        if (!activity.hasWindowFocus()) {
                            HookKit.log("Ui: 已跳转（隐式）-> " + str);
                            return;
                        }
                        HookKit.log("Ui: 隐式没跳走，改显式启动可见候选 -> " + str);
                        if (Ui.startFirstResolved(activity, str)) {
                            Ui.postDelayed(1200L, new Runnable() { // from class: com.hgdj.mod.Ui.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        if (activity.isFinishing()) {
                                            return;
                                        }
                                        if (activity.hasWindowFocus()) {
                                            Ui.tryUrlChain(activity, i + 1);
                                        } else {
                                            HookKit.log("Ui: 已跳转（显式）-> " + str);
                                        }
                                    } catch (Throwable th) {
                                    }
                                }
                            });
                        } else {
                            Ui.tryUrlChain(activity, i + 1);
                        }
                    } catch (Throwable th) {
                    }
                }
            });
        }
    }

    static void copyText(Activity activity, String str, String str2) {
        try {
            ((ClipboardManager) activity.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("text", str));
            HookKit.log("Ui: 已复制到剪贴板 " + str);
            Toast.makeText(activity, str2 + "：" + str, 0).show();
        } catch (Throwable th) {
            HookKit.log("Ui: 复制失败 " + th);
        }
    }

    static void copyLink(Activity activity, String str) {
        try {
            ((ClipboardManager) activity.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("author", str));
            HookKit.log("Ui: 已复制链接到剪贴板 " + str);
            Toast.makeText(activity, "链接已复制到剪贴板：\n" + str, 1).show();
        } catch (Throwable th) {
            HookKit.log("Ui: 复制链接失败 " + th);
        }
    }

    static void showWebPage(final Activity activity, final String str) {
        try {
            final WebView webView = new WebView(activity);
            try {
                webView.getSettings().setJavaScriptEnabled(true);
                webView.getSettings().setDomStorageEnabled(true);
            } catch (Throwable th) {
            }
            webView.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(activity, 400.0f)));
            webView.loadUrl(str);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setTitle("作者主页（内置浏览器）").setView(webView).setPositiveButton("关闭", new DialogInterface.OnClickListener() { // from class: com.hgdj.mod.Ui.4
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    try {
                        webView.destroy();
                    } catch (Throwable th2) {
                    }
                }
            }).setNeutralButton("复制链接", new DialogInterface.OnClickListener() { // from class: com.hgdj.mod.Ui.3
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    Ui.copyLink(activity, str);
                }
            }).create();
            darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
        } catch (Throwable th2) {
            HookKit.log("Ui: 内置页面打开失败 " + th2);
            copyLink(activity, str);
        }
    }
}
