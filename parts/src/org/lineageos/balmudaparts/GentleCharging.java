/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.balmudaparts;

import android.content.Context;
import android.provider.Settings;
import android.util.Log;

import java.io.FileWriter;
import java.io.IOException;

/**
 * "Remove charging limit" (Settings > Battery): at boot, repeat the user's choice into the stock Battery Care
 * voter of the QG driver (1: 4.20 V ceiling, 0: the 4.38 V profile). The switch itself writes the node from
 * Settings; this only restores it after a reboot in case QG did not pick the mode up from SMEM.
 */
final class GentleCharging {
    private static final String TAG = "BalmudaParts";
    // "Remove charging limit" (Settings): 1 = mode 0 (4.38 V profile allowed by the DTBO); unset/0 = mode 1
    // (4.20 V like stock). Must match BalmudaGentleChargingController.
    private static final String SETTING = "balmuda_charge_limit_off";
    private static final String MODE_FILE = "/sys/devices/platform/soc/c440000.qcom,spmi/"
            + "spmi-0/spmi0-02/c440000.qcom,spmi:qcom,pm7250b@2:qpnp,qg/"
            + "power_supply/bms/battery_care_mode";

    private GentleCharging() {
    }

    static void apply(Context context) {
        final int mode = Settings.Global.getInt(context.getContentResolver(), SETTING, 0) == 1 ? 0 : 1;
        try (FileWriter writer = new FileWriter(MODE_FILE)) {
            writer.write(Integer.toString(mode));
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "Battery Care replay failed", e);
        }
    }
}
