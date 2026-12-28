package com.hgdj.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class DensityScale {
    public static final String NAME = "DensityScale";
    private static volatile int logCount;
    private static volatile int origDpi;

    public static void install(ClassLoader classLoader) {
        final int iPercent = percent();
        if (iPercent == 100) {
            HookKit.log("DensityScale: 缩放 100%（不改），跳过");
            return;
        }
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.app.Activity");
            if (clsLoadClass == null) {
                HookKit.log("DensityScale: 没找到 android.app.Activity");
            } else {
                HookKit.hookAfter(clsLoadClass, "attachBaseContext", new HookKit.After() { // from class: com.hgdj.mod.DensityScale$$ExternalSyntheticLambda0
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        DensityScale.lambda$install$0(iPercent, obj, obj2, list);
                    }
                });
                HookKit.log("DensityScale: 已装，显示缩放 " + iPercent + "%（强行停止红果后重开生效）");
            }
        } catch (Throwable th) {
            HookKit.log("DensityScale: 安装失败 " + th);
        }
    }

    static /* synthetic */ void lambda$install$0(int i, Object obj, Object obj2, List list) {
        if (obj instanceof Activity) {
            apply((Activity) obj, i);
        }
    }

    static int percent() {
        try {
            Map<String, String> all = ConfigIO.readAll();
            String str = all == null ? null : all.get(Config.KEY_DPI);
            if (str != null && str.trim().length() != 0) {
                int i = Integer.parseInt(str.trim());
                if (i < 50) {
                    i = 50;
                }
                if (i > 200) {
                    return 200;
                }
                return i;
            }
            return 100;
        } catch (Throwable th) {
            return 100;
        }
    }

    private static void apply(Activity activity, int i) {
        Configuration configuration;
        try {
            Resources resources = activity.getResources();
            if (resources == null || (configuration = resources.getConfiguration()) == null) {
                return;
            }
            int i2 = origDpi;
            if (i2 <= 0) {
                i2 = configuration.densityDpi > 0 ? configuration.densityDpi : resources.getDisplayMetrics().densityDpi;
                origDpi = i2;
            }
            if (i2 <= 0) {
                return;
            }
            int iRound = Math.round((i2 * i) / 100.0f);
            if (iRound < 120) {
                iRound = 120;
            }
            if (iRound > 640) {
                iRound = 640;
            }
            if (configuration.densityDpi == iRound) {
                return;
            }
            Configuration configuration2 = new Configuration(configuration);
            configuration2.densityDpi = iRound;
            resources.updateConfiguration(configuration2, resources.getDisplayMetrics());
            int i3 = logCount;
            logCount = i3 + 1;
            if (i3 < 5) {
                HookKit.log("DensityScale: " + i2 + "dpi → " + iRound + "dpi（" + i + "%）已应用");
            }
        } catch (Throwable th) {
        }
    }

    static boolean restoreOriginal(Activity activity) {
        Resources resources;
        Configuration configuration;
        try {
            int i = origDpi;
            if (activity != null && i > 0 && percent() != 100 && (resources = activity.getResources()) != null && (configuration = resources.getConfiguration()) != null && configuration.densityDpi != i) {
                Configuration configuration2 = new Configuration(configuration);
                configuration2.densityDpi = i;
                resources.updateConfiguration(configuration2, resources.getDisplayMetrics());
                return true;
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    static void reapply(Activity activity) {
        if (activity != null) {
            try {
                apply(activity, percent());
            } catch (Throwable th) {
            }
        }
    }

    static String label() {
        int iPercent = percent();
        return iPercent == 100 ? "默认（100%）" : iPercent + "%";
    }

    static void showPicker(Activity activity, Runnable runnable) {
        showPicker(activity, runnable, false);
    }

    static void showPicker(final Activity activity, final Runnable runnable, boolean z) {
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        try {
            int[] iArr = {50, 60, 70, 80, 90, 100, 110, 120, 130, 150};
            int iPercent = percent();
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 12.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 12.0f));
            linearLayout.addView(Ui.header(activity, "显示缩放（DPI）", false, z));
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            int i = 0;
            for (int i2 = 10; i < i2; i2 = 10) {
                final int i3 = iArr[i];
                LinearLayout linearLayout2 = new LinearLayout(activity);
                linearLayout2.setOrientation(0);
                linearLayout2.setGravity(16);
                linearLayout2.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 11.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 11.0f));
                TextView textViewText = Ui.text(activity, i3 + "%" + (i3 == 100 ? "（默认）" : Config.SPONSOR_CODE), 15.5f, i3 == iPercent ? -16745729 : -15658732);
                textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
                linearLayout2.addView(textViewText);
                if (i3 == iPercent) {
                    linearLayout2.addView(Ui.text(activity, "✓ 当前", 12.5f, -16745729));
                }
                Ui.clickDeep(linearLayout2, new View.OnClickListener() { // from class: com.hgdj.mod.DensityScale$$ExternalSyntheticLambda1
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        DensityScale.lambda$showPicker$1(activity, i3, alertDialogArr, runnable, view);
                    }
                });
                linearLayoutMacCard.addView(linearLayout2);
                if (i != 9) {
                    linearLayoutMacCard.addView(Ui.macHair(activity));
                }
                i++;
            }
            linearLayout.addView(linearLayoutMacCard);
            TextView textViewText2 = Ui.text(activity, "只影响红果界面，不动系统。改完需「强行停止红果」再打开才生效。", 12.5f, -7434605);
            textViewText2.setPadding(0, Ui.dp(activity, 8.0f), 0, 0);
            linearLayout.addView(textViewText2);
            LinearLayout linearLayout3 = new LinearLayout(activity);
            linearLayout3.setOrientation(0);
            linearLayout3.setPadding(0, Ui.dp(activity, 12.0f), 0, 0);
            TextView textViewMacBtn = Ui.macBtn(activity, "取消", false);
            textViewMacBtn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.DensityScale$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    DensityScale.lambda$showPicker$2(alertDialogArr, view);
                }
            });
            linearLayout3.addView(textViewMacBtn);
            linearLayout.addView(linearLayout3);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).create();
            alertDialogArr[0] = alertDialogCreate;
            Ui.darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
        } catch (Throwable th) {
            HookKit.log("DensityScale: 显示缩放选择窗失败 " + th);
        }
    }

    static /* synthetic */ void lambda$showPicker$1(Activity activity, int i, AlertDialog[] alertDialogArr, Runnable runnable, View view) {
        set(activity, i);
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
        if (runnable != null) {
            runnable.run();
        }
    }

    static /* synthetic */ void lambda$showPicker$2(AlertDialog[] alertDialogArr, View view) {
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }

    private static void set(Activity activity, int i) {
        try {
            Map all = ConfigIO.readAll();
            if (all == null) {
                all = new LinkedHashMap();
            }
            all.put(Config.KEY_DPI, String.valueOf(i));
            ConfigIO.writeAll(all);
            Toast.makeText(activity, "已设为 " + i + "% · 强行停止红果后重新打开生效", 1).show();
        } catch (Throwable th) {
            HookKit.log("DensityScale: 写 dpi_scale 失败 " + th);
        }
    }
}
