package hexparser

import com.github.h0tk3y.betterParse.combinators.*
import com.github.h0tk3y.betterParse.combinators.map
import com.github.h0tk3y.betterParse.combinators.optional
import com.github.h0tk3y.betterParse.grammar.Grammar
import com.github.h0tk3y.betterParse.lexer.literalToken
import com.github.h0tk3y.betterParse.lexer.regexToken
import com.github.h0tk3y.betterParse.parser.Parser

sealed interface HexExpression

data class Action(val name: String, val value: ActionValue?) : HexExpression
data class Program(val statements: List<HexExpression>) : HexExpression

sealed interface ActionValue : HexExpression {
    data class Number(val number: Double) : ActionValue
    data class String(val value: kotlin.String) : ActionValue
}

class HexParser : Grammar<Program>() {

    // --Token Definitions-- //

    private val space by literalToken(" ", ignore = true)
    private val whiteSpace by literalToken("\\s+", ignore = true)
    private val newLine by literalToken("\n")

    private val identifier by regexToken("[A-Za-z][A-Za-z0-9']*")
    private val numericStartingIdentifier by regexToken("-?\\\\d+[A-Za-z0-9']*")

    private val valuePrefix by literalToken(":")

    // Number
    private val integer by regexToken("\\d+")
    private val dot by regexToken("\\.")
    private val exponent by regexToken("[eE]")
    private val minus by regexToken("-")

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

    // hexxyApi.Action
    val actionValueParser by
    ((numericStartingIdentifier or identifier)
        .use { ActionValue.String(text) }) or (number.map { ActionValue.Number(it) })

    val prefixedActionValueParser by skip(valuePrefix and optional(whiteSpace)) and actionValueParser

    val actionNameParser by
    (identifier and skip(optional(space))) and separatedTerms(
        numericStartingIdentifier or identifier,
        space,
        true
    ) use {
        (listOf(t1.text) + t2.map { it.text }).joinToString(" ").trim()
    }

    val actionParser by (actionNameParser and optional(prefixedActionValueParser))
        .use { Action(t1, t2) }

    // Program
    val programParser by separatedTerms(actionParser, newLine, true) use { Program(this) }

    override val rootParser by programParser
}