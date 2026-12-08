package langage.ast;

import java.util.List;

/** Description d'un comportement : son nom et ses arguments, ex. vertical(2, -250, -30). */
public record Specification(String nom, List<Double> arguments) {
}
