package com.carmabs.emanate.core.sideeffect

import com.carmabs.emanate.core.error.EmaError
import com.carmabs.emanate.core.error.EmaErrorPolicy
import com.carmabs.emanate.core.error.reportError
import com.carmabs.emanate.core.extension.qualifiedNameOrSimpleName
import com.carmabs.emanate.core.extension.toNonNull
import com.carmabs.emanate.core.model.EmaConfiguration
import com.carmabs.emanate.core.model.reflection.Reflection
import kotlin.time.TimeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Created by Carlos Mateo Benito on 16/8/22.
 *
 * Launches the work of a side effect, applying the error policy and the side effect listener of the [configuration].
 *
 * <p>
 * Copyright (c) 2022 by Carmabs. All rights reserved.
 * </p>
 *
 * @param container class that launches the side effect. It is reported in [Reflection]
 * @param logName name reported in [Reflection]. If it is null, "sideEffect" is used
 * @param configuration configuration applied
 * @param output what the action has launched, given to the side effect listener when it succeeds
 * @param action function launched
 *
 * @author <a href=“mailto:apps.carmabs@gmail.com”>Carlos Mateo Benito</a>
 */
internal fun CoroutineScope.launchSideEffect(
    container: Any,
    logName: String?,
    configuration: EmaConfiguration,
    output: (() -> SideEffectOutput)?,
    action: suspend () -> Unit
): Job = launch {
    // Only created if the listener or an error needs it
    val reflection by lazy {
        Reflection(
            containerClassName = container::class.simpleName.toNonNull(),
            containerClassQualifiedName = container::class.qualifiedNameOrSimpleName,
            name = logName ?: "sideEffect"
        )
    }
    val start = TimeSource.Monotonic.markNow()
    try {
        action()
        configuration.sideEffectListener?.onSuccess(
            reflection,
            output?.invoke() ?: SideEffectOutput(),
            start.elapsedNow()
        )
    } catch (e: Throwable) {
        // A cancellation is not an error: it must be propagated to keep the coroutine cancellable
        if (e is CancellationException) {
            throw e
        }

        val error = EmaError(reflection, e)
        configuration.sideEffectListener?.onError(error, start.elapsedNow())
        if (configuration.errorPolicy is EmaErrorPolicy.Throw) {
            throw e
        }

        configuration.reportError(error)
    } finally {
        configuration.sideEffectListener?.onFinish(reflection, start.elapsedNow())
    }
}
