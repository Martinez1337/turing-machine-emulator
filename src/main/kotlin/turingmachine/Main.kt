package turingmachine

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.ProgramResult
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.optional
import com.github.ajalt.clikt.parameters.options.check
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.double
import com.github.ajalt.clikt.parameters.types.file
import java.io.File

class TuringMachineApp : CliktCommand() {
    private val machineDefFile by argument(help = "Путь к файлу описания Машины Тьюринга")
        .file(mustExist = true, canBeDir = false, mustBeReadable = true)

    private val inputFile by argument(help = "Путь к файлу с входным словом (опционально)")
        .file(mustExist = true, canBeDir = false, mustBeReadable = true)
        .optional()

    private val isAuto: Boolean by option("--auto", help = "Автоматический режим выполнения").flag()

    private val delaySeconds: Double by option("--delay", help = "Задержка между шагами в секундах")
        .double()
        .default(0.5)
        .check("Задержка не может быть отрицательной") { delaySeconds > 0 }

    private val whiteSpace = Regex("\\s+")

    override fun run() {
        // Подготовка
        val inputWord =
            try {
                getInputWord()
            } catch (e: Exception) {
                echo("Ошибка ввода: ${e.message}", err = true)
                throw ProgramResult(1)
            }

        val tm =
            try {
                parseMachineFile(machineDefFile)
            } catch (e: Exception) {
                echo("Ошибка при чтении конфигурации машины: ${e.message}", err = true)
                return
            }

        printStartingInfo(inputWord)

        // Старт симуляции
        val seq = tm.simulate(inputWord)
        var finalSnapshot: TuringMachine.Snapshot? = null

        for (snapshot in seq) {
            echo(snapshot.toString())
            finalSnapshot = snapshot
            if (tm.isStoppedState(snapshot)) {
                break
            }
            if (isAuto) {
                Thread.sleep((delaySeconds * 1000).toLong())
            } else {
                echo("Нажмите Enter для следующего шага...", trailingNewline = false)
                readlnOrNull()
            }
        }

        printResults(finalSnapshot, tm)
    }

    private fun printStartingInfo(inputWord: String) {
        echo("\n--- Запуск Машины Тьюринга ---")
        echo("Входное слово: '$inputWord'")
        echo("Режим: ${if (isAuto) "Авто (задержка ${delaySeconds}с)" else "Пошаговый (Enter)"}\n")
    }

    private fun printResults(
        finalSnapshot: TuringMachine.Snapshot?,
        tm: TuringMachine,
    ) {
        echo("\n--- Исполнение завершено ---")
        if (finalSnapshot != null) {
            when {
                tm.isAcceptedState(finalSnapshot) -> echo("Результат: Accepted (Слово принято)")
                tm.isRejectedState(finalSnapshot) -> echo("Результат: Rejected (Слово отвергнуто)")
                else -> echo("Машина остановилась в неизвестном состоянии: ${finalSnapshot.state}")
            }
        }
    }

    private fun getInputWord(): String {
        val rawInput =
            if (inputFile != null) {
                inputFile!!.readLines().firstOrNull { it.isNotBlank() }?.trim()
            } else {
                echo("Введите входное слово:")
                readlnOrNull()?.trim()
            }

        print("rawInput = $rawInput")

        if (rawInput == null) throw IllegalArgumentException("Ввод не может быть пустым")
        return rawInput
    }

    private fun parseMachineFile(file: File): TuringMachine {
        var start = ""
        var accept = ""
        var reject = ""
        var blankStr = "_"
        val transitions = mutableListOf<TransitionFunction>()

        file.forEachLine { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@forEachLine
            when {
                trimmed.startsWith("start:") -> start = trimmed.substringAfter("start:").trim()
                trimmed.startsWith("accept:") -> accept = trimmed.substringAfter("accept:").trim()
                trimmed.startsWith("reject:") -> reject = trimmed.substringAfter("reject:").trim()
                trimmed.startsWith("blank:") -> blankStr = trimmed.substringAfter("blank:").trim()
                else -> transitions.add(parseTransitionFunc(trimmed, blankStr))
            }
        }

        if (start.isEmpty() || accept.isEmpty() || reject.isEmpty()) {
            throw IllegalArgumentException("В файле отсутствуют обязательные поля: start, accept или reject")
        }

        return TuringMachine(start, accept, reject, transitions)
    }

    private fun parseTransitionFunc(
        line: String,
        blankStr: String,
    ): TransitionFunction {
        val parts = line.split(whiteSpace)
        if (parts.size < 6 || parts[2] != "->") {
            throw IllegalArgumentException("Некорректный формат строки перехода: $line")
        }

        val state = parts[0]
        val symbolStr = parts[1]
        val newState = parts[3]
        val newSymbolStr = parts[4]
        val moveStr = parts[5]

        val symbol = if (symbolStr == blankStr) BLANK else symbolStr.first()
        val newSymbol = if (newSymbolStr == blankStr) BLANK else newSymbolStr.first()

        val move =
            when (moveStr) {
                "<" -> TapeTransition.Left
                ">" -> TapeTransition.Right
                "^" -> TapeTransition.Stay
                else -> throw IllegalArgumentException("Неизвестное направление сдвига: $moveStr")
            }

        return TransitionFunction(state, symbol, move, newSymbol, newState)
    }
}

fun main(args: Array<String>) = TuringMachineApp().main(args)
