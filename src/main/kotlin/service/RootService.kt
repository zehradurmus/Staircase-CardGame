package service
import entity.CardStairsGame

/**
 * The root service class is responsible for managing services and the entity layer reference.
 * This class acts as a central hub for every other service within the application.
 *
 */
class RootService {
    /**
     * Service responsbile for managing game logic
     */
    var gameService = GameService(this)

    /**
     * Service responsible for managing player actions
     */
    var playerActionService = PlayerActionService(this)

    /**
     * the currently active game instance state. If its null, it means no game is running
     * */
    var currentGame: CardStairsGame? = null

    /**
     * REgisters a single refreshable instance with both of the services
     */

    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
    }

    /**
     *Registers multiple instances with both of the services
     */

    fun addRefreshable(vararg newRefreshable: Refreshable) {
        newRefreshable.forEach { addRefreshable(it) }
    }
}