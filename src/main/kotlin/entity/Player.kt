package entity

class Player (
    val name: String,
    var score: Int = 0,
    var hasDestroyedCard: Boolean = false,
    var hasMadeMove: Boolean = false,
    val hand: MutableList<Card> = mutableListOf(),
    val collectPile: MutableList<Card> = mutableListOf()
)