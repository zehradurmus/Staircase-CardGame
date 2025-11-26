package service

import entity.CardStairsGame
import entity.Card
import entity.CardSuit
import entity.CardValue
import entity.Player
import kotlin.random.Random

/**
 * Manages the core logic of the game and rules. It is responsible for starting the game,
 * ending the turn, checking the end conditions and ending the game.
 *
 *@param rootService The central service hub for accessing other services and entities
 */
class GameService(private val rootService: RootService): AbstractRefreshingService() {

    /**
     * Initializes the game, sets up the deck, staircase and players.
     *
     * @param playerNames A list of player names.
     * @throws IllegalStateException if a game is already in progress
     * @throws IllegalArgumentException if playerNames does not contain exactly 2 names.
     */
    fun startGame(playerNames: List<String>) {

        //Checking whether another game is running.
        check(rootService.currentGame == null) { "A game is already running." }

        //Checking the condition of the game including exactly 2 players.
        require(playerNames.size == 2) { "The game must include exactly 2 players." }

        //Game set up
        val newGame = CardStairsGame()

        //Prepare card deck
        val allCards = prepareShuffledDeck()

        // Create staircase (15 cards)
        for (i in 0 until 5) { // 5 Stacks (i=0, 1, 2, 3, 4)
            // DÜZELTME: Kart sayısını 5 - i'ye göre belirler.
            // i=0 için: (0..4) -> 5 kart
            // i=4 için: (4..4) -> 1 kart
            val requiredCards = 5 - i

            // requiredCards kadar kartı yığına ekle
            repeat(requiredCards) {
                //Remove the card from the top of deck and add it to the stack
                val card = allCards.removeFirst()
                newGame.staircase[i].push(card)
            }
        }
        //Adding the players
        val player1 = Player(playerNames[0])
        val player2 = Player(playerNames[1])
        newGame.players.add(player1)
        newGame.players.add(player2)

        //Deal 5 cards each
        repeat(5){
            player1.hand.add(allCards.removeFirst())
            player2.hand.add(allCards.removeFirst())
        }

        //Add remaining cards to drawPile
        newGame.drawPile.addAll(allCards)
        allCards.clear()

        //randomly choose the starting player
        newGame.currentPlayer = Random.nextInt(2)

        //saving the progress
        rootService.currentGame = newGame

        //display log message
        val logMessage = "Game started. The players: ${player1.name} and ${player2.name} joined the game. "
        newGame.actionLog.add(logMessage)

        onAllRefreshables {refreshAfterStartNewGame()}
    }

    /**
     * Ends the current player's turn. This method is triggered by a button in GUI.
     * First, it checks if the player has already done a move. Then checks the end game
     * conditions, if the conditions are true the game ends. If they are not, game continues.
     * The game continues by drawing a card and resetting the player flags. Then skips to the next player
     * and logs the process.
     *
     * @throws IllegalStateException if rootService.currentGame is null.
     * @throws IllegalStateException if player has not made a move.
     */
    fun endTurn() {

        //The game should be running
        val game = rootService.currentGame
        checkNotNull(game)

        //Checking whether the player has made a move
        val player = game.players[game.currentPlayer]
        check(player.hasMadeMove)

        //If the requirements for the ending are true, the game ends.
        if (checkGameEndRequirement()) { endGame()
        }else{
            //Game continues, a card is drawn and the flags reset.
            rootService.playerActionService.drawCard()
            player.hasDestroyedCard = false
            player.hasMadeMove = false

            //advances to the next player's turn
            game.currentPlayer = (game.currentPlayer + 1) % game.players.size

            val nextPlayer = game.players[game.currentPlayer]
            val logMessage = "Turn ended. Next player is ${nextPlayer.name}."
            game.actionLog.add(logMessage)}

        onAllRefreshables { refreshAfterEndTurn() }
    }

    /**
     * Checks if the ending conditions are met.
     * The game ends either when the staircase is empty
     * Or when the draw pile is empty and no card has been removed from the staircase after shuffle
     * and returns true if the game should come to an end.
     *
     * @throws IllegalStateException if rootService.currentGame is null.
     *
     */
        private fun checkGameEndRequirement() : Boolean {
            val game = rootService.currentGame
            checkNotNull(game)

        //1.condition: the staircase is empty
        if (game.staircase.all { it.isEmpty() }) { return true
        }
        //2.and 3. condition: draw pile is empty and
        //from the last shuffle no cards are removed from the staircase
        if (game.drawPile.isEmpty() && !game.lastCardRemoved) {
            return true
        }
        return false } //otherwise the conditions are not met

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

    onAllRefreshables { refreshAfterGameEnd() }}

    /**
     * Creates and shuffles a card deck.
     * returns a `MutableList<Card>` containing 52 shuffled cards.
     */
    private fun prepareShuffledDeck() : MutableList<Card> {

            val newDeck: MutableList<Card> = mutableListOf()

            for(suit in CardSuit.entries)
            {
                for (value in CardValue.entries) {
                newDeck.add(Card(suit,value))
                }
            }
            newDeck.shuffle()
            return newDeck
            }

   }


