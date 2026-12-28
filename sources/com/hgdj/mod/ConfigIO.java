package com.hgdj.mod;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.LinkedHashMap;
import java.util.Map;


public final class ConfigIO {
    private static final long CACHE_MS = 500;
    private static final String FILE_NAME = "hgdj_mod.conf";
    private static volatile Map<String, String> sCache;
    private static volatile long sCacheAt;
    public static final String SHARED_PATH = "/sdcard/Android/media/com.phoenix.read/hgdj_mod.conf";
    public static final String PRIVATE_PATH = "/data/data/com.phoenix.read/no_backup/hgdj_mod.conf";
    private static final String[] PATHS = {SHARED_PATH, PRIVATE_PATH};

    private ConfigIO() {
    }

    public static void init(Context context) {
    }

    public static String path() {
        return SHARED_PATH;
    }

    public static String[] paths() {
        return (String[]) PATHS.clone();
    }

    public static Map<String, String> readAll() {
        Map<String, String> map = sCache;
        if (map != null && System.currentTimeMillis() - sCacheAt < CACHE_MS) {
            return new LinkedHashMap(map);
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (String str : PATHS) {
            for (Map.Entry<String, String> entry : readFile(new File(str)).entrySet()) {
                if (!linkedHashMap.containsKey(entry.getKey())) {
                    linkedHashMap.put(entry.getKey(), entry.getValue());
                }
            }
        }
        sCache = linkedHashMap;
        sCacheAt = System.currentTimeMillis();
        return linkedHashMap;
    }

    private static Map<String, String> readFile(File file) {
        int iIndexOf;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (file != null) {
            BufferedReader bufferedReader = null;
            try {
                try {
                    if (file.exists() && file.isFile() && file.canRead()) {
                        BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
                        while (true) {
                            try {
                                String line = bufferedReader2.readLine();
                                if (line == null) {
                                    break;
                                }
                                String strTrim = line.trim();
                                if (!strTrim.isEmpty() && !strTrim.startsWith("#") && (iIndexOf = strTrim.indexOf(61)) > 0) {
                                    String strTrim2 = strTrim.substring(0, iIndexOf).trim();
                                    String strTrim3 = strTrim.substring(iIndexOf + 1).trim();
                                    if (strTrim2.isEmpty()) {
                                        continue;
                                    } else {
                                        linkedHashMap.put(strTrim2, strTrim3);
                                    }
                                }
                            } catch (Throwable th) {
                                bufferedReader = bufferedReader2;
                                if (bufferedReader != null) {
                                    bufferedReader.close();
                                }
                                return linkedHashMap;
                            }
                        }
                        bufferedReader2.close();
                        return linkedHashMap;
                    }
                } catch (Throwable th2) {
                }
            } catch (Throwable th3) {
            }
        }
        return linkedHashMap;
    }

    public static boolean getBoolean(Map<String, String> map, String str, boolean z) {
        String str2;
        if (map == null || (str2 = map.get(str)) == null) {
            return z;
        }
        String strTrim = str2.trim();
        if ("true".equalsIgnoreCase(strTrim) || "1".equals(strTrim) || "on".equalsIgnoreCase(strTrim) || "yes".equalsIgnoreCase(strTrim)) {
            return true;
        }
        if ("false".equalsIgnoreCase(strTrim) || "0".equals(strTrim) || "off".equalsIgnoreCase(strTrim) || "no".equalsIgnoreCase(strTrim)) {
            return false;
        }
        return z;
    }

    public static boolean writeAll(Map<String, String> map) {
        sCache = null;
        boolean z = false;
        for (String str : PATHS) {
            if (writeFile(new File(str), map)) {
                z = true;
            }
        }
        return z;
    }

    private static boolean writeFile(File file, Map<String, String> map) {
        FileOutputStream fileOutputStream;
        OutputStreamWriter outputStreamWriter = null;
        try {
            File parentFile = file.getParentFile();
            if (parentFile != null && ((!parentFile.exists() && !parentFile.mkdirs()) || !parentFile.canWrite())) {
                return false;
            }
            File file2 = new File(parentFile, file.getName() + ".tmp");
            fileOutputStream = new FileOutputStream(file2, false);
            try {
                OutputStreamWriter outputStreamWriter2 = new OutputStreamWriter(fileOutputStream, "UTF-8");
                try {
                    outputStreamWriter2.write("# 白果助手 配置（改完请强行停止红果再重新打开）\n");
                    outputStreamWriter2.write("# 取值 true / false；删掉某行 = 该项回到默认（开启）\n");
                    for (Map.Entry<String, String> entry : map.entrySet()) {
                        outputStreamWriter2.write(entry.getKey() + "=" + entry.getValue() + "\n");
                    }
                    outputStreamWriter2.flush();
                    outputStreamWriter2.close();
                    fileOutputStream.close();
                    if (file.exists()) {
                        file.delete();
                    }
                    return file2.renameTo(file);
                } catch (Throwable th) {
                    outputStreamWriter = outputStreamWriter2;
                }
            } catch (Throwable th2) {
            }
        } catch (Throwable th3) {
            fileOutputStream = null;
        }
        if (outputStreamWriter != null) {
            try {
                outputStreamWriter.close();
            } catch (Throwable th4) {
            }
        }
        if (fileOutputStream != null) {
            try {
                fileOutputStream.close();
            } catch (Throwable th5) {
            }
        }
        return false;
    }

    public static boolean put(String str, boolean z) {
        sCache = null;
        Map<String, String> all = readAll();
        all.put(str, String.valueOf(z));
        return writeAll(all);
    }
}
