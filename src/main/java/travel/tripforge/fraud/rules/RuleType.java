package travel.tripforge.fraud.rules;

public enum RuleType {
    /** amount greater than {@code threshold} */
    AMOUNT_ABOVE,
    /** at least {@code threshold} earlier scores for the customer within {@code windowMinutes} */
    VELOCITY,
    /** currency not in {@code matchValues} (comma-separated) */
    CURRENCY_NOT_IN,
    /** more than {@code threshold} items in the booking */
    ITEM_COUNT_ABOVE,
    /** card token in {@code matchValues} (comma-separated) */
    CARD_TOKEN_IN
}
