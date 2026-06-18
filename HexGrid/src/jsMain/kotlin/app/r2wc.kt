@file:JsModule("@r2wc/react-to-web-component")
@file:JsNonModule

package app

import kotlinx.browser.window

@JsName("default")
external fun r2wc(ReactComponent: dynamic, options: dynamic): () -> dynamic