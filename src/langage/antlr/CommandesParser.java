// Generated from Commandes.g4 by ANTLR 4.13.2
package langage.antlr;
import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class CommandesParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		T__0=1, T__1=2, T__2=3, T__3=4, T__4=5, T__5=6, T__6=7, T__7=8, T__8=9, 
		T__9=10, T__10=11, T__11=12, T__12=13, T__13=14, T__14=15, T__15=16, T__16=17, 
		T__17=18, T__18=19, T__19=20, T__20=21, T__21=22, T__22=23, T__23=24, 
		ID=25, NOMBRE=26, COULEUR=27, COMMENTAIRE=28, ESPACE=29;
	public static final int
		RULE_programme = 0, RULE_instruction = 1, RULE_paramSatellite = 2, RULE_paramBalise = 3, 
		RULE_coordonnee = 4, RULE_specification = 5;
	private static String[] makeRuleNames() {
		return new String[] {
			"programme", "instruction", "paramSatellite", "paramBalise", "coordonnee", 
			"specification"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'creer'", "'satellite'", "';'", "'balise'", "'supprimer'", "'vider'", 
			"'equiper'", "','", "'desequiper'", "'changer'", "'deplacement'", "'orbite'", 
			"'placer'", "'remonter'", "'colorer'", "'avancer'", "'repeter'", "'{'", 
			"'}'", "'memoire'", "'longitude'", "'altitude'", "'('", "')'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, null, null, null, null, null, null, null, null, null, null, null, 
			null, null, null, null, null, null, null, null, null, null, null, null, 
			null, "ID", "NOMBRE", "COULEUR", "COMMENTAIRE", "ESPACE"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}

	@Override
	public String getGrammarFileName() { return "Commandes.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }

	public CommandesParser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ProgrammeContext extends ParserRuleContext {
		public TerminalNode EOF() { return getToken(CommandesParser.EOF, 0); }
		public List<InstructionContext> instruction() {
			return getRuleContexts(InstructionContext.class);
		}
		public InstructionContext instruction(int i) {
			return getRuleContext(InstructionContext.class,i);
		}
		public ProgrammeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_programme; }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitProgramme(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ProgrammeContext programme() throws RecognitionException {
		ProgrammeContext _localctx = new ProgrammeContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_programme);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(15);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 255714L) != 0)) {
				{
				{
				setState(12);
				instruction();
				}
				}
				setState(17);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(18);
			match(EOF);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class InstructionContext extends ParserRuleContext {
		public InstructionContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_instruction; }
	 
		public InstructionContext() { }
		public void copyFrom(InstructionContext ctx) {
			super.copyFrom(ctx);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class RepeterContext extends InstructionContext {
		public TerminalNode NOMBRE() { return getToken(CommandesParser.NOMBRE, 0); }
		public List<InstructionContext> instruction() {
			return getRuleContexts(InstructionContext.class);
		}
		public InstructionContext instruction(int i) {
			return getRuleContext(InstructionContext.class,i);
		}
		public RepeterContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitRepeter(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class RemonterContext extends InstructionContext {
		public Token nom;
		public TerminalNode ID() { return getToken(CommandesParser.ID, 0); }
		public RemonterContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitRemonter(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class ColorerContext extends InstructionContext {
		public Token nom;
		public Token couleur;
		public List<TerminalNode> ID() { return getTokens(CommandesParser.ID); }
		public TerminalNode ID(int i) {
			return getToken(CommandesParser.ID, i);
		}
		public TerminalNode COULEUR() { return getToken(CommandesParser.COULEUR, 0); }
		public ColorerContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitColorer(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class DesequiperContext extends InstructionContext {
		public Token nom;
		public Token ID;
		public List<Token> instruments = new ArrayList<Token>();
		public List<TerminalNode> ID() { return getTokens(CommandesParser.ID); }
		public TerminalNode ID(int i) {
			return getToken(CommandesParser.ID, i);
		}
		public DesequiperContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitDesequiper(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class ChangerOrbiteContext extends InstructionContext {
		public Token nom;
		public SpecificationContext specification() {
			return getRuleContext(SpecificationContext.class,0);
		}
		public TerminalNode ID() { return getToken(CommandesParser.ID, 0); }
		public ChangerOrbiteContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitChangerOrbite(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class AvancerContext extends InstructionContext {
		public TerminalNode NOMBRE() { return getToken(CommandesParser.NOMBRE, 0); }
		public AvancerContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitAvancer(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class CreerSatelliteContext extends InstructionContext {
		public Token nom;
		public TerminalNode ID() { return getToken(CommandesParser.ID, 0); }
		public List<ParamSatelliteContext> paramSatellite() {
			return getRuleContexts(ParamSatelliteContext.class);
		}
		public ParamSatelliteContext paramSatellite(int i) {
			return getRuleContext(ParamSatelliteContext.class,i);
		}
		public CreerSatelliteContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitCreerSatellite(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class ViderContext extends InstructionContext {
		public ViderContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitVider(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class PlacerContext extends InstructionContext {
		public Token nom;
		public TerminalNode ID() { return getToken(CommandesParser.ID, 0); }
		public List<CoordonneeContext> coordonnee() {
			return getRuleContexts(CoordonneeContext.class);
		}
		public CoordonneeContext coordonnee(int i) {
			return getRuleContext(CoordonneeContext.class,i);
		}
		public PlacerContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitPlacer(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class SupprimerContext extends InstructionContext {
		public Token nom;
		public TerminalNode ID() { return getToken(CommandesParser.ID, 0); }
		public SupprimerContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitSupprimer(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class EquiperContext extends InstructionContext {
		public Token nom;
		public Token ID;
		public List<Token> instruments = new ArrayList<Token>();
		public List<TerminalNode> ID() { return getTokens(CommandesParser.ID); }
		public TerminalNode ID(int i) {
			return getToken(CommandesParser.ID, i);
		}
		public EquiperContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitEquiper(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class CreerBaliseContext extends InstructionContext {
		public Token nom;
		public TerminalNode ID() { return getToken(CommandesParser.ID, 0); }
		public List<ParamBaliseContext> paramBalise() {
			return getRuleContexts(ParamBaliseContext.class);
		}
		public ParamBaliseContext paramBalise(int i) {
			return getRuleContext(ParamBaliseContext.class,i);
		}
		public CreerBaliseContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitCreerBalise(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class ChangerDeplacementContext extends InstructionContext {
		public Token nom;
		public SpecificationContext specification() {
			return getRuleContext(SpecificationContext.class,0);
		}
		public TerminalNode ID() { return getToken(CommandesParser.ID, 0); }
		public ChangerDeplacementContext(InstructionContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitChangerDeplacement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final InstructionContext instruction() throws RecognitionException {
		InstructionContext _localctx = new InstructionContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_instruction);
		int _la;
		try {
			setState(132);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,20,_ctx) ) {
			case 1:
				_localctx = new CreerSatelliteContext(_localctx);
				enterOuterAlt(_localctx, 1);
				{
				setState(20);
				match(T__0);
				setState(21);
				match(T__1);
				setState(22);
				((CreerSatelliteContext)_localctx).nom = match(ID);
				setState(26);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 6295552L) != 0)) {
					{
					{
					setState(23);
					paramSatellite();
					}
					}
					setState(28);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				setState(30);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(29);
					match(T__2);
					}
				}

				}
				break;
			case 2:
				_localctx = new CreerBaliseContext(_localctx);
				enterOuterAlt(_localctx, 2);
				{
				setState(32);
				match(T__0);
				setState(33);
				match(T__3);
				setState(34);
				((CreerBaliseContext)_localctx).nom = match(ID);
				setState(38);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 7342080L) != 0)) {
					{
					{
					setState(35);
					paramBalise();
					}
					}
					setState(40);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				setState(42);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(41);
					match(T__2);
					}
				}

				}
				break;
			case 3:
				_localctx = new SupprimerContext(_localctx);
				enterOuterAlt(_localctx, 3);
				{
				setState(44);
				match(T__4);
				setState(45);
				((SupprimerContext)_localctx).nom = match(ID);
				setState(47);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(46);
					match(T__2);
					}
				}

				}
				break;
			case 4:
				_localctx = new ViderContext(_localctx);
				enterOuterAlt(_localctx, 4);
				{
				setState(49);
				match(T__5);
				setState(51);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(50);
					match(T__2);
					}
				}

				}
				break;
			case 5:
				_localctx = new EquiperContext(_localctx);
				enterOuterAlt(_localctx, 5);
				{
				setState(53);
				match(T__6);
				setState(54);
				((EquiperContext)_localctx).nom = match(ID);
				setState(55);
				((EquiperContext)_localctx).ID = match(ID);
				((EquiperContext)_localctx).instruments.add(((EquiperContext)_localctx).ID);
				setState(60);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==T__7) {
					{
					{
					setState(56);
					match(T__7);
					setState(57);
					((EquiperContext)_localctx).ID = match(ID);
					((EquiperContext)_localctx).instruments.add(((EquiperContext)_localctx).ID);
					}
					}
					setState(62);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				setState(64);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(63);
					match(T__2);
					}
				}

				}
				break;
			case 6:
				_localctx = new DesequiperContext(_localctx);
				enterOuterAlt(_localctx, 6);
				{
				setState(66);
				match(T__8);
				setState(67);
				((DesequiperContext)_localctx).nom = match(ID);
				setState(68);
				((DesequiperContext)_localctx).ID = match(ID);
				((DesequiperContext)_localctx).instruments.add(((DesequiperContext)_localctx).ID);
				setState(73);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==T__7) {
					{
					{
					setState(69);
					match(T__7);
					setState(70);
					((DesequiperContext)_localctx).ID = match(ID);
					((DesequiperContext)_localctx).instruments.add(((DesequiperContext)_localctx).ID);
					}
					}
					setState(75);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				setState(77);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(76);
					match(T__2);
					}
				}

				}
				break;
			case 7:
				_localctx = new ChangerDeplacementContext(_localctx);
				enterOuterAlt(_localctx, 7);
				{
				setState(79);
				match(T__9);
				setState(80);
				((ChangerDeplacementContext)_localctx).nom = match(ID);
				setState(81);
				match(T__10);
				setState(82);
				specification();
				setState(84);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(83);
					match(T__2);
					}
				}

				}
				break;
			case 8:
				_localctx = new ChangerOrbiteContext(_localctx);
				enterOuterAlt(_localctx, 8);
				{
				setState(86);
				match(T__9);
				setState(87);
				((ChangerOrbiteContext)_localctx).nom = match(ID);
				setState(88);
				match(T__11);
				setState(89);
				specification();
				setState(91);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(90);
					match(T__2);
					}
				}

				}
				break;
			case 9:
				_localctx = new PlacerContext(_localctx);
				enterOuterAlt(_localctx, 9);
				{
				setState(93);
				match(T__12);
				setState(94);
				((PlacerContext)_localctx).nom = match(ID);
				setState(96); 
				_errHandler.sync(this);
				_la = _input.LA(1);
				do {
					{
					{
					setState(95);
					coordonnee();
					}
					}
					setState(98); 
					_errHandler.sync(this);
					_la = _input.LA(1);
				} while ( _la==T__20 || _la==T__21 );
				setState(101);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(100);
					match(T__2);
					}
				}

				}
				break;
			case 10:
				_localctx = new RemonterContext(_localctx);
				enterOuterAlt(_localctx, 10);
				{
				setState(103);
				match(T__13);
				setState(104);
				((RemonterContext)_localctx).nom = match(ID);
				setState(106);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(105);
					match(T__2);
					}
				}

				}
				break;
			case 11:
				_localctx = new ColorerContext(_localctx);
				enterOuterAlt(_localctx, 11);
				{
				setState(108);
				match(T__14);
				setState(109);
				((ColorerContext)_localctx).nom = match(ID);
				setState(110);
				((ColorerContext)_localctx).couleur = _input.LT(1);
				_la = _input.LA(1);
				if ( !(_la==ID || _la==COULEUR) ) {
					((ColorerContext)_localctx).couleur = (Token)_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				setState(112);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(111);
					match(T__2);
					}
				}

				}
				break;
			case 12:
				_localctx = new AvancerContext(_localctx);
				enterOuterAlt(_localctx, 12);
				{
				setState(114);
				match(T__15);
				setState(115);
				match(NOMBRE);
				setState(117);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(116);
					match(T__2);
					}
				}

				}
				break;
			case 13:
				_localctx = new RepeterContext(_localctx);
				enterOuterAlt(_localctx, 13);
				{
				setState(119);
				match(T__16);
				setState(120);
				match(NOMBRE);
				setState(121);
				match(T__17);
				setState(125);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 255714L) != 0)) {
					{
					{
					setState(122);
					instruction();
					}
					}
					setState(127);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				setState(128);
				match(T__18);
				setState(130);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==T__2) {
					{
					setState(129);
					match(T__2);
					}
				}

				}
				break;
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ParamSatelliteContext extends ParserRuleContext {
		public CoordonneeContext coordonnee() {
			return getRuleContext(CoordonneeContext.class,0);
		}
		public SpecificationContext specification() {
			return getRuleContext(SpecificationContext.class,0);
		}
		public ParamSatelliteContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_paramSatellite; }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitParamSatellite(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ParamSatelliteContext paramSatellite() throws RecognitionException {
		ParamSatelliteContext _localctx = new ParamSatelliteContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_paramSatellite);
		try {
			setState(137);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case T__20:
			case T__21:
				enterOuterAlt(_localctx, 1);
				{
				setState(134);
				coordonnee();
				}
				break;
			case T__11:
				enterOuterAlt(_localctx, 2);
				{
				setState(135);
				match(T__11);
				setState(136);
				specification();
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ParamBaliseContext extends ParserRuleContext {
		public CoordonneeContext coordonnee() {
			return getRuleContext(CoordonneeContext.class,0);
		}
		public TerminalNode NOMBRE() { return getToken(CommandesParser.NOMBRE, 0); }
		public SpecificationContext specification() {
			return getRuleContext(SpecificationContext.class,0);
		}
		public ParamBaliseContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_paramBalise; }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitParamBalise(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ParamBaliseContext paramBalise() throws RecognitionException {
		ParamBaliseContext _localctx = new ParamBaliseContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_paramBalise);
		try {
			setState(144);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case T__20:
			case T__21:
				enterOuterAlt(_localctx, 1);
				{
				setState(139);
				coordonnee();
				}
				break;
			case T__19:
				enterOuterAlt(_localctx, 2);
				{
				setState(140);
				match(T__19);
				setState(141);
				match(NOMBRE);
				}
				break;
			case T__10:
				enterOuterAlt(_localctx, 3);
				{
				setState(142);
				match(T__10);
				setState(143);
				specification();
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class CoordonneeContext extends ParserRuleContext {
		public Token axe;
		public TerminalNode NOMBRE() { return getToken(CommandesParser.NOMBRE, 0); }
		public CoordonneeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_coordonnee; }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitCoordonnee(this);
			else return visitor.visitChildren(this);
		}
	}

	public final CoordonneeContext coordonnee() throws RecognitionException {
		CoordonneeContext _localctx = new CoordonneeContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_coordonnee);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(146);
			((CoordonneeContext)_localctx).axe = _input.LT(1);
			_la = _input.LA(1);
			if ( !(_la==T__20 || _la==T__21) ) {
				((CoordonneeContext)_localctx).axe = (Token)_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(147);
			match(NOMBRE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class SpecificationContext extends ParserRuleContext {
		public TerminalNode ID() { return getToken(CommandesParser.ID, 0); }
		public List<TerminalNode> NOMBRE() { return getTokens(CommandesParser.NOMBRE); }
		public TerminalNode NOMBRE(int i) {
			return getToken(CommandesParser.NOMBRE, i);
		}
		public SpecificationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_specification; }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CommandesVisitor ) return ((CommandesVisitor<? extends T>)visitor).visitSpecification(this);
			else return visitor.visitChildren(this);
		}
	}

	public final SpecificationContext specification() throws RecognitionException {
		SpecificationContext _localctx = new SpecificationContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_specification);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(149);
			match(ID);
			setState(162);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==T__22) {
				{
				setState(150);
				match(T__22);
				setState(159);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==NOMBRE) {
					{
					setState(151);
					match(NOMBRE);
					setState(156);
					_errHandler.sync(this);
					_la = _input.LA(1);
					while (_la==T__7) {
						{
						{
						setState(152);
						match(T__7);
						setState(153);
						match(NOMBRE);
						}
						}
						setState(158);
						_errHandler.sync(this);
						_la = _input.LA(1);
					}
					}
				}

				setState(161);
				match(T__23);
				}
			}

			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	public static final String _serializedATN =
		"\u0004\u0001\u001d\u00a5\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001"+
		"\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004"+
		"\u0002\u0005\u0007\u0005\u0001\u0000\u0005\u0000\u000e\b\u0000\n\u0000"+
		"\f\u0000\u0011\t\u0000\u0001\u0000\u0001\u0000\u0001\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0005\u0001\u0019\b\u0001\n\u0001\f\u0001\u001c"+
		"\t\u0001\u0001\u0001\u0003\u0001\u001f\b\u0001\u0001\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0005\u0001%\b\u0001\n\u0001\f\u0001(\t\u0001"+
		"\u0001\u0001\u0003\u0001+\b\u0001\u0001\u0001\u0001\u0001\u0001\u0001"+
		"\u0003\u00010\b\u0001\u0001\u0001\u0001\u0001\u0003\u00014\b\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0005\u0001;\b"+
		"\u0001\n\u0001\f\u0001>\t\u0001\u0001\u0001\u0003\u0001A\b\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0005\u0001H\b"+
		"\u0001\n\u0001\f\u0001K\t\u0001\u0001\u0001\u0003\u0001N\b\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0003\u0001U\b"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0003"+
		"\u0001\\\b\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0004\u0001a\b\u0001"+
		"\u000b\u0001\f\u0001b\u0001\u0001\u0003\u0001f\b\u0001\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0003\u0001k\b\u0001\u0001\u0001\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0003\u0001q\b\u0001\u0001\u0001\u0001\u0001\u0001"+
		"\u0001\u0003\u0001v\b\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001"+
		"\u0001\u0005\u0001|\b\u0001\n\u0001\f\u0001\u007f\t\u0001\u0001\u0001"+
		"\u0001\u0001\u0003\u0001\u0083\b\u0001\u0003\u0001\u0085\b\u0001\u0001"+
		"\u0002\u0001\u0002\u0001\u0002\u0003\u0002\u008a\b\u0002\u0001\u0003\u0001"+
		"\u0003\u0001\u0003\u0001\u0003\u0001\u0003\u0003\u0003\u0091\b\u0003\u0001"+
		"\u0004\u0001\u0004\u0001\u0004\u0001\u0005\u0001\u0005\u0001\u0005\u0001"+
		"\u0005\u0001\u0005\u0005\u0005\u009b\b\u0005\n\u0005\f\u0005\u009e\t\u0005"+
		"\u0003\u0005\u00a0\b\u0005\u0001\u0005\u0003\u0005\u00a3\b\u0005\u0001"+
		"\u0005\u0000\u0000\u0006\u0000\u0002\u0004\u0006\b\n\u0000\u0002\u0002"+
		"\u0000\u0019\u0019\u001b\u001b\u0001\u0000\u0015\u0016\u00c4\u0000\u000f"+
		"\u0001\u0000\u0000\u0000\u0002\u0084\u0001\u0000\u0000\u0000\u0004\u0089"+
		"\u0001\u0000\u0000\u0000\u0006\u0090\u0001\u0000\u0000\u0000\b\u0092\u0001"+
		"\u0000\u0000\u0000\n\u0095\u0001\u0000\u0000\u0000\f\u000e\u0003\u0002"+
		"\u0001\u0000\r\f\u0001\u0000\u0000\u0000\u000e\u0011\u0001\u0000\u0000"+
		"\u0000\u000f\r\u0001\u0000\u0000\u0000\u000f\u0010\u0001\u0000\u0000\u0000"+
		"\u0010\u0012\u0001\u0000\u0000\u0000\u0011\u000f\u0001\u0000\u0000\u0000"+
		"\u0012\u0013\u0005\u0000\u0000\u0001\u0013\u0001\u0001\u0000\u0000\u0000"+
		"\u0014\u0015\u0005\u0001\u0000\u0000\u0015\u0016\u0005\u0002\u0000\u0000"+
		"\u0016\u001a\u0005\u0019\u0000\u0000\u0017\u0019\u0003\u0004\u0002\u0000"+
		"\u0018\u0017\u0001\u0000\u0000\u0000\u0019\u001c\u0001\u0000\u0000\u0000"+
		"\u001a\u0018\u0001\u0000\u0000\u0000\u001a\u001b\u0001\u0000\u0000\u0000"+
		"\u001b\u001e\u0001\u0000\u0000\u0000\u001c\u001a\u0001\u0000\u0000\u0000"+
		"\u001d\u001f\u0005\u0003\u0000\u0000\u001e\u001d\u0001\u0000\u0000\u0000"+
		"\u001e\u001f\u0001\u0000\u0000\u0000\u001f\u0085\u0001\u0000\u0000\u0000"+
		" !\u0005\u0001\u0000\u0000!\"\u0005\u0004\u0000\u0000\"&\u0005\u0019\u0000"+
		"\u0000#%\u0003\u0006\u0003\u0000$#\u0001\u0000\u0000\u0000%(\u0001\u0000"+
		"\u0000\u0000&$\u0001\u0000\u0000\u0000&\'\u0001\u0000\u0000\u0000\'*\u0001"+
		"\u0000\u0000\u0000(&\u0001\u0000\u0000\u0000)+\u0005\u0003\u0000\u0000"+
		"*)\u0001\u0000\u0000\u0000*+\u0001\u0000\u0000\u0000+\u0085\u0001\u0000"+
		"\u0000\u0000,-\u0005\u0005\u0000\u0000-/\u0005\u0019\u0000\u0000.0\u0005"+
		"\u0003\u0000\u0000/.\u0001\u0000\u0000\u0000/0\u0001\u0000\u0000\u0000"+
		"0\u0085\u0001\u0000\u0000\u000013\u0005\u0006\u0000\u000024\u0005\u0003"+
		"\u0000\u000032\u0001\u0000\u0000\u000034\u0001\u0000\u0000\u00004\u0085"+
		"\u0001\u0000\u0000\u000056\u0005\u0007\u0000\u000067\u0005\u0019\u0000"+
		"\u00007<\u0005\u0019\u0000\u000089\u0005\b\u0000\u00009;\u0005\u0019\u0000"+
		"\u0000:8\u0001\u0000\u0000\u0000;>\u0001\u0000\u0000\u0000<:\u0001\u0000"+
		"\u0000\u0000<=\u0001\u0000\u0000\u0000=@\u0001\u0000\u0000\u0000><\u0001"+
		"\u0000\u0000\u0000?A\u0005\u0003\u0000\u0000@?\u0001\u0000\u0000\u0000"+
		"@A\u0001\u0000\u0000\u0000A\u0085\u0001\u0000\u0000\u0000BC\u0005\t\u0000"+
		"\u0000CD\u0005\u0019\u0000\u0000DI\u0005\u0019\u0000\u0000EF\u0005\b\u0000"+
		"\u0000FH\u0005\u0019\u0000\u0000GE\u0001\u0000\u0000\u0000HK\u0001\u0000"+
		"\u0000\u0000IG\u0001\u0000\u0000\u0000IJ\u0001\u0000\u0000\u0000JM\u0001"+
		"\u0000\u0000\u0000KI\u0001\u0000\u0000\u0000LN\u0005\u0003\u0000\u0000"+
		"ML\u0001\u0000\u0000\u0000MN\u0001\u0000\u0000\u0000N\u0085\u0001\u0000"+
		"\u0000\u0000OP\u0005\n\u0000\u0000PQ\u0005\u0019\u0000\u0000QR\u0005\u000b"+
		"\u0000\u0000RT\u0003\n\u0005\u0000SU\u0005\u0003\u0000\u0000TS\u0001\u0000"+
		"\u0000\u0000TU\u0001\u0000\u0000\u0000U\u0085\u0001\u0000\u0000\u0000"+
		"VW\u0005\n\u0000\u0000WX\u0005\u0019\u0000\u0000XY\u0005\f\u0000\u0000"+
		"Y[\u0003\n\u0005\u0000Z\\\u0005\u0003\u0000\u0000[Z\u0001\u0000\u0000"+
		"\u0000[\\\u0001\u0000\u0000\u0000\\\u0085\u0001\u0000\u0000\u0000]^\u0005"+
		"\r\u0000\u0000^`\u0005\u0019\u0000\u0000_a\u0003\b\u0004\u0000`_\u0001"+
		"\u0000\u0000\u0000ab\u0001\u0000\u0000\u0000b`\u0001\u0000\u0000\u0000"+
		"bc\u0001\u0000\u0000\u0000ce\u0001\u0000\u0000\u0000df\u0005\u0003\u0000"+
		"\u0000ed\u0001\u0000\u0000\u0000ef\u0001\u0000\u0000\u0000f\u0085\u0001"+
		"\u0000\u0000\u0000gh\u0005\u000e\u0000\u0000hj\u0005\u0019\u0000\u0000"+
		"ik\u0005\u0003\u0000\u0000ji\u0001\u0000\u0000\u0000jk\u0001\u0000\u0000"+
		"\u0000k\u0085\u0001\u0000\u0000\u0000lm\u0005\u000f\u0000\u0000mn\u0005"+
		"\u0019\u0000\u0000np\u0007\u0000\u0000\u0000oq\u0005\u0003\u0000\u0000"+
		"po\u0001\u0000\u0000\u0000pq\u0001\u0000\u0000\u0000q\u0085\u0001\u0000"+
		"\u0000\u0000rs\u0005\u0010\u0000\u0000su\u0005\u001a\u0000\u0000tv\u0005"+
		"\u0003\u0000\u0000ut\u0001\u0000\u0000\u0000uv\u0001\u0000\u0000\u0000"+
		"v\u0085\u0001\u0000\u0000\u0000wx\u0005\u0011\u0000\u0000xy\u0005\u001a"+
		"\u0000\u0000y}\u0005\u0012\u0000\u0000z|\u0003\u0002\u0001\u0000{z\u0001"+
		"\u0000\u0000\u0000|\u007f\u0001\u0000\u0000\u0000}{\u0001\u0000\u0000"+
		"\u0000}~\u0001\u0000\u0000\u0000~\u0080\u0001\u0000\u0000\u0000\u007f"+
		"}\u0001\u0000\u0000\u0000\u0080\u0082\u0005\u0013\u0000\u0000\u0081\u0083"+
		"\u0005\u0003\u0000\u0000\u0082\u0081\u0001\u0000\u0000\u0000\u0082\u0083"+
		"\u0001\u0000\u0000\u0000\u0083\u0085\u0001\u0000\u0000\u0000\u0084\u0014"+
		"\u0001\u0000\u0000\u0000\u0084 \u0001\u0000\u0000\u0000\u0084,\u0001\u0000"+
		"\u0000\u0000\u00841\u0001\u0000\u0000\u0000\u00845\u0001\u0000\u0000\u0000"+
		"\u0084B\u0001\u0000\u0000\u0000\u0084O\u0001\u0000\u0000\u0000\u0084V"+
		"\u0001\u0000\u0000\u0000\u0084]\u0001\u0000\u0000\u0000\u0084g\u0001\u0000"+
		"\u0000\u0000\u0084l\u0001\u0000\u0000\u0000\u0084r\u0001\u0000\u0000\u0000"+
		"\u0084w\u0001\u0000\u0000\u0000\u0085\u0003\u0001\u0000\u0000\u0000\u0086"+
		"\u008a\u0003\b\u0004\u0000\u0087\u0088\u0005\f\u0000\u0000\u0088\u008a"+
		"\u0003\n\u0005\u0000\u0089\u0086\u0001\u0000\u0000\u0000\u0089\u0087\u0001"+
		"\u0000\u0000\u0000\u008a\u0005\u0001\u0000\u0000\u0000\u008b\u0091\u0003"+
		"\b\u0004\u0000\u008c\u008d\u0005\u0014\u0000\u0000\u008d\u0091\u0005\u001a"+
		"\u0000\u0000\u008e\u008f\u0005\u000b\u0000\u0000\u008f\u0091\u0003\n\u0005"+
		"\u0000\u0090\u008b\u0001\u0000\u0000\u0000\u0090\u008c\u0001\u0000\u0000"+
		"\u0000\u0090\u008e\u0001\u0000\u0000\u0000\u0091\u0007\u0001\u0000\u0000"+
		"\u0000\u0092\u0093\u0007\u0001\u0000\u0000\u0093\u0094\u0005\u001a\u0000"+
		"\u0000\u0094\t\u0001\u0000\u0000\u0000\u0095\u00a2\u0005\u0019\u0000\u0000"+
		"\u0096\u009f\u0005\u0017\u0000\u0000\u0097\u009c\u0005\u001a\u0000\u0000"+
		"\u0098\u0099\u0005\b\u0000\u0000\u0099\u009b\u0005\u001a\u0000\u0000\u009a"+
		"\u0098\u0001\u0000\u0000\u0000\u009b\u009e\u0001\u0000\u0000\u0000\u009c"+
		"\u009a\u0001\u0000\u0000\u0000\u009c\u009d\u0001\u0000\u0000\u0000\u009d"+
		"\u00a0\u0001\u0000\u0000\u0000\u009e\u009c\u0001\u0000\u0000\u0000\u009f"+
		"\u0097\u0001\u0000\u0000\u0000\u009f\u00a0\u0001\u0000\u0000\u0000\u00a0"+
		"\u00a1\u0001\u0000\u0000\u0000\u00a1\u00a3\u0005\u0018\u0000\u0000\u00a2"+
		"\u0096\u0001\u0000\u0000\u0000\u00a2\u00a3\u0001\u0000\u0000\u0000\u00a3"+
		"\u000b\u0001\u0000\u0000\u0000\u001a\u000f\u001a\u001e&*/3<@IMT[bejpu"+
		"}\u0082\u0084\u0089\u0090\u009c\u009f\u00a2";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}