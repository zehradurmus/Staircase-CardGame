package gui

import service.Refreshable
import tools.aqua.bgw.core.BoardGameApplication
import service.RootService

/**
 * Represents the main application for the SoPra board game.
 * The application initializes the [RootService] and displays the scenes.
 */
class CardStairsApplication : BoardGameApplication("CardStairs Game") , Refreshable {

    /**
     * The root service instance. This is used to call service methods and access the entity layer.
     */
    private val rootService = RootService()

    /**
     * The main game scene displayed in the application.
     */
    private val gameScene = CardStairsGameScene(rootService)

    /**
     * The **end menu scene** displayed when the game concludes.
     *
     *Sets up a mouse click handler for the NEw Game button and the Quit Game button
     *
     */
    private val endMenuScene = CardStairsEndMenuScene(rootService).apply {
        newGameButton.onMouseClicked = {
            rootService.currentGame == null
            this@CardStairsApplication.showMenuScene(startMenuScene)
        }
        quitButton.onMouseClicked = {this@CardStairsApplication.exit()}
    }
    /**
     * The **start menu scene** where players input their names before a new game.
     *
     * Sets up a mouse click handler for the 'Quit Game' button to exit the application.
     */
    private val startMenuScene = CardStairsStartMenuScene(
        rootService,
        cardStairsGameApplication = this
    ).apply {
        quitButton.onMouseClicked = {this@CardStairsApplication.exit()}
    }

    /**
     * Initializes the application
     */
    init {

        rootService.addRefreshable(this, startMenuScene, endMenuScene, gameScene)

        this.showGameScene(gameScene)
        this.showMenuScene(startMenuScene,0)

    }

    /**
     * Implementation of refreshAfterStartNewGame
     * Hides the current menu scene to reveal the game scene
     * when a new game successfully begins.
     */
    override fun refreshAfterStartNewGame() {
        this.hideMenuScene()
        this.showGameScene(gameScene)
    }

    /**
     * Implementation of refreshAfterGameEnd
     * Transitions the display to the end menu scene when the game finishes.
     */
    override fun refreshAfterGameEnd(){
        this.showGameScene(endMenuScene)
    }
}

