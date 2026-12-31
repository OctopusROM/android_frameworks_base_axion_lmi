/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package android.hardware.display;

import static android.provider.Settings.Secure.SCREEN_OFF_UNLOCK_UDFPS_ENABLED;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.UserHandle;
import android.provider.Settings;
import android.testing.TestableContext;
import android.testing.TestableResources;

import androidx.test.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.SmallTest;

import com.android.internal.R;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@SmallTest
@RunWith(AndroidJUnit4.class)
public class AmbientDisplayConfigurationTest {
    @Rule
    public final TestableContext mContext =
            new TestableContext(InstrumentationRegistry.getTargetContext());

    private AmbientDisplayConfiguration configure(boolean supported, String setting) {
        TestableResources res = mContext.getOrCreateTestableResources();
        res.addOverride(R.string.config_dozeComponent, "test/.DozeService");
        res.addOverride(R.string.config_dozeUdfpsLongPressSensorType, "");
        res.addOverride(R.bool.config_screen_off_udfps_enabled, supported);
        res.addOverride(R.bool.config_screen_off_udfps_default_on, true);
        AmbientDisplayConfiguration config = new AmbientDisplayConfiguration(mContext);
        config.disableDozeSettings(true, UserHandle.myUserId());
        Settings.Secure.putString(mContext.getContentResolver(), SCREEN_OFF_UNLOCK_UDFPS_ENABLED,
                setting);
        return config;
    }

    @Test
    public void vendorPressAlone_keepsDozeAvailableWithoutEnablingAod() {
        AmbientDisplayConfiguration config = configure(true, null);
        assertTrue(config.enabled(UserHandle.myUserId()));
        assertFalse(config.alwaysOnEnabled(UserHandle.myUserId()));
    }

    @Test
    public void vendorPressDisabled_doesNotKeepDozeAvailable() {
        assertFalse(configure(true, "0").enabled(UserHandle.myUserId()));
    }

    @Test
    public void unsupportedDevice_ignoresStaleVendorPressSetting() {
        assertFalse(configure(false, "1").enabled(UserHandle.myUserId()));
    }
}
