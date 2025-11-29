package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.visual.ImageVisual

/**
 * Represents the **Start Menu Scene** for the Card Stairs game.
 *
 * This scene allows players to enter their names before starting a new game.
 * It provides input fields for two players, a "Start game" button to initiate
 * the game, and an "Exit game" button to quit the application.
 *
 * It has a default size of 1920x1080 pixels and uses an image background.
 *
 * @param rootService The central service class providing access to game logic.
 * @param cardStairsGameApplication The main application class to handle UI interactions
 */
class CardStairsStartMenuScene(val rootService: RootService, val cardStairsGameApplication: CardStairsApplication) : MenuScene(), Refreshable {


    /**
     * A label displaying the text "Enter player names."
     */
    private val headLineLabel = Label(
        width = 400,
        height = 60,
        posX = 750,
        posY = 300,
        text = "Enter player names.",
        font = Font(size = 32)
    )

    /**
     * Label for Player 1 input field.
     */
    private val p1label = Label(
        width = 120, height = 40,
        posX = 750, posY = 360,
        text = "Player 1:", font = Font(size = 20)
    )

    /**
     * Text field for Player 1's name input.
     */
    private val p1input: TextField = TextField(
        width = 350, height = 40,
        posX = 880, posY = 360,
        text = listOf("Alice", "Bob", "Charlie").random()
    ).apply {
        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank() || p2input.text.isBlank()
        }
    }

    /**
     * Label for Player 2 input field.
     */
    private val p2label = Label(
        width = 120, height = 40,
        posX = 750, posY = 420,
        text = "Player 2:", font = Font(size = 20)
    )
    /**
     * Text field for Player 2's name input.
     */
    private val p2input: TextField = TextField(
        width = 350, height = 40,
        posX = 880, posY = 420,
        text = listOf("Donald", "Elena", "Fred").random()
    ).apply {
        onKeyPressed = {
            startButton.isDisabled = p1input.text.isBlank() || this.text.isBlank()
        }
    }

    /**
    * Red Button to quit the application.
    */
    val quitButton = Button(
        width = 160, height = 45,
        posX = 880, posY = 480,
        text = "Exit game"
    ).apply {
        visual = ColorVisual(221, 136, 136)
    }

    /**
     * Button to start the game.
     */
    private val startButton = Button(
        width = 160, height = 45,
        posX = 1060, posY = 480,
        text = "Start game"
    ).apply {
        visual = ColorVisual(136, 221, 136)
        onMouseClicked = {
                rootService.currentGame = null
                rootService.gameService.startGame(listOf(
                p1input.text.trim(),
                p2input.text.trim()
            ))
        }
    }

    /**
     * Initializes the scene by setting the background color and adding the labels and buttons.
     */
    init {
        background = ImageVisual("background.jpg")

        addComponents(headLineLabel,
            p1label,
            p2label,
            p1input,
            p2input,
            startButton,
            quitButton)
    }
}