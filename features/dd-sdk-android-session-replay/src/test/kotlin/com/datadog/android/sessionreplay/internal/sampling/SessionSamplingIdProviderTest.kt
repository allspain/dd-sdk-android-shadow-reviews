/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.android.sessionreplay.internal.sampling

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

internal class SessionSamplingIdProviderTest {

    @Test
    fun `M return last segment as ULong W provideId() {valid UUID}`() {
        val sessionId = "aaaaaaaa-bbbb-cccc-dddd-1234567890ab"
        assertThat(SessionSamplingIdProvider.provideId(sessionId))
            .isEqualTo(0x1234567890abUL)
    }

    @Test
    fun `M return 0 W provideId() {malformed UUID, no dashes}`() {
        assertThat(SessionSamplingIdProvider.provideId("notauuid")).isEqualTo(0uL)
    }

    @Test
    fun `M return 0 W provideId() {empty string}`() {
        assertThat(SessionSamplingIdProvider.provideId("")).isEqualTo(0uL)
    }

    @Test
    fun `M return 0 W provideId() {last segment is not valid hex}`() {
        val sessionId = "aaaaaaaa-bbbb-cccc-dddd-notvalidhex!!"
        assertThat(SessionSamplingIdProvider.provideId(sessionId)).isEqualTo(0uL)
    }
}
