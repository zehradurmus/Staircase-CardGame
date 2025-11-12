package service

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable{
    /**
     * performs refreshes in UI after a new game is started
     */
    fun refreshAfterStartNewGame(){}

    /**
     * performs refreshes in UI after the game has ended
     */
    fun refreshAfterGameEnd(){}

    /**
     * performs refreshes in UI after a card is drawn
     */
    fun refreshAfterDrawCard(){}

    /**
     * performs refreshes in UI after cards have been combined
     */
    fun refreshAfterCombineCard(){}

    /**
     * performs refreshes in UI after a card has been discarded
     */
    fun refreshAfterDiscardCard(){}

    /**
     * performs refreshes in UI after a card has been destroyed.
     */
    fun refreshAfterDestroyCard(){}

    /**
     * performs refreshes in UI after a turn has ended and the next player is active
     */
    fun refreshAfterEndTurn(){}
}