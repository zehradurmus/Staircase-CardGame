package service

import entity.*
import kotlin.test.*

/**
 * This test class verifies the functionality of the DrawCard method in PLayerActionService
 * It tests 3 possibilities:
 * 1. Shuffling discard pile when draw pile is empty and successful execution
 * 2. Successful execution
 * 3. Failure if the player has not made a move
 *
 */

class PlayerActionServiceDrawCardTest {

    private lateinit var rootService: RootService
    private lateinit var playerActionService: PlayerActionService
    private lateinit var gameService: GameService


    private lateinit var game: CardStairsGame
    private lateinit var player1: Player

    private val cardS2 = Card(CardSuit.SPADES, CardValue.TWO)
    private val cardH3 = Card(CardSuit.HEARTS, CardValue.THREE)

    /**
     * Sets up the test environment before each test function execution.
     * Initializes the service layer components and sets up a new [CardStairsGame]
     * with one player and sets her as the current player.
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
        game.players.add(player1)
        game.currentPlayer = 0

        rootService.currentGame = game //connect game to services

    }

    /**
     * This test should shuffle discard pile if draw pile is empty
     */
    @Test
    fun drawCardShuffle() {
        player1.hasMadeMove = true
        assertTrue(game.drawPile.isEmpty()) //the draw pile should be empty
        game.discardPile.push(cardS2) //adding two cards to the discard pile
        game.discardPile.push(cardH3)

        playerActionService.drawCard() //player draws a card and shuffling happens

        assertTrue(game.discardPile.isEmpty()) //discard pile should be empty after the shuffle
        assertEquals(1, game.drawPile.size)
        assertEquals(1, player1.hand.size)

    }

    /**
     * Tests the successful execution of draw card.
     */
    @Test
    fun drawCardSucceed() {
        player1.hasMadeMove = true //player makes a move
        game.drawPile.push(cardS2) //draw pile is not empty
        val handSizeBefore = player1.hand.size // the number of cards before the player draws a card
        playerActionService.drawCard() //player draws a card

        assertTrue(player1.hand.contains(cardS2)) //player hand should contain S2
        assertEquals( handSizeBefore + 1, player1.hand.size )
        //the number of player cards should be incremented by  one
        }


    /**
     * This test should throw IllegalStateException because the player has not made a move.
     *
     */
    @Test
    fun drawCardPlayerHasNotMadeMove() {
        player1.hasMadeMove = false

        assertFailsWith<IllegalStateException> { playerActionService.drawCard()
        }
    }
}