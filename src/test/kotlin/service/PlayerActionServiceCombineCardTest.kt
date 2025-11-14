package service

import entity.*
import kotlin.test.*

/**
 * This test class verifies the functionality of the CombineCard method in PlayerActionService.
 * It tests 3 possibilities:
 * 1. Invalid combination of cards
 * 2. The player not having a card
 * 3. Valid combination of last cards and the state of the staircase
 */
class PlayerActionServiceCombineCardTest {
    private lateinit var rootService: RootService
    private lateinit var playerActionService: PlayerActionService
    private lateinit var gameService: GameService

    private lateinit var game: CardStairsGame
    private lateinit var player1: Player
    private lateinit var player2: Player


    private val cardS2 = Card(CardSuit.SPADES, CardValue.TWO)
    private val cardH3 = Card(CardSuit.HEARTS, CardValue.THREE)
    private val cardH2 = Card(CardSuit.CLUBS, CardValue.TWO)

    @BeforeTest
    fun setUp() {
        rootService = RootService() //create RootService object
        gameService = GameService(rootService) //create GameService object
        playerActionService = PlayerActionService(rootService) //create PlayerActionService object

        rootService.gameService = gameService //allow rootService to reach gameService directly
        rootService.playerActionService = playerActionService //allow rootService to reach playerActionService directly

        game = CardStairsGame() //create CardStairsGame object
        player1 = Player(name = "Alice")
        player2 = Player(name = "Bob")
        game.players.add(player1)
        game.players.add(player2)
        game.currentPlayer = 0

        rootService.currentGame = game
    }


    /**
     * This test should fail and throw illegalArgumentException because the card combination is invalid
     */
    @Test
    fun testCombineCardFalseCombination() {
        player1.hasMadeMove = false
        player1.hasDestroyedCard = false
        player1.hand.add(cardS2)
        game.staircase[0].push(cardH3)

        assertFailsWith<IllegalArgumentException> {
            playerActionService.combineCard(cardS2, cardH3)
        }
    }

    /**
     * This test should throw IllegalArgumentException because the player does not have a hand card
     */
    @Test
    fun testCombineCardPlayerDoesNotHaveHandCard() {
        player1.hasMadeMove = false
        player1.hasDestroyedCard = false
        game.staircase[0].push(cardH3)
        player1.hand.clear() //empty player's hand

        assertFailsWith<IllegalArgumentException> {
            playerActionService.combineCard(cardH3, cardH3)
        }
    }

    /**
     * This test proves whether the game ends when the staircase is empty
     */
    @Test
    fun testCombineCardGameDoesNotEndWhenStaircaseEmpty() {
        player1.hasMadeMove = false
        player1.hasDestroyedCard = false
        player1.hand.add(cardS2)
        game.staircase.forEach {it.clear()}
        game.staircase[0].push(cardH2)

        playerActionService.combineCard(cardS2, cardH2)

        assertTrue(game.staircase.all { it.isEmpty() }) //check if the staircase is empty after valid combination
        assertTrue(game.actionLog.any { it.contains("wins") || it.contains("draw") })//check if the
        // action log includes 'wins' or 'draw' to conclude the ending of the game
    }

    /**
     * Tests whether the values of the combined cards are calculated correctly in a successful
     * card combination scenario
     */

    @Test
    fun testCombineCardCalculatePoints() {
        player1.hasMadeMove = false
        player1.score = 10
        player1.hand.add(cardS2)
        game.staircase[0].push(cardH2)
        game.staircase[1].push(cardH3)

        playerActionService.combineCard(cardS2, cardH2)
        assertTrue(game.staircase[0].isEmpty())
        assertFalse(player1.hand.contains(cardS2))
        assertTrue(player1.collectPile.contains(cardS2))
        assertTrue(player1.collectPile.contains(cardH2))
        assertEquals(14,player1.score)
        assertTrue(game.lastCardRemoved)
        assertTrue(player1.hasMadeMove)
        assertFalse(game.staircase.all { it.isEmpty() })
    }

    /**
     * Tests whether the game comes to end when the staircase is cleared.
     */
    @Test
    fun testCombineCardTriggerEndGame() {
        player1.hasMadeMove = false
        player1.score = 10
        player1.hand.clear()
        player1.hand.add(cardS2)

        game.staircase.forEach {it.clear()} //clear the staircase

        game.staircase[0].push(cardH2)

        playerActionService.combineCard(cardS2, cardH2) // combine with the only card on the staircase
        assertFalse(player1.hand.contains(cardS2)) //player hand should not include S2 because the cards are combined
        assertTrue(player1.collectPile.contains(cardS2)) //cards S2 and H2 should be in the collect pile
        assertTrue(player1.collectPile.contains(cardH2))
        assertEquals(14,player1.score)
        assertTrue(game.staircase.all { it.isEmpty() })
    }
}

