package entity
import java.util.Stack
/**
 * Represents the entire state of a "CardStairsGame".
 *
 * This class holds all the necessary components for a game, including the players,
 * staircase, card piles, and turn information.
 *
 * @property players The list of player objects participating in the game.
 * @property currentPlayer The index (0 or 1) in the indicating whose turn it is.
 * @property staircase The 15 card positions that form the staircase. Each position is
 * represented as a stack of cards.
 * @property lastCardRemoved A boolean value that shows whether the last card was removed from the
 * staricase
 * @property actionLog A mutable list of strings that record each action taken
 * during the game for logging purposes.
 * @property drawPile The stack of cards from which players draw.
 * @property discardPile The stack of cards where players discard or destroy cards.
 */
class CardStairsGame () {
            val players: MutableList<Player> = mutableListOf()
            var currentPlayer: Int = 0
            val staircase: Array<Stack<Card>> = Array(5) { Stack<Card>() }
            var lastCardRemoved: Boolean = false
            val actionLog: MutableList<String> = mutableListOf()
            val drawPile: Stack<Card> = Stack()
            val discardPile: Stack<Card> = Stack()
}