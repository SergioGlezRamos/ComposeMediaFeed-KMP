package com.composemediafeed.core.model

import platform.Foundation.NSDiacriticInsensitiveSearch
import platform.Foundation.NSString
import platform.Foundation.stringByFoldingWithOptions

@Suppress("CAST_NEVER_SUCCEEDS")
internal actual fun String.withoutDiacritics(): String =
    (this as NSString).stringByFoldingWithOptions(NSDiacriticInsensitiveSearch, locale = null)
