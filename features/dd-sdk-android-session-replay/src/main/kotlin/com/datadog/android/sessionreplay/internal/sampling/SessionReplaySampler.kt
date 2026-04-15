/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.android.sessionreplay.internal.sampling

import com.datadog.android.core.sampling.DeterministicSampler
import com.datadog.android.internal.sampling.SessionSamplingIdProvider

/**
 * A [DeterministicSampler] for Session Replay, keyed on the RUM session ID.
 *
 * The SR sample rate is rebased against the RUM session sample rate when available:
 *
 * ```
 * rebasedRate = configuredSampleRate * sessionSampleRate / 100
 * ```
 *
 * Falls back to [configuredSampleRate] when [sessionSampleRate] is null or 100.
 *
 * @param configuredSampleRate The Session Replay sample rate configured at SDK initialization.
 * @param sessionSampleRate The RUM session sample rate. Null if no RUM session is active.
 */
internal class SessionReplaySampler(
    private val configuredSampleRate: Float,
    private val sessionSampleRate: Float?
) : DeterministicSampler<String>(
    idConverter = SessionSamplingIdProvider::provideId,
    sampleRateProvider = {
        if (sessionSampleRate != null &&
            sessionSampleRate >= 0f &&
            sessionSampleRate < DeterministicSampler.SAMPLE_ALL_RATE
        ) {
            (configuredSampleRate * sessionSampleRate / DeterministicSampler.SAMPLE_ALL_RATE)
                .coerceAtMost(DeterministicSampler.SAMPLE_ALL_RATE)
        } else {
            configuredSampleRate
        }
    }
)
