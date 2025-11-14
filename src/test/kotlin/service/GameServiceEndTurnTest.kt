package service

import entity.*
import kotlin.test.*

/**
 * This test class verifies the functionality of the EndTurn method in GameService.
 * It checks whether the end game conditions are met which are
 * 1.Staircase is empty
 * 2.No cards are drawn after reshuffle
 * If no end conditions are met, the game continues.
 *
 */
class GameServiceEndTurnTest {
    private lateinit var rootService: RootService
    private lateinit var gameService: GameService

    private lateinit var game: CardStairsGame
    private lateinit var player1: Player
    private lateinit var player2: Player


    private val cardS2 = Card(CardSuit.SPADES, CardValue.TWO)
    private val cardH3 = Card(CardSuit.HEARTS, CardValue.THREE)

    @BeforeTest
    fun setUp() {
        rootService = RootService() //create RootService object
        gameService = GameService(rootService) //create GameService object

        rootService.gameService = gameService //allow rootService to reach gameService directly

        game = CardStairsGame() //create CardStairsGame object
        player1 = Player(name = "Alice")   //set up player1
        player2 = Player(name = "Bob")  //set up player2
        game.players.add(player1)
        game.players.add(player2)
        game.currentPlayer = 0

        rootService.currentGame = game //connect game to services

    }

    /**
     * Tests that endTurn fails with illegalStateException if the player has not made a move.
     */
    @Test
    fun endTurnPlayerMadeMove() {
        player1.hasMadeMove = false //player has not made a move

        assertFailsWith<IllegalStateException> {
            gameService.endTurn()
        }
    }

    /**
     * Tests the first game ending condition, which occurs when the staircase is empty.
     */

    @Test
    fun endTurnEndGameAfterStaircaseEmpty() {
        player1.hasMadeMove = true //player makes a move
        game.drawPile.push(cardS2) //draw pile is not empty
        game.staircase.forEach {it.clear()} //the staircase is emptied
        gameService.endTurn()

        //if the actionLog includes 'wins' or 'draw', it can be concluded that the game is finished.
        assertTrue(game.actionLog.any {it.contains("wins")|| it.contains("draw")})
    }

    /**
     * Tests the second game ending condition, which occurs when no cards are removed from the staircase
     * after reshuffle.
     */
    @Test
    fun endTurnEndGameAfterNoCardsRemovedAfterShuffle() {
        player1.hasMadeMove = true //player makes a move
        game.drawPile.clear() //the draw pile is emptied
        game.lastCardRemoved = false //no cards are removed from the staircase
        game.staircase[0].push(cardH3) //staircase is not empty
        gameService.endTurn()

        //check if action log includes 'wins' or 'draw'
        assertTrue(game.actionLog.any {it.contains("wins")|| it.contains("draw")})

    }

    /**
     * Tests the continuation of the game after no ending conditions are met.
     */
    @Test
    fun endTurnEndGameContinues() {
        player1.hasMadeMove = true //player makes a move
        game.drawPile.push(cardS2) //draw pile is not empty
        game.staircase[0].push(cardH3) //staircase is not empty
        gameService.endTurn()

        //check the action log
        assertTrue(game.actionLog.last().contains("Turn ended. Next player is Bob."))

    }

}