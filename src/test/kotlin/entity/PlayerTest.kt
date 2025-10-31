package entity
import kotlin.test.*


class PlayerTest() {

    //do this before a test
    private lateinit var player1: Player
    private lateinit var player2: Player
    private lateinit var player3: Player

    @BeforeTest
    fun setUp(){
        //first initialize player objects
        player1 = Player(name = "Zuzu")
        player2 = Player(name = "John")
        player3 = Player(name = "Lisa")
    }

    @Test
        fun testPlayerInitialization() {
        //test players name
        assertEquals("Zuzu", player1.name)
        //test players score
        assertEquals(0, player1.score)
        //test if hasDestroyedCard is false
        assertFalse(player2.hasDestroyedCard)
        //test if hasMadeMove is false
        assertFalse(player3.hasMadeMove)
        //test if player hand is empty after initialization
        assertTrue(player2.hand.isEmpty())
        //test if the collect pile is initialized as empty
        assertTrue(player3.collectPile.isEmpty())
        }
    @Test
    fun testScoreUpdate() {
        //test if the score of player 1 is updated correctly
        player1.score += 1
        assertEquals(1, player1.score)
}}