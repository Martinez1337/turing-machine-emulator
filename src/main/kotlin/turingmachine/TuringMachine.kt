package turingmachine

class TuringMachine(
    startingState: String,
    acceptedState: String,
    rejectedState: String,
    transitions: Collection<TransitionFunction>,
) {
    class Snapshot(
        val state: String,
        val tape: Tape,
    )

    class Tape
}
