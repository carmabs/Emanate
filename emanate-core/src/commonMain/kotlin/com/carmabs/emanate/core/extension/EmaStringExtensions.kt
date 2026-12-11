package com.carmabs.emanate.core.extension

import com.carmabs.emanate.core.constants.STRING_EMPTY

/*
 * Created by Carlos Mateo Benito on 2019-11-24.
 *
 * <p>
 * Copyright (c) 2019 by Carmabs. All rights reserved.
 * </p>
 *
 * @author <a href=“mailto:apps.carmabs@gmail.com”>Carlos Mateo Benito</a>
 */

/**
 * Returns the string, or [defaultValue] if it is null.
 */
fun String?.toNonNull(defaultValue: String = STRING_EMPTY): String = this ?: defaultValue
