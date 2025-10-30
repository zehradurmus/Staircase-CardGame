package entity

class CardStairsGame () {
            val players: MutableList<Player> = mutableListOf()
            var currentPlayer: Int = 0
            val staircase: MutableList<Card> = mutableListOf()
            var lastCardRemoved: Boolean = false
            val actionLog: MutableList<String> = mutableListOf()
            val drawPile: Stack<Card> = Stack()
            val discardPile: Stack<Card> = Stack()
}