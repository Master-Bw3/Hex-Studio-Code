package hextools

internal fun obj(builder: dynamic.() -> Unit) {
    val jsObj = js("{}")
    jsObj.builder()
    return jsObj
}