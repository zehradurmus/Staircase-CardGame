package entity
/**
 * Represents the players.
 *
 * @property name The name of the player
 * @property score The score of the player which is initialized as 0.
 * @property hasDestroyedCard A boolean valúe that stores whether the player has destroyed
 * a card in their turn
 * @property hasMadeMove A boolean value that shows whether the player has made a move
 * @property hand The mutable list of strings that indicate the cards the player currently has
 * @property collectPile The mutable list of strings that show the collected cards of the player
 */
class Player (
    val name: String,
    var score: Int = 0,
    var hasDestroyedCard: Boolean = false,
    var hasMadeMove: Boolean = false,
    val hand: MutableList<Card> = mutableListOf(),
    val collectPile: MutableList<Card> = mutableListOf()
)