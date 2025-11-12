package entity
/**
 * Represents a playing card from a standard 52-card deck.
 *
 * @property suit The suit of the card
 * @property value The value of the card
 */
data class Card(val suit: CardSuit, val value: CardValue)