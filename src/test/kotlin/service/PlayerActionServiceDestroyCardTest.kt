package service

import entity.*
import kotlin.test.*

/**
 * This test class verifies the functionality of the DestroyCard method in PLayerActionService
 * It tests 3 possibilities:
 * 1. Success
 * 2. Failure due to insufficient points of the player
 * 3. Success resulting in an empty staircase which should trigger the end of the game.
 */
class PlayerActionServiceDestroyCardTest {
    private lateinit var rootService: RootService
    private lateinit var playerActionService: PlayerActionService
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
        playerActionService = PlayerActionService(rootService) //create PlayerActionService object

        rootService.gameService = gameService //allow rootService to reach gameService directly
        rootService.playerActionService = playerActionService //allow rootService to reach PlayerActionService directly

        game = CardStairsGame() //create CardStairsGame object
        player1 = Player(name = "Alice") //set up player 1
        player2 = Player(name = "Bob") //set up player 2
        game.players.add(player1)
        game.players.add(player2)
        game.currentPlayer = 0

        rootService.currentGame = game //connect game to services
    }

    /**
     * Tests successful execution.
     */
    @Test
    fun destroyCardSuccess() {
        player1.score = 10
        player1.hasDestroyedCard = false
        player1.hasMadeMove = false
        game.staircase.forEach {it.clear()}

        // Merdivende birden fazla kart olsun
        game.staircase[0].push(cardH3)
        game.staircase[1].push(cardS2)  // ← BUNU EKLEYİN - başka bir stack'te kart

        playerActionService.destroyCard(cardH3)

        assertTrue(game.staircase[0].isEmpty()) // İlk stack boş
        assertFalse(game.staircase.all { it.isEmpty() }) // Ama merdiven tamamen boş değil
        assertEquals(cardH3, game.discardPile.peek())
        assertEquals(5, player1.score)
        assertTrue(game.lastCardRemoved) // ✅ Artık çalışmalı
        assertTrue(game.actionLog.last().contains("destroyed"))
        // Oyun bitmediği için "wins" veya "draw" olmamalı
        assertFalse(game.actionLog.any { it.contains("wins") || it.contains("draw") })
    }

    /**
     * This test should throw IllegalArgumentException if the player does not have enough points.
     */
    @Test
    fun destroyCardNotEnoughPoints() {
        player1.score = 4
        player1.hasDestroyedCard = false
        player1.hasMadeMove = false
        game.staircase[0].push(cardS2)

        assertFailsWith<IllegalArgumentException> {
            playerActionService.destroyCard(cardS2)
        }
    }

    /**
     * This test should trigger the end of the game when the last card is removed from the staircase.
     */
    @Test
    fun destroyCardEndGame() {
        player1.score = 15
        player1.hasDestroyedCard = false
        player1.hasMadeMove = false
        game.staircase[0].push(cardS2)

        playerActionService.destroyCard(cardS2) //player destroys card
        assertTrue(game.staircase.all { it.isEmpty() }) //check if the staircase is empty
        assertTrue(game.actionLog.any { it.contains("wins") || it.contains("draw") })
        //check if the log includes win or draw
    }
}