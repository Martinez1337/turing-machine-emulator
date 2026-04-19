package turingmachine

class TuringMachine(
    val startingState: String,
    val acceptedState: String,
    val rejectedState: String,
    val transitions: Collection<TransitionFunction>,
) {
    fun initialSnapshot(input: String): Snapshot {
        return Snapshot(startingState, Tape(input))
    }

    fun simulateStep(snapshot: Snapshot): Snapshot {
        val currentChar = snapshot.tape.content[snapshot.tape.position]
        val transitionFunc =
            transitions.find {
                it.state == snapshot.state && it.symbol == currentChar
            }

        if (transitionFunc == null) {
            snapshot.state = rejectedState
            return snapshot
        }

        return snapshot.applyTransition(transitionFunc.transition)
    }

    fun simulate(initialString: String): Sequence<Snapshot> =
        sequence {
            var currSnap = initialSnapshot(initialString)
            yield(currSnap)

            while (currSnap.state != acceptedState && currSnap.state != rejectedState) {
                currSnap = simulateStep(currSnap)
                yield(currSnap)
            }
        }

    class Snapshot(
        var state: String,
        var tape: Tape,
    ) {
        fun applyTransition(transition: Transition): Snapshot {
            tape = tape.applyTransition(transition.newSymbol, transition.move)
            state = transition.newState
            return this
        }

        fun copy(): Snapshot = Snapshot(state, tape.copy())

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Snapshot) return false

            return state == other.state && tape == other.tape
        }

        override fun hashCode(): Int {
            var result = state.hashCode()
            result = 47 * result + tape.hashCode()
            return result
        }

        override fun toString(): String {
            val sb = StringBuilder()
            sb.append("State: $state\n")
            sb.append("$tape\n")

            return sb.toString()
        }
    }

    class Tape(
        initialStr: String,
    ) {
        private var tape: CharArray
        private var headPos: Int

        private var minNonBlank: Int = -1
        private var maxNonBlank: Int = -1

        init {
            val capacity = maxOf(initialStr.length * 2, BASE_CAPACITY)

            tape = CharArray(capacity) { BLANK }
            headPos = capacity / 4

            initializeTape(initialStr)
        }

        val content: CharArray
            get() {
                val start = logicalStart()
                val end = logicalEnd()
                return tape.copyOfRange(start, end + 1)
            }

        val position: Int
            get() = headPos - logicalStart()

        private constructor(
            tape: CharArray,
            headPos: Int,
            minNonBlank: Int,
            maxNonBlank: Int,
        ) : this("") {
            this.tape = tape.copyOf()
            this.headPos = headPos
            this.minNonBlank = minNonBlank
            this.maxNonBlank = maxNonBlank
        }

        fun applyTransition(
            char: Char,
            move: TapeTransition,
        ): Tape {
            tape[headPos] = char
            updateBounds(headPos, char)

            when (move) {
                TapeTransition.Left -> headPos--
                TapeTransition.Right -> headPos++
                TapeTransition.Stay -> {}
            }

            ensureCapacity()
            return this
        }

        fun copy(): Tape = Tape(tape, headPos, minNonBlank, maxNonBlank)

        private fun initializeTape(string: String) {
            var firstFound = false
            for (i in string.indices) {
                val c = string[i]
                tape[headPos + i] = c
                if (c != BLANK) {
                    if (!firstFound) {
                        minNonBlank = headPos + i
                        firstFound = true
                    }
                    maxNonBlank = headPos + i
                }
            }
        }

        private fun logicalStart(): Int = if (minNonBlank == -1) headPos else minOf(headPos, minNonBlank)

        private fun logicalEnd(): Int = if (maxNonBlank == -1) headPos else maxOf(headPos, maxNonBlank)

        private fun ensureCapacity() {
            if (headPos in tape.indices) return

            val newCapacity = tape.size * 2
            val newTape = CharArray(newCapacity) { BLANK }

            if (headPos < 0) {
                val offset = tape.size / 2
                System.arraycopy(tape, 0, newTape, offset, tape.size)
                headPos += offset
                if (minNonBlank != -1) minNonBlank += offset
                if (maxNonBlank != -1) maxNonBlank += offset
            } else {
                System.arraycopy(tape, 0, newTape, 0, tape.size)
            }

            tape = newTape
        }

        private fun updateBounds(
            index: Int,
            char: Char,
        ) {
            if (char != BLANK) {
                if (minNonBlank == -1 || index < minNonBlank) minNonBlank = index
                if (maxNonBlank == -1 || index > maxNonBlank) maxNonBlank = index
            } else {
                if (index == minNonBlank) {
                    var found = false
                    for (i in minNonBlank..maxNonBlank) {
                        if (tape[i] != BLANK) {
                            minNonBlank = i
                            found = true
                            break
                        }
                    }
                    if (!found) {
                        minNonBlank = -1
                        maxNonBlank = -1
                    }
                } else if (index == maxNonBlank) {
                    var found = false
                    for (i in maxNonBlank downTo minNonBlank) {
                        if (tape[i] != BLANK) {
                            maxNonBlank = i
                            found = true
                            break
                        }
                    }
                    if (!found) {
                        minNonBlank = -1
                        maxNonBlank = -1
                    }
                }
            }
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Tape) return false
            return this.position == other.position && this.content.contentEquals(other.content)
        }

        override fun hashCode(): Int {
            var result = position
            result = 31 * result + content.contentHashCode()
            return result
        }

        override fun toString(): String {
            val sb = StringBuilder()

            for (c in content) {
                sb.append(if (c == BLANK) '_' else c).append(' ')
            }
            sb.append('\n')

            for (i in 0..<position) {
                sb.append("  ")
            }
            sb.append('^')

            return sb.toString()
        }

        companion object {
            private const val BASE_CAPACITY = 32
        }
    }
}
