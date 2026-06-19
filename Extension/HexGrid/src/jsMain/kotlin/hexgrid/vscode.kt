package hexgrid


private external fun acquireVsCodeApi(): WebviewApi<dynamic>

val vscodeApi: WebviewApi<dynamic> by lazy { acquireVsCodeApi() }

external interface WebviewApi<T> {
    fun postMessage(message: Any)

    fun getState(): T?

    fun setState(newState: T): T
}