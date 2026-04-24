package turingmachine

class TuringMachine(
    private val startingState: String,
    private val acceptedState: String,
    private val rejectedState: String,
    transitions: Collection<TransitionFunction>,
) {
    private val transitionsMap: Map<Pair<String, Char>, TransitionFunction> =
        transitions.associateBy { it.state to it.symbol }

    fun initialSnapshot(input: String): Snapshot {
        return Snapshot(startingState, Tape(input))
    }

    fun simulateStep(snapshot: Snapshot): Snapshot {
        val currentChar = snapshot.tape.currentSymbol()
        val transitionFunc =
            transitionsMap[snapshot.state to currentChar]
                ?: return Snapshot(rejectedState, snapshot.tape)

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

    fun isAcceptedState(snapshot: Snapshot): Boolean = snapshot.state == acceptedState

    fun isRejectedState(snapshot: Snapshot): Boolean = snapshot.state == rejectedState

    fun isStoppedState(snapshot: Snapshot): Boolean = isAcceptedState(snapshot) || isRejectedState(snapshot)

    class Snapshot(
        val state: String,
        val tape: Tape,
    ) {
        fun applyTransition(transition: Transition): Snapshot {
            val newTape = tape.applyTransition(transition.newSymbol, transition.move)
            return Snapshot(transition.newState, newTape)
        }

        fun copy(): Snapshot = Snapshot(state, tape.copy())

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Snapshot) return false

            return state == other.state && tape == other.tape
        }

        override fun hashCode(): Int = 47 * state.hashCode() + tape.hashCode()

        override fun toString(): String = "State: $state\n$tape\n"
    }

    class Tape(
        initialStr: String,
    ) {
        private val left: ArrayDeque<Char> = ArrayDeque()
        private var head: Char = BLANK
        private val right: ArrayDeque<Char> = ArrayDeque()

        private var nonBlanksLeft = 0
        private var nonBlanksRight = 0

        init {
            if (initialStr.isEmpty()) {
                head = BLANK
            } else {
                head = initialStr[0]
                for (i in 1 until initialStr.length) {
                    right.addLast(initialStr[i])
                    nonBlanksRight++
                }
            }
        }

        val content: CharArray
            get() {
                val result = CharArray(left.size + 1 + right.size)
                var idx = 0
                left.forEach { result[idx++] = it }
                result[idx++] = head
                right.forEach { result[idx++] = it }
                return result
            }

        val position: Int
            get() = left.size

        private constructor(
            left: ArrayDeque<Char>,
            head: Char,
            right: ArrayDeque<Char>,
            nonBlanksLeft: Int,
            nonBlanksRight: Int,
        ) : this("") {
            this.left.addAll(left)
            this.head = head
            this.right.addAll(right)
            this.nonBlanksLeft = nonBlanksLeft
            this.nonBlanksRight = nonBlanksRight
        }

        fun currentSymbol(): Char = head

        fun applyTransition(
            char: Char,
            move: TapeTransition,
        ): Tape {
            head = char

            when (move) {
                TapeTransition.Left -> {
                    right.addFirst(head)
                    if (head != BLANK) nonBlanksRight++

                    head =
                        if (left.isEmpty()) {
                            BLANK
                        } else {
                            val c = left.removeLast()
                            if (c != BLANK) nonBlanksLeft--
                            c
                        }
                }
                TapeTransition.Right -> {
                    left.addLast(head)
                    if (head != BLANK) nonBlanksLeft++

                    head =
                        if (right.isEmpty()) {
                            BLANK
                        } else {
                            val c = right.removeFirst()
                            if (c != BLANK) nonBlanksRight--
                            c
                        }
                }
                TapeTransition.Stay -> {}
            }

            // Амортизированная очистка
            trimEdges()

            return this
        }

        fun copy(): Tape = Tape(ArrayDeque(left), head, ArrayDeque(right), nonBlanksLeft, nonBlanksRight)

        private fun trimEdges() {
            while (left.isNotEmpty() && left.first() == BLANK && nonBlanksLeft == 0) {
                left.removeFirst()
            }
            while (right.isNotEmpty() && right.last() == BLANK && nonBlanksRight == 0) {
                right.removeLast()
            }
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Tape) return false
            return this.position == other.position && this.content.contentEquals(other.content)
        }

        override fun hashCode(): Int = 31 * position + content.contentHashCode()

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
    }
}
