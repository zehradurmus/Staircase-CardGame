package service

import entity.*
import kotlin.test.*

/**
 * This test class verifies the functionality of the StartGame method in GameService.
 * It checks whether exactly 2 players in the game, whether the staircase is
 * built correctly and whether the cards are dealt correctly to each player.
 */

class GameServiceStartGameTest {

    private lateinit var rootService: RootService
    private lateinit var gameService: GameService
    private lateinit var game: CardStairsGame

    /**
     * Sets up the test environment before each test function execution.
     *
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService() //create RootService object
        gameService = GameService(rootService) //create GameService object

        rootService.gameService = gameService //allow rootService to reach gameService directly

        game = CardStairsGame() //create CardStairsGame object
        rootService.currentGame = null //indicate game has not begun yet
    }

    /**
     * tests whether ' illegalArgumentException' will be thrown
     * if there are more than 2 players.
     */
    @Test
    fun startGameWrongNumberOfPlayers() {
        val threePlayers = listOf("Alice,Bob,Charlie,David")
        assertFailsWith<IllegalArgumentException> {
            gameService.startGame(threePlayers)
        }
    }

    /**
     * tests whether the staircase is built correctly
     */
    @Test
    fun startGameCreateStaircase() {
        val players = listOf("Alice", "Bob")
        gameService.startGame(players)

        val game = rootService.currentGame
        assertNotNull(game)

        //checks if the staircase includes 15 cards
        val totalStaircaseCards = game.staircase.sumOf { it.size }
        assertEquals(15, totalStaircaseCards)

        //checks if the cards are placed correctly in the staircase
        assertEquals(5,game.staircase[0].size)
        assertEquals(4,game.staircase[1].size)
        assertEquals(3,game.staircase[2].size)
        assertEquals(2,game.staircase[3].size)
        assertEquals(1,game.staircase[4].size)

        }

    /**
     * Tests whether 5 cards are dealt to each player and the rest are added to the drawp pile
     */
    @Test
    fun startGameHandPlayerCards() {
        val players = listOf("Alice", "Bob")
        gameService.startGame(players)

        val game = rootService.currentGame
        assertNotNull(game)
        //control the number of cards the player has
        assertEquals(5, game.players[0].hand.size)
        assertEquals(5, game.players[1].hand.size)

        //control the number of cards on the draw pile
        assertEquals(27, game.drawPile.size)
        }
    }




