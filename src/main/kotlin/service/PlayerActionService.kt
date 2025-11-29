package service

import entity.*
import java.util.Stack

/**
 *Manages the player actions within the game. Like combining, discarding, destroying and drawing cards.
 * It also updates the player states.
 *
 * @param rootService The central service hub for accessing other services and entities
 */
class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Combines a card from the player's hand and a card on the  staircase.
     * The suits or values of the cards should match, the player should not have already made a move
     * or destroyed a card.
     *
     *@param handCard The card that is on the player's hand
     *@param staircaseCard The card that is on the staircase
     *@throws IllegalArgumentException if the move is invalied
     * @throws IllegalArgumentException if the player doesn't have a hand card
     */
    fun combineCard(handCard: Card, staircaseCard: Card) {
        val game = rootService.currentGame
        checkNotNull(game)

        val player = game.players[game.currentPlayer]

        //player needs to have a card
        require(player.hand.contains(handCard))

        //the suit or the values of the staircase and hand card should match
        val isValid = (handCard.value == staircaseCard.value || handCard.suit == staircaseCard.suit)
        require(isValid)

        //the staircase card needs to be located in the stack
        var foundStack: Stack<Card>? = null
        for (stack in game.staircase) {
            if (stack.isNotEmpty() && stack.peek() == staircaseCard) {
                foundStack = stack
                break
            }
        }

        //Get position of the staircase card before removing it
        val (xPos, yPos) = getStaircasePosOfCard(staircaseCard)

        require(foundStack != null) //the stack cannot be null

        //removing the staircase card and the player's card to add them to the collect pile
        foundStack.pop()
        player.hand.remove(handCard)

        //addding both cards to the collect pile
        player.collectPile.add(handCard)
        player.collectPile.add(staircaseCard)

        //calculating the scores of both cards
        val handCardPoints = calculatePoints(handCard)
        val staircaseCardPoints = calculatePoints(staircaseCard)
        player.score += handCardPoints + staircaseCardPoints

        //if the staircase has no cards, the game should end
        if (game.staircase.all { it.isEmpty()}) {
            endGame()
        }

        //change the player flags
        game.lastCardRemoved = true
        player.hasMadeMove = true

        val logMessage = "Player ${player.name} has combined ${handCard.suit} ${handCard.value} " +
                "and ${staircaseCard.suit} ${staircaseCard.value} from position ($xPos, $yPos)"
        game.actionLog.add(logMessage)

        onAllRefreshables { refreshAfterCombineCard() }
    }

    /**
     * Discards a card from the player's hand and adds it to the discard pile.
     *
     * @param handCard The card that is in the player's hand
     * @throws IllegalStateException if the player has already played
     * @throws IllegalArgumentException if the player doesn't have a card
     */

    fun discardCard(handCard: Card) {
        val game = rootService.currentGame
        checkNotNull(game)

        val player = game.players[game.currentPlayer]

        check(!player.hasMadeMove) { "Player has already played." }

        require(player.hand.contains(handCard)) { "Player needs to have a hand card." }

        //If the player has a hand card, it will be removed and added to the discard pile
        player.hand.remove(handCard)
        game.discardPile.push(handCard)
        player.hasMadeMove = true

        //The discarded card will be logged
        val logMessage = "Player ${player.name} has discarded ${handCard.suit} ${handCard.value}"
        game.actionLog.add(logMessage)

        onAllRefreshables { refreshAfterDiscardCard() }

    }

    /**
     * Destroys a card from the staircase and adds it to the discard pile. It costs the player 5 points.
     *
     * @param staircaseCard the card from the staircqse to destroy
     * @throws IllegalStateException if the player does not have enough points
     * @throws IllegalStateException if the player is not allowed to make this move
     */

    fun destroyCard(staircaseCard: Card) {
        val game = rootService.currentGame
        checkNotNull(game)

        val player = game.players[game.currentPlayer]

        require(player.score >= 5) { "Player doesn't have enough points" }
        require(!player.hasDestroyedCard) { "Player can only destroy once per turn" }
        require(!player.hasMadeMove) { "Player cant destroy after making a move" }

        //find the staircase card
        var foundStack: Stack<Card>? = null
        for (stack in game.staircase) {
            if (stack.isNotEmpty() && stack.peek() == staircaseCard) {
                foundStack = stack
                break
            }
        }

        //Get position of the staircase card before removing it
        val (xPos, yPos) = getStaircasePosOfCard(staircaseCard)

        require(foundStack != null)

        //add the destroyed card to the discard pile and deduct 5 points from the player
        val destroyedCard = foundStack.pop()
        game.discardPile.add(destroyedCard)
        player.score -= 5

        //the staircase is changed
        game.lastCardRemoved = true
        player.hasDestroyedCard = true

        val logMessage = "Player ${player.name} has destroyed ${destroyedCard.suit} ${destroyedCard.value} from position ($xPos, $yPos)"
        game.actionLog.add(logMessage)

        //if the staircase is empty, game ends
        if (game.staircase.all {it.isEmpty()}) {
            endGame()
        }

        onAllRefreshables { refreshAfterDestroyCard() }
    }

    /**
     * Draws a card from draw pile and adds it to the player's hand. If the draw pile is empty, it shuffles the
     * discard pile and creates a new draw pile.
     *
     * @throws IllegalStateException if the player hasn't made a move
     */
    fun drawCard() {
        val game = rootService.currentGame
        checkNotNull(game)

        val player = game.players[game.currentPlayer]

        //Player needs to make a move first
        check(player.hasMadeMove) { "Player must first either combine or discard a card." }

        //If the draw pile is empty turn discard pile into a list, shuffle and turn it into to draw pile
        if (game.drawPile.isEmpty()) {
            if (game.discardPile.isEmpty()) {
                return //
            } else {
                val newDeck: MutableList<Card> = game.discardPile.toMutableList()
                game.discardPile.clear()
                newDeck.shuffle()
                game.drawPile.addAll(newDeck)
                game.lastCardRemoved = false
            }
        }

        // the drawn card will be removed from the draw pile and added to the player's hand
        val drawnCard = game.drawPile.pop()
        player.hand.add(drawnCard)

        //The drawn card will be logged
        val logMessage = "Player ${player.name} has drawn a card. "
        game.actionLog.add(logMessage)

        onAllRefreshables { refreshAfterDrawCard() }
    }


    /**
     * Finishes the game and declares the winner, shows the scores.
     *
     * @throws IllegalStateException if rootService.currentGame is null.
     */

    private fun endGame() {

        val game = rootService.currentGame
        checkNotNull(game)

        val player1 = game.players[0]
        val player2 = game.players[1]

        //Declares the winner by comparing the points
        if(player1.score > player2.score) {
            game.actionLog.add(" ${player1.name} wins with ${player1.score} points. ")
        }
        else if(player1.score < player2.score) {
            game.actionLog.add(" ${player2.name} wins with ${player2.score} points. ")
        }
        else {
            game.actionLog.add(" It's a draw! Each player has won ${player1.score} points. ")}


    onAllRefreshables { refreshAfterGameEnd() }
    }

    /**
     * Gets the position of a card on the staircase.
     *
     * @param card the card to find on the staircase
     * @return Pair of x,y coordinates where x is the stack index and y is the position in the stack
     * @throws IllegalArgumentException if the card is not on the staircase
     */
    private fun getStaircasePosOfCard(card: Card): Pair<Int, Int> {
        val game = rootService.currentGame
        checkNotNull(game)

        game.staircase.forEachIndexed { stackIndex, stack ->
            stack.forEachIndexed { cardIndex, stackCard ->
                if (stackCard == card) {
                    return Pair(stackIndex+1, cardIndex+1)
                }
            }
        }
        throw IllegalArgumentException("Card is not on the staircase")
    }

    /**
     * Calculates the value of each card based on its rank.
     *
     * @param card the card object whose points to be calculated
     *
     */
    private fun calculatePoints(card: Card): Int {
        return when (card.value) {
            CardValue.KING -> 20
            CardValue.QUEEN -> 15
            CardValue.JACK -> 10
            CardValue.TEN -> 10
            CardValue.NINE -> 9
            CardValue.EIGHT -> 8
            CardValue.SEVEN -> 7
            CardValue.SIX -> 6
            CardValue.FIVE -> 5
            CardValue.FOUR -> 4
            CardValue.THREE -> 3
            CardValue.TWO -> 2
            CardValue.ACE -> 1
        }
    }
}