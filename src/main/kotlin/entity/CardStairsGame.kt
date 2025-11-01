package entity
import java.util.Stack

class CardStairsGame () {
            val players: MutableList<Player> = mutableListOf()
            var currentPlayer: Int = 0
            val staircase: Array<Stack<Card>> = Array(15)
            var lastCardRemoved: Boolean = false
            val actionLog: MutableList<String> = mutableListOf()
            val drawPile: Stack<Card> = Stack()
            val discardPile: Stack<Card> = Stack()
}