package id.fahmikudo.incubation.common.specification;

/**
 * Supported query operators for dynamic specification building
 */
public enum QueryOperator {
    EQUALS,
    NOT_EQUALS,
    LIKE,
    LIKE_START,
    LIKE_END,
    IN,
    NOT_IN,
    GREATER_THAN,
    GREATER_THAN_OR_EQUAL,
    LESS_THAN,
    LESS_THAN_OR_EQUAL,
    IS_NULL,
    IS_NOT_NULL,
    BETWEEN,
    OR  // For combining multiple conditions with OR logic
}

