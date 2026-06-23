package hexparser

import com.github.h0tk3y.betterParse.combinators.*
import com.github.h0tk3y.betterParse.combinators.map
import com.github.h0tk3y.betterParse.combinators.optional
import com.github.h0tk3y.betterParse.grammar.Grammar
import com.github.h0tk3y.betterParse.lexer.literalToken
import com.github.h0tk3y.betterParse.lexer.regexToken
import com.github.h0tk3y.betterParse.parser.Parser

sealed interface HexExpression

sealed interface Statement

sealed interface Iota : HexExpression {
    data class Pattern(val direction: HexDir, val angles: String) : Iota
    data class Action(val name: String, val value: ActionValue?) : Iota, Statement
}

data class Program(val statements: List<Statement>) : HexExpression

sealed interface ActionValue : HexExpression {
    data class Number(val number: Double) : ActionValue
    data class String(val value: kotlin.String) : ActionValue
}


sealed interface Embed : Statement {
    val iota: Iota

    data class Plain(override val iota: Iota): Embed
}

enum class HexDir {
    NORTH_EAST,
    EAST,
    SOUTH_EAST,
    SOUTH_WEST,
    WEST,
    NORTH_WEST
}

class HexParser : Grammar<Program>() {

    // --Token Definitions-- //

    private val space by literalToken(" ", ignore = true)
    private val whiteSpace by literalToken("\\s+", ignore = true)
    private val newLine by regexToken("\\n")
    private val comment by regexToken("//.*?(?=\\n|$)", ignore = true)

    // HexPattern
    private val northEast by literalToken("NORTH_EAST")
    private val east by literalToken("EAST")
    private val southEast by literalToken("SOUTH_EAST")
    private val southWest by literalToken("SOUTH_WEST")
    private val west by literalToken("WEST")
    private val northWest by literalToken("NORTH_WEST")

    private val patternSignature by regexToken("[qweasd]+")

    // Action
    private val identifier by regexToken("[A-Za-z][A-Za-z0-9']*")
    private val numericStartingIdentifier by regexToken("-?\\\\d+[A-Za-z0-9']*")

    private val valuePrefix by literalToken(":")

    // Number
    private val integer by regexToken("\\d+")
    private val dot by regexToken("\\.")
    private val exponent by regexToken("[eE]")
    private val minus by regexToken("-")


    // embed
    private val plainEmbedStart by literalToken("<")
    private val plainEmbedEnd by literalToken(">")

    // --Parsers-- //

    // Number
    private val exponentPart = -exponent and integer
    private val floatingPointPart = -dot and optional(integer)
    private val onlyFloatingPart = -dot and integer
    private val positiveNumber: Parser<Double> = ((integer and optional(floatingPointPart))
        .map { (int, floatPart) ->
            int.text + (floatPart?.let { ".${it.text}" } ?: "")
        } or
            (onlyFloatingPart map { ".${it.text}" }) and
            optional(exponentPart map { "e${it.text}" }))
        .map { (p1, p2) ->
            (p1 + (p2 ?: "")).toDouble()
        }
    val number: Parser<Double> = (optional(minus) and positiveNumber)
        .map { (m, num) -> if (m != null) -num else num }

    // HexPattern
    val hexAngleParser by (northEast or east or southEast or southWest or west or northWest)
        .use { HexDir.valueOf(text) }

    val hexPatternParser by (hexAngleParser and optional(patternSignature))
        .use { Iota.Pattern(t1, t2?.text ?: "") }

    // Action
    val actionValueParser by
    ((numericStartingIdentifier or identifier)
        .use { ActionValue.String(text) }) or (number.map { ActionValue.Number(it) })

    val prefixedActionValueParser by skip(valuePrefix) and actionValueParser

    val actionNameParser by
    (identifier and skip(optional(space))) and separatedTerms(
        numericStartingIdentifier or identifier,
        space,
        true
    ) use {
        (listOf(t1.text) + t2.map { it.text }).joinToString(" ").trim()
    }

    val actionParser by (actionNameParser and optional(prefixedActionValueParser))
        .use { Iota.Action(t1, t2) }

    // Iota
    val iotaParser by hexPatternParser or actionParser

    // Embed
    val plainEmbedParser by (skip(plainEmbedStart) and iotaParser and skip(plainEmbedEnd))
        .map { Embed.Plain(it) }

    val embedParser by plainEmbedParser

    // Statement
    val statementParser by embedParser or actionParser

    // Program
    val programParser by separatedTerms(optional(statementParser), newLine, true) use { Program(this.filterNotNull()) }

    override val rootParser by programParser
}











