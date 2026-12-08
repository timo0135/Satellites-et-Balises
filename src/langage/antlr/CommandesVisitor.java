// Generated from Commandes.g4 by ANTLR 4.13.2
package langage.antlr;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link CommandesParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface CommandesVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link CommandesParser#programme}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgramme(CommandesParser.ProgrammeContext ctx);
	/**
	 * Visit a parse tree produced by the {@code creerSatellite}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreerSatellite(CommandesParser.CreerSatelliteContext ctx);
	/**
	 * Visit a parse tree produced by the {@code creerBalise}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreerBalise(CommandesParser.CreerBaliseContext ctx);
	/**
	 * Visit a parse tree produced by the {@code supprimer}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSupprimer(CommandesParser.SupprimerContext ctx);
	/**
	 * Visit a parse tree produced by the {@code vider}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVider(CommandesParser.ViderContext ctx);
	/**
	 * Visit a parse tree produced by the {@code equiper}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEquiper(CommandesParser.EquiperContext ctx);
	/**
	 * Visit a parse tree produced by the {@code desequiper}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDesequiper(CommandesParser.DesequiperContext ctx);
	/**
	 * Visit a parse tree produced by the {@code changerDeplacement}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitChangerDeplacement(CommandesParser.ChangerDeplacementContext ctx);
	/**
	 * Visit a parse tree produced by the {@code changerOrbite}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitChangerOrbite(CommandesParser.ChangerOrbiteContext ctx);
	/**
	 * Visit a parse tree produced by the {@code placer}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPlacer(CommandesParser.PlacerContext ctx);
	/**
	 * Visit a parse tree produced by the {@code remonter}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRemonter(CommandesParser.RemonterContext ctx);
	/**
	 * Visit a parse tree produced by the {@code colorer}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitColorer(CommandesParser.ColorerContext ctx);
	/**
	 * Visit a parse tree produced by the {@code avancer}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAvancer(CommandesParser.AvancerContext ctx);
	/**
	 * Visit a parse tree produced by the {@code repeter}
	 * labeled alternative in {@link CommandesParser#instruction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRepeter(CommandesParser.RepeterContext ctx);
	/**
	 * Visit a parse tree produced by {@link CommandesParser#paramSatellite}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParamSatellite(CommandesParser.ParamSatelliteContext ctx);
	/**
	 * Visit a parse tree produced by {@link CommandesParser#paramBalise}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParamBalise(CommandesParser.ParamBaliseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CommandesParser#coordonnee}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCoordonnee(CommandesParser.CoordonneeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CommandesParser#specification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSpecification(CommandesParser.SpecificationContext ctx);
}