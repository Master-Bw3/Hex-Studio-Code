import hextools.renderer.DEFAULT_PATTERN_TYPE
import hextools.renderer.HexPattern
import hextools.renderer.PATTERN_TYPES
import hexxyApi.HexxyRegistry
import hexxyApi.Identifier
import js.uri.encodeURIComponent
import vscode.CancellationToken
import vscode.Disposable
import vscode.Event
import vscode.EventEmitter
import vscode.ExtensionContext
import vscode.RevealOptions
import vscode.TreeDataProvider
import vscode.TreeItem
import vscode.TreeItemCollapsibleState
import vscode.TreeView
import vscode.Uri
import kotlin.collections.toTypedArray
import kotlin.js.Promise

class PatternsTreeViewProvider(
    val workspaceRoot: String?,
    override val resolveTreeItem: ((item: TreeItem, element: HexExpressionTreeItem?, token: CancellationToken) -> Any?)? = null,
) : TreeDataProvider<HexExpressionTreeItem?> {

    override val getParent = { element: HexExpressionTreeItem? ->
        element?.parent
    }

    private val onDidChangeTreeDataEmitter =
        EventEmitter<HexExpressionTreeItem?>()

    override var onDidChangeTreeData: Event<Any?>? =
        onDidChangeTreeDataEmitter.event.asDynamic()

    var items: List<HexExpressionTreeItem> = emptyList()
        set(value) {
            field = value
            refresh()
        }

    override fun getTreeItem(element: HexExpressionTreeItem?): Any? {
        return element
    }

    override fun getChildren(element: HexExpressionTreeItem?): Promise<Array<HexExpressionTreeItem>> {
        return if (element == null) {
            Promise.resolve(items.toTypedArray())
        } else {
            Promise.resolve(element.children.toTypedArray())
        }
    }

    fun getSelectedPatternIndices(treeView: TreeView<HexExpressionTreeItem?>): List<Int> {
        return treeView.selection.mapNotNull { it?.patternIndex }
    }

    fun setSelectedPatterns(treeView: TreeView<HexExpressionTreeItem?>, patternIndices: List<Int>) {
        if (!treeView.visible) return

        val nodesToSelect = items.flatMap { item -> item.getNodesBy { patternIndices.contains(it.patternIndex) } }
        val shouldExpand = (patternIndices.size == 1)

        nodesToSelect.forEach { treeView.reveal(it, RevealOptions(select = true, expand = shouldExpand, focus = false)) }
    }


    private fun refresh() {
        onDidChangeTreeDataEmitter.fire(null)
    }

    companion object {
        fun register(context: ExtensionContext): Pair<PatternsTreeViewProvider, Disposable> {
            val folders = vscode.workspace.workspaceFolders
            val rootPath = if (!folders.isNullOrEmpty()) folders[0].uri.fsPath else null
            val provider = PatternsTreeViewProvider(rootPath)
            return provider to vscode.window.registerTreeDataProvider(
                "patterns",
                PatternsTreeViewProvider(rootPath),
            )
        }
    }
}

class HexExpressionTreeItem(
    val parent: HexExpressionTreeItem?,
    override val children: MutableList<HexExpressionTreeItem>,
    val patternIndex: Int,
    val considered: Boolean,
    iconPath: Uri,
    label: String,
    collapsibleState: TreeItemCollapsibleState
) :
    TreeItem(label, collapsibleState), TreeItemNode {

    init {
        this.iconPath = iconPath
        this.label = label
        this.collapsibleState = collapsibleState
        tooltip = this.label
        description = ""
    }

    fun getNodesBy(selector: (HexExpressionTreeItem) -> Boolean): List<HexExpressionTreeItem> {
        val nodes = mutableListOf<HexExpressionTreeItem>()
        getNodesByRec(selector, nodes::add)
        return nodes
    }

    private fun getNodesByRec(selector: (HexExpressionTreeItem) -> Boolean, addNode: (HexExpressionTreeItem) -> Unit) {
        if (selector(this)) {
            addNode(this)
        }
        children.forEach { it.getNodesByRec(selector, addNode) }
    }

    companion object
}


private interface TreeItemNode {
    val children: MutableList<HexExpressionTreeItem>
}

fun HexExpressionTreeItem.Companion.fromPatternList(
    patterns: List<HexPattern>,
    hexxyRegistry: HexxyRegistry
): List<HexExpressionTreeItem> {
    val introspection = hexxyRegistry.actions[Identifier("hexcasting", "open_paren")]!!
    val retrospection = hexxyRegistry.actions[(Identifier("hexcasting", "close_paren"))]!!
    val consideration = hexxyRegistry.actions[(Identifier("hexcasting", "escape"))]!!

    val startNode = object : TreeItemNode {
        override val children = mutableListOf<HexExpressionTreeItem>()
    }

    val nodeStack: ArrayDeque<TreeItemNode> = ArrayDeque(listOf(startNode))
    var introspectionDepth = 0
    var considered = false
    for ((index, pattern) in patterns.withIndex()) {
        val isIntro = pattern.anglesSignature() == introspection.signature
        val isRetro = pattern.anglesSignature() == retrospection.signature
        val isConsideration = pattern.anglesSignature() == consideration.signature

        val collapsibleState = if (isIntro && !considered) {
            TreeItemCollapsibleState.Expanded
        } else {
            TreeItemCollapsibleState.None
        }

        val color = if (considered) {
            PATTERN_TYPES.Escaped.color
        } else {
            DEFAULT_PATTERN_TYPE.color
        }

        val icon = pattern.toSvg(color)

        val iconDataUrl =
            "data:image/svg+xml;charset=utf-8," + encodeURIComponent(icon)
        val treeItem = HexExpressionTreeItem(
            nodeStack.last() as? HexExpressionTreeItem,
            mutableListOf(),
            index,
            considered,
            Uri.parse(iconDataUrl),
            pattern.asString { hexxyRegistry.getActionBySignature(it) },
            collapsibleState
        )


        if (isRetro && !considered && introspectionDepth > 0) {
            introspectionDepth--
            nodeStack.removeLast()
        }

        nodeStack.last().children.add(treeItem)

        if (isIntro && !considered) {
            introspectionDepth++
            nodeStack.addLast(treeItem)
        } else if (!considered && isConsideration) {
            considered = true
        } else if (considered && !isConsideration) {
            considered = false
        }
    }

    return startNode.children
}







