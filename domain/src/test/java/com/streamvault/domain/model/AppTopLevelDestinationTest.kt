package com.streamvault.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AppTopLevelDestinationTest {

    @Test
    fun `removed plugin and extension navigation preferences are ignored`() {
        assertThat(AppTopLevelDestination.fromStorage("plugins"))
            .isNull()
        assertThat(AppTopLevelDestination.fromStorage("extensions")).isNull()
        assertThat(AppTopLevelDestination.fromStorage("addons")).isNull()
    }
}
