package com.nuvio.tv.updater

import com.nuvio.tv.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KiKiBrandingConfigTest {
    @Test
    fun usesHostedPanelAndOwnUpdateRepository() {
        assertEquals("https://kikitv.ca/panels/cockpit/api/nuvio/", BuildConfig.PANEL_CLOUD_API_URL)
        assertEquals("coryfrank", BuildConfig.GITHUB_OWNER)
        assertEquals("KikiVOD", BuildConfig.GITHUB_REPO)
        assertTrue(BuildConfig.FEATURE_IN_APP_UPDATES_ENABLED)
        assertTrue(BuildConfig.FEATURE_PLUGINS_ENABLED)
    }
}
