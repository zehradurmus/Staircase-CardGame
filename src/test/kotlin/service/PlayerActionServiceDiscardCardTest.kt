package service

import entity.*
import kotlin.test.*

/**
 * This test class verifies the functionality of the DiscardCard method in PlayerActionService
 * It tests 3 possibilities:
 * 1. Failing because player has already made a move
 * 2. Failing because the player does not have a hand card
 * 3. Successful action
 *
 */

class PlayerActionServiceDiscardCardTest {

    private lateinit var rootService: RootService
    private lateinit var playerActionService: PlayerActionService
    private lateinit var gameService: GameService


    private lateinit var game: CardStairsGame
    private lateinit var player1: Player
    private lateinit var player2: Player

    private val cardS2 = Card(CardSuit.SPADES, CardValue.TWO)
    private val cardH3 = Card(CardSuit.HEARTS, CardValue.THREE)

    /**
     * Sets up the test environment before each test function execution.
     * Initializes the service layer components and sets up a new [CardStairsGame]
     * with two playersAlice and Bob, setting Alice as the current player.
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService() //create RootService object
        gameService = GameService(rootService) //create GameService object
        playerActionService = PlayerActionService(rootService) //create PlayerActionService object

        rootService.gameService = gameService //allow rootService to reach gameService directly
        rootService.playerActionService = playerActionService //allow rootService to reach PlayerActionService directly

        game = CardStairsGame() //create CardStairsGame object
        player1 = Player(name = "Alice")   //set up player1
        player2 = Player(name = "Bob") //set up player 2
        game.players.add(player1)
        game.players.add(player2)
        game.currentPlayer = 0

        rootService.currentGame = game //connect game to services

    }

    /**
     * This test should throw IllegalStateException because the player has already made a move.
     */
    @Test
    fun discardCardPlayerHasNotMadeMove() {
        player1.hasMadeMove = true
        player1.hand.add(cardH3)

        assertFailsWith<IllegalStateException> { playerActionService.discardCard(cardH3)
        }
    }

    /**
     * This test should throw IllegalArgumentException because player does not have a hand card.
     */
    @Test
    fun discardCardPlayerDoesNotHaveHandCard() {
        player1.hasMadeMove = false
        player1.hand.add(cardH3)
        player1.hand.clear()

        assertFailsWith<IllegalArgumentException> { playerActionService.discardCard(cardH3)
        }
    }

    /**
     * Tests the successful execution of discard card.
     */
    @Test
    fun discardCardSuccess() {
        player1.hasMadeMove = false
        player1.hand.add(cardS2)
        game.drawPile.push(cardH3)
        val handSizeBefore = player1.hand.size

        playerActionService.discardCard(cardS2)

        assertTrue(player1.hasMadeMove) //the player hand needs to be empty
        assertEquals(cardS2, game.discardPile.peek()) //the discarded card should be
        //equal to the top of the stack
        assertTrue(player1.hasMadeMove)
        //player flag should change
        assertTrue(game.actionLog.last().contains("discarded"))
        //the log needs to also include discard
        assertEquals(handSizeBefore-1, player1.hand.size)
        assertFalse(player1.hand.contains(cardS2))
        assertFalse(player1.hand.contains(cardH3))
    }
}