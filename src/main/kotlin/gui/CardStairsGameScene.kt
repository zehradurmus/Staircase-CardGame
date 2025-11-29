package gui

import service.Refreshable
import service.RootService
import entity.*
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.util.BidirectionalMap
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.components.uicomponents.TextArea


/**
 * CardStairsGameScene class is a BoardGameScene that displays the staircase and all game components..
 *
 * @param rootService that manages the game state and logic.
 */
class CardStairsGameScene(private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {

    //looads card images for display
    private val cardImageLoader = CardImageLoader()

    //bidirectional map to link card entities to their corresponding components
    private val cardMap: BidirectionalMap<Card, CardView> = BidirectionalMap()

    // The card currently selected by the user from the staircase, used for combine/destroy actions.
    private var currentStaircaseCard: Card? = null

    // The card currently selected by the user from their hand, used for combine/discard actions
    private var currentHandCard: Card? = null

    // Flag indicating whether the player is currently in Destroy Mode.
    private var isDestroyMode = false

    // List to hold all cards representing the staircase structure.
    private val staircaseViews = mutableListOf<CardView>()

    //LabeledStackView is used to display the piles
    private val drawPile = LabeledStackView(posX = 800.0, posY = 50.0, label = "Draw Pile")
    private val discardPile = LabeledStackView(posX = 1000.0, posY = 50.0, label = "Discard Pile")
    private val p1CollectPile = LabeledStackView(posX = 50.0, posY = 50.0, label = "P1 Collected")
    private val p2CollectPile = LabeledStackView(posX = 1750.0, posY = 50.0, label = "P2 Collected")

    //LinearLayout is used to display the player hands'
    private val p1Hand = LinearLayout<CardView>(
        posX = 50.0, posY = 850.0, width = 550, height = 200,
        alignment = Alignment.CENTER_LEFT, spacing = -60)

    private val p2Hand = LinearLayout<CardView>(
        posX = 1320.0, posY = 850.0, width = 550, height = 200,
        alignment = Alignment.CENTER_LEFT, spacing = -60)

    //Score labels for each player
    private val p1ScoreLabel = TextArea(
        posX = 50.0, posY = 800.0, width = 200, height = 40,
        text = "Player 1 Score: 0"
    ).apply {
        isDisabled = true
    }

    private val p2ScoreLabel = TextArea(
        posX = 1320.0, posY = 800.0, width = 200, height = 40,
        text = "Player 2 Score: 0"
    ).apply {
        isDisabled = true
    }

    //Overlay for turn transition
    private val turnTransitionOverlay = Button(
        width = 1920, height = 1080, posX = 0.0, posY = 0.0,
        text = "Ready for the next turn? Click if the answer is yes.",
        visual = ColorVisual(108, 168, 59),
    ).apply {
        isVisible = false
        onMouseClicked = {
            // show staircase again hide overlay and complete turn transition
            staircaseViews.forEach { it.isVisible = true }
            isVisible = false
            rootService.gameService.endTurn()
        }
    }

    //This button triggers the end turn in gameService.
    private val endTurnButton = Button(width = 200, height = 60, posX = 860.0, posY = 950.0,
        text = "End Turn", visual = ColorVisual.ORANGE).apply {
        onMouseClicked = {
            val game = rootService.currentGame
            if (game != null) {
                // Hide staircase and how overlay instead of immediately ending turn
                staircaseViews.forEach { it.isVisible = false }
                turnTransitionOverlay.isVisible = true } } }

    //This button triggers the discardCard action in GameService. If the player has a currentHandCard
    //the action can be done. After discard card is called, the currentHandCard is set to null because
    //it has been sent to the discardPile
    private val discardButton = Button(width = 200, height = 60, posX = 650.0, posY = 950.0,
        text = "Discard", visual = ColorVisual.BLUE).apply {
        onMouseClicked = {
            val card = currentHandCard
            val game = rootService.currentGame
            if (card != null && game != null) {
                rootService.playerActionService.discardCard(card)
                currentHandCard = null } } }

    //This button triggers the destroyCard action in GameService. If the player has a currentStaircaseCard
    //the action can be called. After destroy card is called, the currentStaircaseCard is set to null because
    private val destroyButton = Button(width = 200, height = 60, posX = 1070.0, posY = 950.0,
        text = "Destroy Mode", visual = ColorVisual.RED).apply {
        onMouseClicked = {
            val game = rootService.currentGame
            if (game != null) {
                val player = game.players[game.currentPlayer]
                if (!player.hasMadeMove) {
                    isDestroyMode = !isDestroyMode //toggle
                    text = if (isDestroyMode) "Select Card to Destroy" else "Destroy Mode" //display toggle

                    // reset selections
                    currentHandCard = null
                    currentStaircaseCard = null
                } else {
                    logDisplay.text = "You already made a move. Please End Turn."
                }
            }
        }
    }

    //This text area is for log.
    private val logDisplay = TextArea(posX = 250.0, posY = 50.0, width = 450, height = 200,
        text = "Game Log").apply {}


    //All the components need to be initialized first.
    init {
        background = ColorVisual(108, 168, 59)
        addComponents(
            drawPile, discardPile,
            p1Hand, p2Hand,
            p1CollectPile, p2CollectPile,
            endTurnButton, discardButton, destroyButton,
            logDisplay, p1ScoreLabel, p2ScoreLabel, turnTransitionOverlay) }

    /**
     * createCardView is used to create a simple cardView with no special effects. It is used only
     * to display discard, draw, collect piles.
     * @param Card whose front image will be shown in the resulting view.
     * @param cardImageLoader responsible for providing the appropriate front and back images.
     *
     * @return A CardView object.
     */
    private fun createCardView(card: Card, cardImageLoader: CardImageLoader): CardView {
        return CardView(height = 200, width = 130,
            front = cardImageLoader.frontImageFor(card.suit, card.value),
            back = cardImageLoader.backImage) }

    /**
     * Creates an interactive CardView for cards in a player's hand.
     *
     * @param card The card entity to display.
     * @param isCurrentPlayer True if the hand belongs to the current player.
     * @param canInteract True if the current player is allowed to select the card
     * @return An interactive card view object, showing the front for the current player.
     */

    private fun createHandCardView(card: Card, isCurrentPlayer: Boolean, canInteract: Boolean): CardView {
        val hover = 25.0
        return CardView(
            height = 200, width = 130,
            front = cardImageLoader.frontImageFor(card.suit, card.value),
            back = cardImageLoader.backImage
        ).apply {
            if (isCurrentPlayer) {
                showFront()
                if (canInteract) {
                    onMouseEntered = { this.posY -= hover } //elevates the card when the mouse enters the card
                    onMouseExited = { this.posY += hover } //elevates the card when the mouse exits the card
                    onMouseClicked = {
                        currentHandCard = card //the card object is assigned to currentHandCard variable
                        currentStaircaseCard = null //clear staircase selection
                    } } else {
                    isDisabled = true //player cannot interact with the hand card
                }
            } else {
                showBack() //show the back of the card of the opponent player
                isDisabled = true //the opponent cannot interact with its hand during other player's turn
            }
        }
    }

    /**
     * Creates an interactive CardView for cards in the staircase.
     * Interaction is only enabled for the top card of each stack.
     *
     * @param card The card entity to display.
     * @param isTop True if the card is the top card of its stack
     * @return A cardview object, showing the front for the top card.
     */
    private fun createStaircaseCardView(card: Card, isTop: Boolean): CardView {
        return CardView(
            height = 150, width = 100,
            front = cardImageLoader.frontImageFor(card.suit, card.value),
            back = cardImageLoader.backImage
        ).apply {
            if (isTop) {
                showFront()
                onMouseClicked = {
                    val game = rootService.currentGame
                    if (game != null) {
                        val player = game.players[game.currentPlayer]

                        // destroy check
                        if (isDestroyMode && !player.hasDestroyedCard && !player.hasMadeMove) {
                            // if in destroy mode, destroy the card
                            rootService.playerActionService.destroyCard(card)
                            isDestroyMode = false //  exit mode
                            destroyButton.text = "Destroy Mode" //display destroy mode again
                        }
                        //combine check
                        else {
                            val handCard = currentHandCard
                            // If a hand card is selected, attempt to combine
                            if (handCard != null) {
                                rootService.playerActionService.combineCard(handCard, card)
                                currentHandCard = null
                            }

                        }
                    } else {
                        showBack()
                        isDisabled = true
                    }
                }
            }}}

    /**
     * Clears and redraws all cards in the staircase based on the current game state.
     */
    private fun updateStaircase() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Remove old staircase cards
        staircaseViews.forEach { removeComponents(it) }
        staircaseViews.clear()

        val spacing = 100.0
        val offset = 120.0
        val cory = 790.0
        val corx = 700.0

        //redraw cards
        game.staircase.forEachIndexed { stackIndex, stack ->
            stack.forEachIndexed { cardIndex, card ->
                val isTop = (cardIndex == stack.size - 1)
                val cardView = createStaircaseCardView(card, isTop)

                cardView.posX = corx + stackIndex * spacing
                cardView.posY = cory - cardIndex * offset

                staircaseViews.add(cardView)
                cardMap[card] = cardView
            }
        }
        //firsr convert staircaseviews: (all card objects) into an array,
        // then add all of these components so that the staircase is visible and interactable
        addComponents(*staircaseViews.toTypedArray())
    }
    /**
     * Clears and redraws a player's hand, setting interactivity based on the current player and game state.
     *
     * @param player whose hand is being updated.
     * @param handLayout The LinearLayout holding the hand views.
     * @param isCurrentPlayer True if the player is currently taking their turn.
     */
    private fun updatePlayerHand(player: Player, handLayout: LinearLayout<CardView>, isCurrentPlayer: Boolean) {
        handLayout.clear()

        val game = rootService.currentGame

        val canInteract = game != null && isCurrentPlayer && !game.players[game.currentPlayer].hasMadeMove

        player.hand.forEach { card ->
            val cardView = createHandCardView(card, isCurrentPlayer, canInteract)
            handLayout.add(cardView)
            cardMap[card] = cardView
        }
    }

    /**
     * Clears and redraws a player's collected cards pile.
     *
     * @param player  whose collect pile is being updated.
     * @param collectView the LabeledStackView holding the collected cards.
     */
    private fun updateCollectPile(player: Player, collectView: LabeledStackView) {
        collectView.clear()
        player.collectPile.forEach { card ->
            val cardView = createCardView(card, cardImageLoader).apply {
                showBack()
            }
            collectView.add(cardView)
            cardMap[card] = cardView
        }
    }

    /**
     * Clears and redraws the draw pile.
     */
    private fun updateDrawPile() {
        val game = rootService.currentGame
        checkNotNull(game)

        drawPile.clear()
        game.drawPile.forEach { card ->
            val cardView = createCardView(card, cardImageLoader).apply {
                showBack()
            }
            drawPile.add(cardView)
            cardMap[card] = cardView
        }
    }

    /**
     * Clears and redraws the discard pile.
     */
    private fun updateDiscardPile() {
        val game = rootService.currentGame
        checkNotNull(game)

        discardPile.clear()
        game.discardPile.forEach { card ->
            val cardView = createCardView(card, cardImageLoader).apply {
                showFront()
            }
            discardPile.add(cardView)
            cardMap[card] = cardView
        }
    }

    /**
     * Updates the score labels for both players.
     */
    private fun updateScores() {
        val game = rootService.currentGame
        checkNotNull(game)

        p1ScoreLabel.text = "${game.players[0].name} Score: ${game.players[0].score}"
        p2ScoreLabel.text = "${game.players[1].name} Score: ${game.players[1].score}"
    }


    /**
     * Updates the log with the last 5 action logs from the game state.
     */
    private fun updateGameLog() {
        val game = rootService.currentGame
        checkNotNull(game)

        val lastLogs = game.actionLog.takeLast(5).joinToString("\n")
        logDisplay.text = lastLogs
    }


    override fun refreshAfterStartNewGame() {
        val game = rootService.currentGame
        checkNotNull(game)

        //reset scene state
        cardMap.clear()
        currentHandCard = null
        currentStaircaseCard = null
        isDestroyMode = false

        updateStaircase()
        updateDrawPile()
        updateDiscardPile()

        val currentPlayerIndex = game.currentPlayer
        updatePlayerHand(game.players[0], p1Hand, currentPlayerIndex == 0)
        updatePlayerHand(game.players[1], p2Hand, currentPlayerIndex == 1)

        updateCollectPile(game.players[0], p1CollectPile)
        updateCollectPile(game.players[1], p2CollectPile)

        updateGameLog()
        updateScores()
        endTurnButton.isDisabled = true
        discardButton.isDisabled = false
        destroyButton.isDisabled = false
    }

    /**
     * Refreshes the GUI when the turn ends.
     * Resets selections, updates player hands (to change active player), and resets button states.
     */
    override fun refreshAfterEndTurn() {
        val game = rootService.currentGame
        checkNotNull(game)

        //reset interaction state
        currentHandCard = null
        currentStaircaseCard = null
        isDestroyMode = false
        destroyButton.text = "Destroy Mode"

        val currentPlayerIndex = game.currentPlayer
        updatePlayerHand(game.players[0], p1Hand, currentPlayerIndex == 0)
        updatePlayerHand(game.players[1], p2Hand, currentPlayerIndex == 1)

        updateDrawPile() //draw pile might be empty
        updateGameLog()
        updateScores()
        endTurnButton.isDisabled = true
        discardButton.isDisabled = false
        destroyButton.isDisabled = false
    }

    /**
     * Refreshes the GUI after a successful card combination.
     * Updates the staircase, hands, and collected piles. Disables action buttons.
     */
    override fun refreshAfterCombineCard() {
        val game = rootService.currentGame
        checkNotNull(game)

        //reset selection
        currentHandCard = null
        currentStaircaseCard = null

        updateStaircase()

        val currentPlayerIndex = game.currentPlayer
        updatePlayerHand(game.players[0], p1Hand, currentPlayerIndex == 0)
        updatePlayerHand(game.players[1], p2Hand, currentPlayerIndex == 1)

        updateCollectPile(game.players[0], p1CollectPile)
        updateCollectPile(game.players[1], p2CollectPile)

        updateGameLog()
        updateScores()
        endTurnButton.isDisabled = false //player must end turn
        discardButton.isDisabled = true
        destroyButton.isDisabled = true
    }

    /**
     * Refreshes the GUI after a successful card discard.
     * Updates the hand and discard pile. Disables action buttons.
     */
    override fun refreshAfterDiscardCard() {
        val game = rootService.currentGame
        checkNotNull(game)

        //reset selection
        currentHandCard = null
        currentStaircaseCard = null

        val currentPlayerIndex = game.currentPlayer
        updatePlayerHand(game.players[0], p1Hand, currentPlayerIndex == 0)
        updatePlayerHand(game.players[1], p2Hand, currentPlayerIndex == 1)

        updateDiscardPile()
        updateGameLog()
        updateScores()
        endTurnButton.isDisabled = false //player needs to end turn
        discardButton.isDisabled = true
        destroyButton.isDisabled = true
    }

    /**
     * Refreshes the GUI after a successful card destruction.
     * Updates the staircase and discard pile. Keeps interaction open for combine ordiscard.
     */
    override fun refreshAfterDestroyCard() {
        val game = rootService.currentGame
        checkNotNull(game)

        //reset selection and destroy mode
        currentStaircaseCard = null
        isDestroyMode = false
        destroyButton.text = "Destroy Mode"

        updateStaircase()
        updateDiscardPile()
        updateGameLog()

        // Update hands to re-enable or disable interaction based on hasMadeMove status
        val currentPlayerIndex = game.currentPlayer
        updatePlayerHand(game.players[0], p1Hand, currentPlayerIndex == 0)
        updatePlayerHand(game.players[1], p2Hand, currentPlayerIndex == 1)

        updateGameLog()

        //player has performed destroy, now they must combine or discard a card
        endTurnButton.isDisabled = true  //cannot end turn yet
        discardButton.isDisabled = false  //can still discard
        destroyButton.isDisabled = true   //cannot destroy again this turn
    }

    /**
     * Refreshes the GUI after a card is drawn.
     * Updates the player's hand and the draw pile also the log.
     */
    override fun refreshAfterDrawCard() {
        val game = rootService.currentGame
        checkNotNull(game)

        val currentPlayerIndex = game.currentPlayer
        updatePlayerHand(game.players[0], p1Hand, currentPlayerIndex == 0)
        updatePlayerHand(game.players[1], p2Hand, currentPlayerIndex == 1)

        updateDrawPile()
        updateGameLog()
    }

    /**
     * Refreshes the GUI when the game ends.
     * Updates the log and disables all action buttons.
     */
    override fun refreshAfterGameEnd() {
        updateGameLog()
        endTurnButton.isDisabled = true
        discardButton.isDisabled = true
        destroyButton.isDisabled = true
    }
}