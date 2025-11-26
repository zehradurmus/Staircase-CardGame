package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.core.Alignment
import entity.*
import tools.aqua.bgw.visual.ImageVisual
import kotlin.system.exitProcess

/**
 * Represents the End Menu Scene for the Card Stairs game, displayed when the game finishes.
 *
 * This scene presents the final game results, including the winner (or a draw),
 * the final score of each player, and a display of all cards collected by each player.
 * It also provides buttons for the user to quit the application or start a new game.
 *
 * @param rootService The central service class providing access to the current game state and logic.
 */
class CardStairsEndMenuScene(private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {

    //loads card images
    private val cardImageLoader = CardImageLoader()

    //the main headline label displaying game over
    private val headlineLabel = Label(
        width = 600, height = 80,
        posX = 660, posY = 50,
        text = "Game Over",
        font = Font(size = 48, fontWeight = Font.FontWeight.BOLD)
    )

    //the  label displaying winner or draw
    private val winnerLabel = Label(
        width = 800, height = 80,
        posX = 560, posY = 150,
        text = "",
        font = Font(size = 40, fontWeight = Font.FontWeight.BOLD)
    )
    //Label displaying Player 1's final score.
    private val p1ScoreLabel = Label(
        width = 600, height = 50,
        posX = 100, posY = 250,
        text = "",
        font = Font(size = 28)
    )
    //Label displaying Player 2's final score.
    private val p2ScoreLabel = Label(
        width = 600, height = 50,
        posX = 1220, posY = 250,
        text = "",
        font = Font(size = 28)
    )

    //Label indicating the collected cards section for Player 1.
    private val p1CollectLabel = Label(
        width = 600, height = 50,
        posX = 100, posY = 300,
        text = "Collected Cards:",
        font = Font(size = 24)
    )
    //Label indicating the collected cards section for Player 2.
    private val p2CollectLabel = Label(
        width = 600, height = 50,
        posX = 1220, posY = 300,
        text = "Collected Cards:",
        font = Font(size = 24)
    )

    //A linear layout  to display Player 1's collected cards
    private val p1CollectPile = LinearLayout<CardView>(
        posX = 100.0, posY = 360.0,
        width = 1000, height = 500,
        alignment = Alignment.TOP_LEFT,
        spacing = -50
    )

    //A linear layout  to display Player 2's collected cards
    private val p2CollectPile = LinearLayout<CardView>(
        posX = 1220.0, posY = 360.0,
        width = 600, height = 500,
        alignment = Alignment.TOP_LEFT,
        spacing = -50
    )

    //Button to immediately exit the entire game application.
    val quitButton = Button(
        width = 220, height = 70,
        posX = 740, posY = 950,
        text = "Quit Game"
    ).apply {
        visual = ColorVisual(221, 136, 136)
        font = Font(size = 24)
        onMouseClicked = {
            exitProcess(0)
        }
    }

    //Button to start a new game by resetting the game state and notifying refreshables.
    val newGameButton = Button(
        width = 220, height = 70,
        posX = 980, posY = 950,
        text = "New Game"
    ).apply {
        visual = ColorVisual(136, 221, 136)
        font = Font(size = 24)
        onMouseClicked = {
         rootService.currentGame = null
         rootService.gameService.onAllRefreshables { refreshAfterStartNewGame() }

    }}
    //initializes the scene by setting the background image and adding all UI components.
    init {
        opacity = 1.0
        background = ImageVisual("background.jpg")

        addComponents(
            headlineLabel,
            winnerLabel,
            p1ScoreLabel,
            p2ScoreLabel,
            p1CollectLabel,
            p2CollectLabel,
            p1CollectPile,
            p2CollectPile,
            quitButton,
            newGameButton
        )
    }

    /**
     * Creates a [CardView] component for a collected card.
     *
     * @param card The [Card] entity to be displayed.
     * @return A [CardView] instance showing the front of the card.
     */
    private fun createCollectCardView(card: Card): CardView {
        return CardView(
            height = 120,
            width = 80,
            front = cardImageLoader.frontImageFor(card.suit, card.value),
            back = cardImageLoader.backImage
        ).apply {
            showFront()
        }
    }

    /**
     * Updates the scene with the final results when the game ends.
     *
     * This method retrieves the final scores and collected cards from the completed game
     * and updates all UI components, including determining and displaying the winner.
     *
     * @throws IllegalStateException if [RootService.currentGame] is null when called.
     */
    override fun refreshAfterGameEnd() {
        val game = rootService.currentGame
        checkNotNull(game) { "No game running" }

        val player1 = game.players[0]
        val player2 = game.players[1]

        // Determine winner
        winnerLabel.text = when {
            player1.score > player2.score -> " Winner: ${player1.name}! "
            player2.score > player1.score -> " Winner: ${player2.name}! "
            else -> "It's a Draw! "
        }

        // Display scores
        p1ScoreLabel.text = "${player1.name}: ${player1.score} points"
        p2ScoreLabel.text = "${player2.name}: ${player2.score} points"

        // Display collected cards for player 1
        p1CollectPile.clear()
        player1.collectPile.forEach { card ->
            val cardView = createCollectCardView(card)
            p1CollectPile.add(cardView)
        }

        // Display collected cards for player 2
        p2CollectPile.clear()
        player2.collectPile.forEach { card ->
            val cardView = createCollectCardView(card)
            p2CollectPile.add(cardView)
        }
    }
}