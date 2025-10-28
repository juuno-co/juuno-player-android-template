package co.juuno.player.android.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import co.juuno.player.android.Constants;

import java.lang.reflect.Method;

public class SystemPropertiesUtils {
    private static final String TAG = "SystemPropertiesUtils";

    public static String getProperty(String key) {
        String value = null;
        try {
            Class<?> systemPropertiesClass = Class.forName("android.os.SystemProperties");
            Method getMethod = systemPropertiesClass.getMethod("get", String.class);
            value = (String) getMethod.invoke(null, key);
        } catch (Exception e) {
            Log.e(TAG, "Error getting system property "+key+" ", e);
            e.printStackTrace();
        }
        return value;
    }

    public static void setProperty(String key, String value) {
        try {
            Class<?> systemPropertiesClass = Class.forName("android.os.SystemProperties");
            Method setMethod = systemPropertiesClass.getMethod("set", String.class, String.class);
            setMethod.invoke(null, key, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Get system property
     *
     * @param key          Property key name
     * @param defaultValue Default value
     * @return Property value
     */
    public static int getInt(String key, int defaultValue) {
        try {
            Class<?> cls = Class.forName("android.os.SystemProperties");
            Method method = cls.getMethod("getInt", String.class, int.class);
            return (int) method.invoke(null, key, defaultValue);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return defaultValue;
    }

    /**
     * Get the Device Serial Number
     *
     * @return String
     */
    public static String getSerialNumber() {
        // Check if running in emulator by checking common emulator properties
        String fingerprint = getProperty("ro.build.fingerprint");
        
        boolean isEmulator = (fingerprint != null && fingerprint.contains("emu64a"));
            
        if (isEmulator) {
            return "emulator";
        }

        String serialNumber = getProperty("ro.serialno");
        if (serialNumber != null && !serialNumber.isEmpty()) {
            return serialNumber;
        }

        return "";
    }

    /**
     * Get the Device Details
     *
     * @return String
     */
    public static String getDeviceDetails() {
        // Check if running in emulator by checking common emulator properties
        String model = getProperty("ro.product.model");
        String manufacturer = getProperty("ro.product.manufacturer");
        String hardware = getProperty("ro.hardware");
        String fingerprint = getProperty("ro.build.fingerprint");

        return "Hardware: " + (hardware != null ? hardware : "Unknown") + "\n" + 
            "Model: " + (model != null ? model : "Unknown") + "\n" + 
            "Manufacturer: " + (manufacturer != null ? manufacturer : "Unknown") + "\n" + 
            "Fingerprint: " + (fingerprint != null ? fingerprint : "Unknown");
    }

    /**
     * Get the Device Model
     * @return String
     */
    public static String getModel() {
        return getProperty("ro.product.model");
    }

    /**
     * Get the App Name
     * @param context
     * @return String
     */
    public static String getAppName(Context context) {
        int stringId = context.getApplicationInfo().labelRes;
        return stringId == 0 ? context.getApplicationInfo().nonLocalizedLabel.toString() : context.getString(stringId);
    }

    /**
     * Get the App Version
     * @param context
     * @return String
     * */
    public static String getAppVersion(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Error getting app version", e);
            return "Unknown";
        }
    }

    /**
     * Check if the current device is an Amazon Signage Stick
     * @return true if the device is an Amazon Signage Stick, false otherwise
     */
    public static boolean isAmazonSignageStick() {
        String model = getModel();
        if (model == null) {
            return false;
        }
        
        for (String modelId : Constants.AMAZON_SIGNAGE_STICK_MODEL_IDS) {
            if (model.contains(modelId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if the current device is a Geniatech device
     * @return true if the device model is 'ohm', false otherwise
     */
    public static boolean isGeniatech() {
        String model = getModel();
        if (model == null) {
            return false;
        }
        return Constants.GENIATECH_MODEL_ID.equalsIgnoreCase(model.trim());
    }
} 