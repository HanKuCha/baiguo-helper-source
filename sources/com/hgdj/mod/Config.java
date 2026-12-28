package com.hgdj.mod;


public final class Config {
    public static final String AUTHOR_COOLAPK_ID = "@Yang_Ning";
    public static final String AUTHOR_HOME_URL = "https://www.coolapk.com/u/708253";
    public static final boolean DEFAULT_DIAG = false;
    public static final boolean DEFAULT_ON = true;
    public static final String GITHUB_URL = "https://github.com/sufa3317/HG_Mod";
    public static final String KEY_CLEAN_KEEP = "clean_keep";
    public static final String KEY_DANMAKU = "keep_danmaku";
    public static final String KEY_DIAG = "diag_mode";
    public static final String KEY_DISCLAIMER_DISABLED = "disclaimer_disabled";
    public static final String KEY_DISCLAIMER_VERSION = "disclaimer_version";
    public static final String KEY_DPI = "dpi_scale";
    public static final String KEY_HIDE_CUSTOM = "hide_custom";
    public static final String KEY_HIDE_GIFT = "hide_gift";
    public static final String KEY_HIDE_GOLD = "hide_gold";
    public static final String KEY_HIDE_LAUNCHER = "hide_launcher";
    public static final String KEY_HIDE_SHOP = "hide_shop";
    public static final String KEY_HOTFIX = "disable_hotfix";
    public static final String KEY_KEEP_PLAYBTN = "keep_playbtn";
    public static final String KEY_KEEP_SPEEDTIP = "keep_speedtip";
    public static final String KEY_LOG_MODE = "log_mode";
    public static final String KEY_QUALITY = "quality_level";
    public static final String KEY_QUICK_ENTRY = "quick_entry";
    public static final String KEY_SPEED_175 = "speed_175";
    public static final String KEY_SPEED_FIX = "speed_fix";
    public static final String KEY_SPEED_FIX_VALUE = "speed_fix_value";
    public static final String KEY_SPEED_MEM = "speed_mem";
    public static final String KEY_SPEED_TOAST = "speed_toast";
    public static final String KEY_TOAST_ON_LOAD = "toast_on_load";
    public static final String RECOMMEND_VERSION = "7.3.9.32";
    public static final String SPONSOR_CODE = "";
    public static final String SPONSOR_DESC = "如果你觉得好用，请作者喝杯奶茶，支持作者吧。";
    public static final String SPONSOR_TITLE = "赞助支持";
    public static final String TAG = "白果助手";
    public static final String TARGET = "com.phoenix.read";
    public static final String USERNAME_TO_FIX = "yang_ning";
    public static final String VERSION = "4.9";
    public static final int VERSION_CODE = 409;
    public static final String KEY_CLEAN = "clean_screen";
    public static final String KEY_PENDANT = "hide_pendant";
    public static final String KEY_STATUSBAR = "hide_statusbar";
    public static final String KEY_ADS = "remove_feed_ads";
    public static final String KEY_DL_LIMIT = "dl_no_limit";
    public static final String KEY_VIP = "unlock_vip";
    public static final String KEY_MAX_QUALITY = "force_max_quality";
    public static final Item[] ITEMS = {new Item(KEY_CLEAN, "双击清屏", "画面双击只留视频，再双击恢复；单击仍是暂停。"), new Item(KEY_PENDANT, "隐藏控件（总开关）", "关掉后「隐藏指定控件」和福袋/商城拦截都失效。藏哪些点下面进去挑。"), new Item(KEY_STATUSBAR, "自动隐藏状态栏", "只在短剧播放页隐藏状态栏，离开即恢复。\n开启后会拦截顶缘下滑手势，防止下拉状态栏误切上一视频。"), new Item(KEY_ADS, "去除视频流广告", "去掉主页推荐流里插入的广告。"), new Item(KEY_DL_LIMIT, "去除下载数量限制", "短剧「下载到本地」不再提示「数量已达上限 / 今日上限」，可以继续下载。\n限制由本地按今日/总集数计算，开启后放行（不改服务端校验）。"), new Item(KEY_VIP, "解除VIP/付费限制", "本地解锁 VIP 和付费判断（服务端校验仍可能受限）。"), new Item(KEY_MAX_QUALITY, "强制指定画质", "把清晰度锁在你选的档位，手动切低、切集后都会拉回。默认 1080P，没有 1080p 就用最高画质。")};

    public static boolean def(String str) {
        if (str == null) {
            return false;
        }
        if (KEY_CLEAN.equals(str) || KEY_PENDANT.equals(str) || KEY_ADS.equals(str) || KEY_VIP.equals(str) || KEY_QUICK_ENTRY.equals(str) || KEY_TOAST_ON_LOAD.equals(str) || KEY_SPEED_175.equals(str) || KEY_SPEED_MEM.equals(str) || KEY_SPEED_TOAST.equals(str) || KEY_HIDE_GIFT.equals(str) || KEY_HIDE_SHOP.equals(str) || KEY_HIDE_GOLD.equals(str) || KEY_DANMAKU.equals(str) || KEY_KEEP_PLAYBTN.equals(str) || KEY_KEEP_SPEEDTIP.equals(str)) {
            return true;
        }
        if (KEY_STATUSBAR.equals(str) || KEY_MAX_QUALITY.equals(str) || KEY_DL_LIMIT.equals(str) || KEY_SPEED_FIX.equals(str) || KEY_HOTFIX.equals(str) || KEY_DIAG.equals(str) || KEY_HIDE_LAUNCHER.equals(str)) {
            return false;
        }
        KEY_DISCLAIMER_DISABLED.equals(str);
        return false;
    }

    public static final class Item {
        public final String desc;
        public final String key;
        public final String title;

        public Item(String str, String str2, String str3) {
            this.key = str;
            this.title = str2;
            this.desc = str3;
        }
    }

    private Config() {
    }
}
