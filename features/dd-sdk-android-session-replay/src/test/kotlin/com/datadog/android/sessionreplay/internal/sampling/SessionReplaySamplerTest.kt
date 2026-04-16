/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.android.sessionreplay.internal.sampling

import com.datadog.android.core.sampling.DeterministicSampler
import com.datadog.android.sessionreplay.forge.ForgeConfigurator
import fr.xgouchet.elmyr.Forge
import fr.xgouchet.elmyr.junit5.ForgeConfiguration
import fr.xgouchet.elmyr.junit5.ForgeExtension
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.util.UUID

@ExtendWith(ForgeExtension::class)
@ForgeConfiguration(ForgeConfigurator::class)
internal class SessionReplaySamplerTest {

    @Test
    fun `M return rebased rate W getSampleRate() {sessionSampleRate valid}`() {
        val sampler = SessionReplaySampler(configuredSampleRate = 50f, sessionSampleRate = 20f)
        // 50 * 20 / 100 = 10
        assertThat(sampler.getSampleRate()).isEqualTo(10f)
    }

    @Test
    fun `M return configuredSampleRate W getSampleRate() {sessionSampleRate null}`() {
        val sampler = SessionReplaySampler(configuredSampleRate = 50f, sessionSampleRate = null)
        assertThat(sampler.getSampleRate()).isEqualTo(50f)
    }

    @Test
    fun `M return 0 W getSampleRate() {sessionSampleRate is 0}`() {
        val sampler = SessionReplaySampler(configuredSampleRate = 50f, sessionSampleRate = 0f)
        assertThat(sampler.getSampleRate()).isEqualTo(0f)
    }

    @Test
    fun `M return configuredSampleRate W getSampleRate() {sessionSampleRate is 100}`() {
        // sessionSampleRate=100 means full sampling — excluded from rebasing range, no rebasing applied
        val sampler = SessionReplaySampler(configuredSampleRate = 50f, sessionSampleRate = 100f)
        assertThat(sampler.getSampleRate()).isEqualTo(50f)
    }

    @Test
    fun `M return 0 W getSampleRate() {configuredSampleRate is 0}`() {
        val sampler = SessionReplaySampler(configuredSampleRate = 0f, sessionSampleRate = 50f)
        assertThat(sampler.getSampleRate()).isEqualTo(0f)
    }

    @Test
    fun `M be a DeterministicSampler W class hierarchy`() {
        assertThat(SessionReplaySampler(50f, 20f)).isInstanceOf(DeterministicSampler::class.java)
    }

    @Test
    fun `M return same result W sample() {same sessionId, multiple calls}`(forge: Forge) {
        val sampler = SessionReplaySampler(
            configuredSampleRate = forge.aFloat(min = 1f, max = 100f),
            sessionSampleRate = forge.aFloat(min = 1f, max = 100f)
        )
        val sessionId = forge.getForgery<UUID>().toString()
        assertThat(sampler.sample(sessionId)).isEqualTo(sampler.sample(sessionId))
    }

    @Test
    fun `M sample all W sample() {configuredSampleRate 100, sessionSampleRate null}`() {
        val sampler = SessionReplaySampler(100f, null)
        repeat(100) { assertThat(sampler.sample(UUID.randomUUID().toString())).isTrue() }
    }

    @Test
    fun `M sample none W sample() {configuredSampleRate 0}`(forge: Forge) {
        val sampler = SessionReplaySampler(0f, forge.aFloat(min = 1f, max = 100f))
        repeat(100) { assertThat(sampler.sample(UUID.randomUUID().toString())).isFalse() }
    }

    @Test
    fun `M sample none W sample() {sessionSampleRate 0}`(forge: Forge) {
        val sampler = SessionReplaySampler(forge.aFloat(min = 1f, max = 100f), 0f)
        repeat(100) { assertThat(sampler.sample(UUID.randomUUID().toString())).isFalse() }
    }
}
