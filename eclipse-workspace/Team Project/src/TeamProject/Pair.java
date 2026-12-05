package TeamProject;

/**
 * Simple ordered pair, used as a hash key for "moving from first to second".
 * 
 * @author Nathan Phillips
 * @author Joshua Laxman
 */
public record Pair<Type>(Type first, Type second) {}
