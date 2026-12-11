package com.carmabs.emanate.core.utils

/**
 * Created by Carlos Mateo Benito on 12/10/2026.
 *
 * Utility functions of Emanate, grouped by theme, so they can be found by writing `EmaUtils.`. Other modules add their
 * own functions to the themes, under the name of their platform: for example `EmaUtils.Preview.Compose` in
 * emanate-compose.
 *
 * <p>
 * Copyright (c) 2026 by Carmabs. All rights reserved.
 * </p>
 *
 * @author <a href=“mailto:apps.carmabs@gmail.com”>Carlos Mateo Benito</a>
 */
object EmaUtils {

    /**
     * Flow utilities.
     */
    val Flows: EmaFlowUtils = EmaFlowUtils

    /**
     * Utilities of the previews: `EmaUtils.Preview.Compose` in emanate-compose.
     */
    val Preview: EmaPreviewUtils = EmaPreviewUtils
}
