/* A Bison parser, made by GNU Bison 3.8.2.  */

/* Skeleton implementation for Bison LALR(1) parsers in Java

   Copyright (C) 2007-2015, 2018-2021 Free Software Foundation, Inc.

   This program is free software: you can redistribute it and/or modify
   it under the terms of the GNU General Public License as published by
   the Free Software Foundation, either version 3 of the License, or
   (at your option) any later version.

   This program is distributed in the hope that it will be useful,
   but WITHOUT ANY WARRANTY; without even the implied warranty of
   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
   GNU General Public License for more details.

   You should have received a copy of the GNU General Public License
   along with this program.  If not, see <https://www.gnu.org/licenses/>.  */

/* As a special exception, you may create a larger work that contains
   part or all of the Bison parser skeleton and distribute that work
   under terms of your choice, so long as that work isn't itself a
   parser generator using the skeleton or a modified version thereof
   as a parser skeleton.  Alternatively, if you modify or redistribute
   the parser skeleton itself, you may (at your option) remove this
   special exception, which will cause the skeleton and the resulting
   Bison output files to be licensed under the GNU General Public
   License without this special exception.

   This special exception was added by the Free Software Foundation in
   version 2.2 of Bison.  */

/* DO NOT RELY ON FEATURES THAT ARE NOT DOCUMENTED in the manual,
   especially those whose name start with YY_ or yy_.  They are
   private implementation details that can be changed or removed.  */

package ru.lapolitia.parser;



import java.text.MessageFormat;
import java.util.ArrayList;
/* "%code imports" blocks.  */
/* "bison/FParser.y":10  */

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ru.lapolitia.ast.BooleanLiteral;
import ru.lapolitia.ast.Break;
import ru.lapolitia.ast.Cond;
import ru.lapolitia.ast.Expression;
import ru.lapolitia.ast.Func;
import ru.lapolitia.ast.Identifier;
import ru.lapolitia.ast.Lambda;
import ru.lapolitia.ast.ListExpr;
import ru.lapolitia.ast.LocalBinding;
import ru.lapolitia.ast.NullLiteral;
import ru.lapolitia.ast.NumberLiteral;
import ru.lapolitia.ast.Program;
import ru.lapolitia.ast.QuoteExpr;
import ru.lapolitia.ast.Return;
import ru.lapolitia.ast.SetQ;
import ru.lapolitia.ast.While;
import ru.lapolitia.ast.Prog;
import ru.lapolitia.lexer.NumberToken;
import ru.lapolitia.lexer.SourcePosition;

/* "app/src/main/java/ru/lapolitia/parser/FParser.java":70  */

/**
 * A Bison parser, automatically generated from <tt>bison/FParser.y</tt>.
 *
 * @author LALR (1) parser skeleton written by Paolo Bonzini.
 */
public class FParser
{
  /** Version number for the Bison executable that generated this parser.  */
  public static final String bisonVersion = "3.8.2";

  /** Name of the skeleton that generated this parser.  */
  public static final String bisonSkeleton = "lalr1.java";



  /**
   * True if verbose error messages are enabled.
   */
  private boolean yyErrorVerbose = true;

  /**
   * Whether verbose error messages are enabled.
   */
  public final boolean getErrorVerbose() { return yyErrorVerbose; }

  /**
   * Set the verbosity of error messages.
   * @param verbose True to request verbose error messages.
   */
  public final void setErrorVerbose(boolean verbose)
  { yyErrorVerbose = verbose; }



  /**
   * A class defining a pair of positions.  Positions, defined by the
   * <code>ru.lapolitia.lexer.SourcePosition</code> class, denote a point in the input.
   * Locations represent a part of the input through the beginning
   * and ending positions.
   */
  public static class Location {
    /**
     * The first, inclusive, position in the range.
     */
    public ru.lapolitia.lexer.SourcePosition begin;

    /**
     * The first position beyond the range.
     */
    public ru.lapolitia.lexer.SourcePosition end;

    /**
     * Create a <code>Location</code> denoting an empty range located at
     * a given point.
     * @param loc The position at which the range is anchored.
     */
    public Location (ru.lapolitia.lexer.SourcePosition loc) {
      this.begin = this.end = loc;
    }

    /**
     * Create a <code>Location</code> from the endpoints of the range.
     * @param begin The first position included in the range.
     * @param end   The first position beyond the range.
     */
    public Location (ru.lapolitia.lexer.SourcePosition begin, ru.lapolitia.lexer.SourcePosition end) {
      this.begin = begin;
      this.end = end;
    }

    /**
     * Print a representation of the location.  For this to be correct,
     * <code>ru.lapolitia.lexer.SourcePosition</code> should override the <code>equals</code>
     * method.
     */
    public String toString() {
      if (begin.equals (end))
        return begin.toString();
      else
        return begin.toString() + "-" + end.toString();
    }
  }

  private Location yylloc(YYStack rhs, int n)
  {
    if (0 < n)
      return new Location(rhs.locationAt(n-1).begin, rhs.locationAt(0).end);
    else
      return new Location(rhs.locationAt(0).end);
  }

  public enum SymbolKind
  {
    S_YYEOF(0),                    /* "end of file"  */
    S_YYerror(1),                  /* error  */
    S_YYUNDEF(2),                  /* "invalid token"  */
    S_QUOTE(3),                    /* QUOTE  */
    S_SETQ(4),                     /* SETQ  */
    S_FUNC(5),                     /* FUNC  */
    S_LAMBDA(6),                   /* LAMBDA  */
    S_PROG(7),                     /* PROG  */
    S_COND(8),                     /* COND  */
    S_WHILE(9),                    /* WHILE  */
    S_RETURN(10),                  /* RETURN  */
    S_BREAK(11),                   /* BREAK  */
    S_LEFT_PAREN(12),              /* LEFT_PAREN  */
    S_RIGHT_PAREN(13),             /* RIGHT_PAREN  */
    S_QUOTE_SYM(14),               /* QUOTE_SYM  */
    S_NULL(15),                    /* NULL  */
    S_NUMBER(16),                  /* NUMBER  */
    S_IDENTIFIER(17),              /* IDENTIFIER  */
    S_TRUE(18),                    /* TRUE  */
    S_FALSE(19),                   /* FALSE  */
    S_YYACCEPT(20),                /* $accept  */
    S_program(21),                 /* program  */
    S_element(22),                 /* element  */
    S_literal(23),                 /* literal  */
    S_quoted_element(24),          /* quoted_element  */
    S_list(25),                    /* list  */
    S_element_list_opt(26),        /* element_list_opt  */
    S_element_list(27),            /* element_list  */
    S_setq_form(28),               /* setq_form  */
    S_func_form(29),               /* func_form  */
    S_lambda_form(30),             /* lambda_form  */
    S_prog_form(31),               /* prog_form  */
    S_cond_form(32),               /* cond_form  */
    S_while_form(33),              /* while_form  */
    S_return_form(34),             /* return_form  */
    S_break_form(35),              /* break_form  */
    S_parameter_list(36),          /* parameter_list  */
    S_local_binding_list(37),      /* local_binding_list  */
    S_local_binding_list_opt(38),  /* local_binding_list_opt  */
    S_local_binding_list_items(39), /* local_binding_list_items  */
    S_local_binding(40),           /* local_binding  */
    S_identifier_list_opt(41),     /* identifier_list_opt  */
    S_identifier_list(42),         /* identifier_list  */
    S_element_sequence(43);        /* element_sequence  */


    private final int yycode_;

    SymbolKind (int n) {
      this.yycode_ = n;
    }

    private static final SymbolKind[] values_ = {
      SymbolKind.S_YYEOF,
      SymbolKind.S_YYerror,
      SymbolKind.S_YYUNDEF,
      SymbolKind.S_QUOTE,
      SymbolKind.S_SETQ,
      SymbolKind.S_FUNC,
      SymbolKind.S_LAMBDA,
      SymbolKind.S_PROG,
      SymbolKind.S_COND,
      SymbolKind.S_WHILE,
      SymbolKind.S_RETURN,
      SymbolKind.S_BREAK,
      SymbolKind.S_LEFT_PAREN,
      SymbolKind.S_RIGHT_PAREN,
      SymbolKind.S_QUOTE_SYM,
      SymbolKind.S_NULL,
      SymbolKind.S_NUMBER,
      SymbolKind.S_IDENTIFIER,
      SymbolKind.S_TRUE,
      SymbolKind.S_FALSE,
      SymbolKind.S_YYACCEPT,
      SymbolKind.S_program,
      SymbolKind.S_element,
      SymbolKind.S_literal,
      SymbolKind.S_quoted_element,
      SymbolKind.S_list,
      SymbolKind.S_element_list_opt,
      SymbolKind.S_element_list,
      SymbolKind.S_setq_form,
      SymbolKind.S_func_form,
      SymbolKind.S_lambda_form,
      SymbolKind.S_prog_form,
      SymbolKind.S_cond_form,
      SymbolKind.S_while_form,
      SymbolKind.S_return_form,
      SymbolKind.S_break_form,
      SymbolKind.S_parameter_list,
      SymbolKind.S_local_binding_list,
      SymbolKind.S_local_binding_list_opt,
      SymbolKind.S_local_binding_list_items,
      SymbolKind.S_local_binding,
      SymbolKind.S_identifier_list_opt,
      SymbolKind.S_identifier_list,
      SymbolKind.S_element_sequence
    };

    static final SymbolKind get(int code) {
      return values_[code];
    }

    public final int getCode() {
      return this.yycode_;
    }

    /* YYNAMES_[SYMBOL-NUM] -- String name of the symbol SYMBOL-NUM.
       First, the terminals, then, starting at \a YYNTOKENS_, nonterminals.  */
    private static final String[] yynames_ = yynames_init();
  private static final String[] yynames_init()
  {
    return new String[]
    {
  "end of file", "error", "invalid token", "QUOTE", "SETQ", "FUNC",
  "LAMBDA", "PROG", "COND", "WHILE", "RETURN", "BREAK", "LEFT_PAREN",
  "RIGHT_PAREN", "QUOTE_SYM", "NULL", "NUMBER", "IDENTIFIER", "TRUE",
  "FALSE", "$accept", "program", "element", "literal", "quoted_element",
  "list", "element_list_opt", "element_list", "setq_form", "func_form",
  "lambda_form", "prog_form", "cond_form", "while_form", "return_form",
  "break_form", "parameter_list", "local_binding_list",
  "local_binding_list_opt", "local_binding_list_items", "local_binding",
  "identifier_list_opt", "identifier_list", "element_sequence", null
    };
  }

    /* The user-facing name of this symbol.  */
    public final String getName() {
      return yynames_[yycode_];
    }
  };


  /**
   * Communication interface between the scanner and the Bison-generated
   * parser <tt>FParser</tt>.
   */
  public interface Lexer {
    /* Token kinds.  */
    /** Token "end of file", to be returned by the scanner.  */
    static final int YYEOF = 0;
    /** Token error, to be returned by the scanner.  */
    static final int YYerror = 256;
    /** Token "invalid token", to be returned by the scanner.  */
    static final int YYUNDEF = 257;
    /** Token QUOTE, to be returned by the scanner.  */
    static final int QUOTE = 258;
    /** Token SETQ, to be returned by the scanner.  */
    static final int SETQ = 259;
    /** Token FUNC, to be returned by the scanner.  */
    static final int FUNC = 260;
    /** Token LAMBDA, to be returned by the scanner.  */
    static final int LAMBDA = 261;
    /** Token PROG, to be returned by the scanner.  */
    static final int PROG = 262;
    /** Token COND, to be returned by the scanner.  */
    static final int COND = 263;
    /** Token WHILE, to be returned by the scanner.  */
    static final int WHILE = 264;
    /** Token RETURN, to be returned by the scanner.  */
    static final int RETURN = 265;
    /** Token BREAK, to be returned by the scanner.  */
    static final int BREAK = 266;
    /** Token LEFT_PAREN, to be returned by the scanner.  */
    static final int LEFT_PAREN = 267;
    /** Token RIGHT_PAREN, to be returned by the scanner.  */
    static final int RIGHT_PAREN = 268;
    /** Token QUOTE_SYM, to be returned by the scanner.  */
    static final int QUOTE_SYM = 269;
    /** Token NULL, to be returned by the scanner.  */
    static final int NULL = 270;
    /** Token NUMBER, to be returned by the scanner.  */
    static final int NUMBER = 271;
    /** Token IDENTIFIER, to be returned by the scanner.  */
    static final int IDENTIFIER = 272;
    /** Token TRUE, to be returned by the scanner.  */
    static final int TRUE = 273;
    /** Token FALSE, to be returned by the scanner.  */
    static final int FALSE = 274;

    /** Deprecated, use YYEOF instead.  */
    public static final int EOF = YYEOF;

    /**
     * Method to retrieve the beginning position of the last scanned token.
     * @return the position at which the last scanned token starts.
     */
    ru.lapolitia.lexer.SourcePosition getStartPos();

    /**
     * Method to retrieve the ending position of the last scanned token.
     * @return the first position beyond the last scanned token.
     */
    ru.lapolitia.lexer.SourcePosition getEndPos();

    /**
     * Method to retrieve the semantic value of the last scanned token.
     * @return the semantic value of the last scanned token.
     */
    Object getLVal();

    /**
     * Entry point for the scanner.  Returns the token identifier corresponding
     * to the next token and prepares to return the semantic value
     * and beginning/ending positions of the token.
     * @return the token identifier corresponding to the next token.
     */
    int yylex() throws java.io.IOException;

    /**
     * Emit an error referring to the given locationin a user-defined way.
     *
     * @param loc The location of the element to which the
     *                error message is related.
     * @param msg The string for the error message.
     */
     void yyerror(Location loc, String msg);


  }


  /**
   * The object doing lexical analysis for us.
   */
  private Lexer yylexer;





  /**
   * Instantiates the Bison-generated parser.
   * @param yylexer The scanner that will supply tokens to the parser.
   */
  public FParser(Lexer yylexer)
  {

    this.yylexer = yylexer;

  }



  private int yynerrs = 0;

  /**
   * The number of syntax errors so far.
   */
  public final int getNumberOfErrors() { return yynerrs; }

  /**
   * Print an error message via the lexer.
   * Use a <code>null</code> location.
   * @param msg The error message.
   */
  public final void yyerror(String msg) {
      yylexer.yyerror((Location)null, msg);
  }

  /**
   * Print an error message via the lexer.
   * @param loc The location associated with the message.
   * @param msg The error message.
   */
  public final void yyerror(Location loc, String msg) {
      yylexer.yyerror(loc, msg);
  }

  /**
   * Print an error message via the lexer.
   * @param pos The position associated with the message.
   * @param msg The error message.
   */
  public final void yyerror(ru.lapolitia.lexer.SourcePosition pos, String msg) {
      yylexer.yyerror(new Location (pos), msg);
  }


  private final class YYStack {
    private int[] stateStack = new int[16];
    private Location[] locStack = new Location[16];
    private Object[] valueStack = new Object[16];

    public int size = 16;
    public int height = -1;

    public final void push(int state, Object value, Location loc) {
      height++;
      if (size == height) {
        int[] newStateStack = new int[size * 2];
        System.arraycopy(stateStack, 0, newStateStack, 0, height);
        stateStack = newStateStack;
        Location[] newLocStack = new Location[size * 2];
        System.arraycopy(locStack, 0, newLocStack, 0, height);
        locStack = newLocStack;

        Object[] newValueStack = new Object[size * 2];
        System.arraycopy(valueStack, 0, newValueStack, 0, height);
        valueStack = newValueStack;

        size *= 2;
      }

      stateStack[height] = state;
      locStack[height] = loc;
      valueStack[height] = value;
    }

    public final void pop() {
      pop(1);
    }

    public final void pop(int num) {
      // Avoid memory leaks... garbage collection is a white lie!
      if (0 < num) {
        java.util.Arrays.fill(valueStack, height - num + 1, height + 1, null);
        java.util.Arrays.fill(locStack, height - num + 1, height + 1, null);
      }
      height -= num;
    }

    public final int stateAt(int i) {
      return stateStack[height - i];
    }


    public final Location locationAt(int i) {
      return locStack[height - i];
    }

    public final Object valueAt(int i) {
      return valueStack[height - i];
    }

    // Print the state stack on the debug stream.
    public void print(java.io.PrintStream out) {
      out.print ("Stack now");

      for (int i = 0; i <= height; i++) {
        out.print(' ');
        out.print(stateStack[i]);
      }
      out.println();
    }
  }

  /**
   * Returned by a Bison action in order to stop the parsing process and
   * return success (<tt>true</tt>).
   */
  public static final int YYACCEPT = 0;

  /**
   * Returned by a Bison action in order to stop the parsing process and
   * return failure (<tt>false</tt>).
   */
  public static final int YYABORT = 1;



  /**
   * Returned by a Bison action in order to start error recovery without
   * printing an error message.
   */
  public static final int YYERROR = 2;

  /**
   * Internal return codes that are not supported for user semantic
   * actions.
   */
  private static final int YYERRLAB = 3;
  private static final int YYNEWSTATE = 4;
  private static final int YYDEFAULT = 5;
  private static final int YYREDUCE = 6;
  private static final int YYERRLAB1 = 7;
  private static final int YYRETURN = 8;


  private int yyerrstatus_ = 0;


  /**
   * Whether error recovery is being done.  In this state, the parser
   * reads token until it reaches a known state, and then restarts normal
   * operation.
   */
  public final boolean recovering ()
  {
    return yyerrstatus_ == 0;
  }

  /** Compute post-reduction state.
   * @param yystate   the current state
   * @param yysym     the nonterminal to push on the stack
   */
  private int yyLRGotoState(int yystate, int yysym) {
    int yyr = yypgoto_[yysym - YYNTOKENS_] + yystate;
    if (0 <= yyr && yyr <= YYLAST_ && yycheck_[yyr] == yystate)
      return yytable_[yyr];
    else
      return yydefgoto_[yysym - YYNTOKENS_];
  }

  private int yyaction(int yyn, YYStack yystack, int yylen)
  {
    /* If YYLEN is nonzero, implement the default value of the action:
       '$$ = $1'.  Otherwise, use the top of the stack.

       Otherwise, the following line sets YYVAL to garbage.
       This behavior is undocumented and Bison
       users should not rely upon it.  */
    Object yyval = (0 < yylen) ? yystack.valueAt(yylen - 1) : yystack.valueAt(0);
    Location yyloc = yylloc(yystack, yylen);

    switch (yyn)
      {
          case 2: /* program: element  */
  if (yyn == 2)
    /* "bison/FParser.y":91  */
              { astRoot = new Program(List.of(((Expression)(yystack.valueAt (0)))), yystack.locationAt (0).begin); yyval = astRoot; };
  break;


  case 3: /* program: program element  */
  if (yyn == 3)
    /* "bison/FParser.y":92  */
                      { astRoot = append(((Program)(yystack.valueAt (1))), ((Expression)(yystack.valueAt (0)))); yyval = astRoot; };
  break;


  case 4: /* element: IDENTIFIER  */
  if (yyn == 4)
    /* "bison/FParser.y":97  */
                 { yyval = new Identifier(((String)(yystack.valueAt (0))), yystack.locationAt (0).begin); };
  break;


  case 5: /* element: literal  */
  if (yyn == 5)
    /* "bison/FParser.y":98  */
              { yyval = ((Expression)(yystack.valueAt (0))); };
  break;


  case 6: /* element: list  */
  if (yyn == 6)
    /* "bison/FParser.y":99  */
           { yyval = ((Expression)(yystack.valueAt (0))); };
  break;


  case 7: /* element: quoted_element  */
  if (yyn == 7)
    /* "bison/FParser.y":100  */
                     { yyval = ((QuoteExpr)(yystack.valueAt (0))); };
  break;


  case 8: /* literal: NUMBER  */
  if (yyn == 8)
    /* "bison/FParser.y":105  */
             { yyval = new NumberLiteral(((NumberToken)(yystack.valueAt (0))).value(), ((NumberToken)(yystack.valueAt (0))).isInt(), yystack.locationAt (0).begin); };
  break;


  case 9: /* literal: TRUE  */
  if (yyn == 9)
    /* "bison/FParser.y":106  */
           { yyval = new BooleanLiteral(((Boolean)(yystack.valueAt (0))), yystack.locationAt (0).begin); };
  break;


  case 10: /* literal: FALSE  */
  if (yyn == 10)
    /* "bison/FParser.y":107  */
            { yyval = new BooleanLiteral(((Boolean)(yystack.valueAt (0))), yystack.locationAt (0).begin); };
  break;


  case 11: /* literal: NULL  */
  if (yyn == 11)
    /* "bison/FParser.y":108  */
           { yyval = new NullLiteral(yystack.locationAt (0).begin); };
  break;


  case 12: /* quoted_element: QUOTE_SYM element  */
  if (yyn == 12)
    /* "bison/FParser.y":113  */
                        { yyval = new QuoteExpr(((Expression)(yystack.valueAt (0))), yystack.locationAt (1).begin); };
  break;


  case 13: /* quoted_element: LEFT_PAREN QUOTE element RIGHT_PAREN  */
  if (yyn == 13)
    /* "bison/FParser.y":114  */
                                           { yyval = new QuoteExpr(((Expression)(yystack.valueAt (1))), yystack.locationAt (3).begin); };
  break;


  case 14: /* list: LEFT_PAREN element_list_opt RIGHT_PAREN  */
  if (yyn == 14)
    /* "bison/FParser.y":119  */
                                              { yyval = ((ListExpr)(yystack.valueAt (1))); };
  break;


  case 15: /* list: setq_form  */
  if (yyn == 15)
    /* "bison/FParser.y":120  */
                { yyval = ((SetQ)(yystack.valueAt (0))); };
  break;


  case 16: /* list: func_form  */
  if (yyn == 16)
    /* "bison/FParser.y":121  */
                { yyval = ((Func)(yystack.valueAt (0))); };
  break;


  case 17: /* list: lambda_form  */
  if (yyn == 17)
    /* "bison/FParser.y":122  */
                  { yyval = ((Lambda)(yystack.valueAt (0))); };
  break;


  case 18: /* list: prog_form  */
  if (yyn == 18)
    /* "bison/FParser.y":123  */
                { yyval = ((Prog)(yystack.valueAt (0))); };
  break;


  case 19: /* list: cond_form  */
  if (yyn == 19)
    /* "bison/FParser.y":124  */
                { yyval = ((Cond)(yystack.valueAt (0))); };
  break;


  case 20: /* list: while_form  */
  if (yyn == 20)
    /* "bison/FParser.y":125  */
                 { yyval = ((While)(yystack.valueAt (0))); };
  break;


  case 21: /* list: return_form  */
  if (yyn == 21)
    /* "bison/FParser.y":126  */
                  { yyval = ((Return)(yystack.valueAt (0))); };
  break;


  case 22: /* list: break_form  */
  if (yyn == 22)
    /* "bison/FParser.y":127  */
                 { yyval = ((Break)(yystack.valueAt (0))); };
  break;


  case 23: /* element_list_opt: %empty  */
  if (yyn == 23)
    /* "bison/FParser.y":132  */
             { yyval = new ListExpr(List.of(), null); };
  break;


  case 24: /* element_list_opt: element_list  */
  if (yyn == 24)
    /* "bison/FParser.y":133  */
                   { yyval = ((ListExpr)(yystack.valueAt (0))); };
  break;


  case 25: /* element_list: element  */
  if (yyn == 25)
    /* "bison/FParser.y":137  */
              { yyval = new ListExpr(List.of(((Expression)(yystack.valueAt (0)))), yystack.locationAt (0).begin); };
  break;


  case 26: /* element_list: element_list element  */
  if (yyn == 26)
    /* "bison/FParser.y":138  */
                           { yyval = append(((ListExpr)(yystack.valueAt (1))), ((Expression)(yystack.valueAt (0)))); };
  break;


  case 27: /* setq_form: LEFT_PAREN SETQ IDENTIFIER element RIGHT_PAREN  */
  if (yyn == 27)
    /* "bison/FParser.y":144  */
            { yyval = new SetQ(new Identifier(((String)(yystack.valueAt (2))), yystack.locationAt (2).begin), ((Expression)(yystack.valueAt (1))), yystack.locationAt (4).begin); };
  break;


  case 28: /* func_form: LEFT_PAREN FUNC IDENTIFIER parameter_list element RIGHT_PAREN  */
  if (yyn == 28)
    /* "bison/FParser.y":149  */
            { yyval = new Func(new Identifier(((String)(yystack.valueAt (3))), yystack.locationAt (3).begin), ((ListExpr)(yystack.valueAt (2))), ((Expression)(yystack.valueAt (1))), yystack.locationAt (5).begin); };
  break;


  case 29: /* lambda_form: LEFT_PAREN LAMBDA parameter_list element RIGHT_PAREN  */
  if (yyn == 29)
    /* "bison/FParser.y":154  */
            { yyval = new Lambda(((ListExpr)(yystack.valueAt (2))), ((Expression)(yystack.valueAt (1))), yystack.locationAt (4).begin); };
  break;


  case 30: /* prog_form: LEFT_PAREN PROG local_binding_list element_sequence RIGHT_PAREN  */
  if (yyn == 30)
    /* "bison/FParser.y":159  */
            { yyval = new Prog(((List<LocalBinding>)(yystack.valueAt (2))), ((ListExpr)(yystack.valueAt (1))), yystack.locationAt (4).begin); };
  break;


  case 31: /* cond_form: LEFT_PAREN COND element element RIGHT_PAREN  */
  if (yyn == 31)
    /* "bison/FParser.y":164  */
            { yyval = new Cond(((Expression)(yystack.valueAt (2))), ((Expression)(yystack.valueAt (1))), Optional.empty(), yystack.locationAt (4).begin); };
  break;


  case 32: /* cond_form: LEFT_PAREN COND element element element RIGHT_PAREN  */
  if (yyn == 32)
    /* "bison/FParser.y":166  */
            { yyval = new Cond(((Expression)(yystack.valueAt (3))), ((Expression)(yystack.valueAt (2))), Optional.of(((Expression)(yystack.valueAt (1)))), yystack.locationAt (5).begin); };
  break;


  case 33: /* while_form: LEFT_PAREN WHILE element element RIGHT_PAREN  */
  if (yyn == 33)
    /* "bison/FParser.y":171  */
            { yyval = new While(((Expression)(yystack.valueAt (2))), ((Expression)(yystack.valueAt (1))), yystack.locationAt (4).begin); };
  break;


  case 34: /* return_form: LEFT_PAREN RETURN element RIGHT_PAREN  */
  if (yyn == 34)
    /* "bison/FParser.y":176  */
            { yyval = new Return(((Expression)(yystack.valueAt (1))), yystack.locationAt (3).begin); };
  break;


  case 35: /* break_form: LEFT_PAREN BREAK RIGHT_PAREN  */
  if (yyn == 35)
    /* "bison/FParser.y":181  */
            { yyval = new Break(yystack.locationAt (2).begin); };
  break;


  case 36: /* parameter_list: LEFT_PAREN identifier_list_opt RIGHT_PAREN  */
  if (yyn == 36)
    /* "bison/FParser.y":186  */
                                                 { yyval = ((ListExpr)(yystack.valueAt (1))); };
  break;


  case 37: /* local_binding_list: LEFT_PAREN local_binding_list_opt RIGHT_PAREN  */
  if (yyn == 37)
    /* "bison/FParser.y":191  */
                                                    { yyval = ((List<LocalBinding>)(yystack.valueAt (1))); };
  break;


  case 38: /* local_binding_list_opt: %empty  */
  if (yyn == 38)
    /* "bison/FParser.y":195  */
             { yyval = List.of(); };
  break;


  case 39: /* local_binding_list_opt: local_binding_list_items  */
  if (yyn == 39)
    /* "bison/FParser.y":196  */
                               { yyval = ((List<LocalBinding>)(yystack.valueAt (0))); };
  break;


  case 40: /* local_binding_list_items: local_binding  */
  if (yyn == 40)
    /* "bison/FParser.y":200  */
                    { yyval = List.of(((LocalBinding)(yystack.valueAt (0)))); };
  break;


  case 41: /* local_binding_list_items: local_binding_list_items local_binding  */
  if (yyn == 41)
    /* "bison/FParser.y":201  */
                                             { yyval = append(((List<LocalBinding>)(yystack.valueAt (1))), ((LocalBinding)(yystack.valueAt (0)))); };
  break;


  case 42: /* local_binding: IDENTIFIER  */
  if (yyn == 42)
    /* "bison/FParser.y":206  */
        { yyval = new LocalBinding(new Identifier(((String)(yystack.valueAt (0))), yystack.locationAt (0).begin), Optional.empty(), yystack.locationAt (0).begin); };
  break;


  case 43: /* local_binding: LEFT_PAREN IDENTIFIER element RIGHT_PAREN  */
  if (yyn == 43)
    /* "bison/FParser.y":208  */
        { yyval = new LocalBinding(new Identifier(((String)(yystack.valueAt (2))), yystack.locationAt (2).begin), Optional.of(((Expression)(yystack.valueAt (1)))), yystack.locationAt (3).begin); };
  break;


  case 44: /* identifier_list_opt: %empty  */
  if (yyn == 44)
    /* "bison/FParser.y":212  */
             { yyval = new ListExpr(List.of(), null); };
  break;


  case 45: /* identifier_list_opt: identifier_list  */
  if (yyn == 45)
    /* "bison/FParser.y":213  */
                      { yyval = ((ListExpr)(yystack.valueAt (0))); };
  break;


  case 46: /* identifier_list: IDENTIFIER  */
  if (yyn == 46)
    /* "bison/FParser.y":217  */
                 { yyval = new ListExpr(List.of(new Identifier(((String)(yystack.valueAt (0))), yystack.locationAt (0).begin)), yystack.locationAt (0).begin); };
  break;


  case 47: /* identifier_list: identifier_list IDENTIFIER  */
  if (yyn == 47)
    /* "bison/FParser.y":218  */
                                 { yyval = append(((ListExpr)(yystack.valueAt (1))), new Identifier(((String)(yystack.valueAt (0))), yystack.locationAt (0).begin)); };
  break;


  case 48: /* element_sequence: element  */
  if (yyn == 48)
    /* "bison/FParser.y":223  */
              { yyval = new ListExpr(List.of(((Expression)(yystack.valueAt (0)))), yystack.locationAt (0).begin); };
  break;


  case 49: /* element_sequence: element_sequence element  */
  if (yyn == 49)
    /* "bison/FParser.y":224  */
                               { yyval = append(((ListExpr)(yystack.valueAt (1))), ((Expression)(yystack.valueAt (0)))); };
  break;



/* "app/src/main/java/ru/lapolitia/parser/FParser.java":919  */

        default: break;
      }

    yystack.pop(yylen);
    yylen = 0;
    /* Shift the result of the reduction.  */
    int yystate = yyLRGotoState(yystack.stateAt(0), yyr1_[yyn]);
    yystack.push(yystate, yyval, yyloc);
    return YYNEWSTATE;
  }




  /**
   * Parse input from the scanner that was specified at object construction
   * time.  Return whether the end of the input was reached successfully.
   *
   * @return <tt>true</tt> if the parsing succeeds.  Note that this does not
   *          imply that there were no syntax errors.
   */
  public boolean parse() throws java.io.IOException

  {
    /* @$.  */
    Location yyloc;


    /* Lookahead token kind.  */
    int yychar = YYEMPTY_;
    /* Lookahead symbol kind.  */
    SymbolKind yytoken = null;

    /* State.  */
    int yyn = 0;
    int yylen = 0;
    int yystate = 0;
    YYStack yystack = new YYStack ();
    int label = YYNEWSTATE;


    /* The location where the error started.  */
    Location yyerrloc = null;

    /* Location. */
    Location yylloc = new Location (null, null);

    /* Semantic value of the lookahead.  */
    Object yylval = null;



    yyerrstatus_ = 0;
    yynerrs = 0;

    /* Initialize the stack.  */
    yystack.push (yystate, yylval, yylloc);



    for (;;)
      switch (label)
      {
        /* New state.  Unlike in the C/C++ skeletons, the state is already
           pushed when we come here.  */
      case YYNEWSTATE:

        /* Accept?  */
        if (yystate == YYFINAL_)
          return true;

        /* Take a decision.  First try without lookahead.  */
        yyn = yypact_[yystate];
        if (yyPactValueIsDefault (yyn))
          {
            label = YYDEFAULT;
            break;
          }

        /* Read a lookahead token.  */
        if (yychar == YYEMPTY_)
          {

            yychar = yylexer.yylex ();
            yylval = yylexer.getLVal();
            yylloc = new Location(yylexer.getStartPos(),
                                          yylexer.getEndPos());

          }

        /* Convert token to internal form.  */
        yytoken = yytranslate_ (yychar);

        if (yytoken == SymbolKind.S_YYerror)
          {
            // The scanner already issued an error message, process directly
            // to error recovery.  But do not keep the error token as
            // lookahead, it is too special and may lead us to an endless
            // loop in error recovery. */
            yychar = Lexer.YYUNDEF;
            yytoken = SymbolKind.S_YYUNDEF;
            yyerrloc = yylloc;
            label = YYERRLAB1;
          }
        else
          {
            /* If the proper action on seeing token YYTOKEN is to reduce or to
               detect an error, take that action.  */
            yyn += yytoken.getCode();
            if (yyn < 0 || YYLAST_ < yyn || yycheck_[yyn] != yytoken.getCode()) {
              label = YYDEFAULT;
            }

            /* <= 0 means reduce or error.  */
            else if ((yyn = yytable_[yyn]) <= 0)
              {
                if (yyTableValueIsError(yyn)) {
                  label = YYERRLAB;
                } else {
                  yyn = -yyn;
                  label = YYREDUCE;
                }
              }

            else
              {
                /* Shift the lookahead token.  */
                /* Discard the token being shifted.  */
                yychar = YYEMPTY_;

                /* Count tokens shifted since error; after three, turn off error
                   status.  */
                if (yyerrstatus_ > 0)
                  --yyerrstatus_;

                yystate = yyn;
                yystack.push(yystate, yylval, yylloc);
                label = YYNEWSTATE;
              }
          }
        break;

      /*-----------------------------------------------------------.
      | yydefault -- do the default action for the current state.  |
      `-----------------------------------------------------------*/
      case YYDEFAULT:
        yyn = yydefact_[yystate];
        if (yyn == 0)
          label = YYERRLAB;
        else
          label = YYREDUCE;
        break;

      /*-----------------------------.
      | yyreduce -- Do a reduction.  |
      `-----------------------------*/
      case YYREDUCE:
        yylen = yyr2_[yyn];
        label = yyaction(yyn, yystack, yylen);
        yystate = yystack.stateAt(0);
        break;

      /*------------------------------------.
      | yyerrlab -- here on detecting error |
      `------------------------------------*/
      case YYERRLAB:
        /* If not already recovering from an error, report this error.  */
        if (yyerrstatus_ == 0)
          {
            ++yynerrs;
            if (yychar == YYEMPTY_)
              yytoken = null;
            yyreportSyntaxError(new Context(this, yystack, yytoken, yylloc));
          }

        yyerrloc = yylloc;
        if (yyerrstatus_ == 3)
          {
            /* If just tried and failed to reuse lookahead token after an
               error, discard it.  */

            if (yychar <= Lexer.YYEOF)
              {
                /* Return failure if at end of input.  */
                if (yychar == Lexer.YYEOF)
                  return false;
              }
            else
              yychar = YYEMPTY_;
          }

        /* Else will try to reuse lookahead token after shifting the error
           token.  */
        label = YYERRLAB1;
        break;

      /*-------------------------------------------------.
      | errorlab -- error raised explicitly by YYERROR.  |
      `-------------------------------------------------*/
      case YYERROR:
        yyerrloc = yystack.locationAt (yylen - 1);
        /* Do not reclaim the symbols of the rule which action triggered
           this YYERROR.  */
        yystack.pop (yylen);
        yylen = 0;
        yystate = yystack.stateAt(0);
        label = YYERRLAB1;
        break;

      /*-------------------------------------------------------------.
      | yyerrlab1 -- common code for both syntax error and YYERROR.  |
      `-------------------------------------------------------------*/
      case YYERRLAB1:
        yyerrstatus_ = 3;       /* Each real token shifted decrements this.  */

        // Pop stack until we find a state that shifts the error token.
        for (;;)
          {
            yyn = yypact_[yystate];
            if (!yyPactValueIsDefault (yyn))
              {
                yyn += SymbolKind.S_YYerror.getCode();
                if (0 <= yyn && yyn <= YYLAST_
                    && yycheck_[yyn] == SymbolKind.S_YYerror.getCode())
                  {
                    yyn = yytable_[yyn];
                    if (0 < yyn)
                      break;
                  }
              }

            /* Pop the current state because it cannot handle the
             * error token.  */
            if (yystack.height == 0)
              return false;


            yyerrloc = yystack.locationAt (0);
            yystack.pop ();
            yystate = yystack.stateAt(0);
          }

        if (label == YYABORT)
          /* Leave the switch.  */
          break;


        /* Muck with the stack to setup for yylloc.  */
        yystack.push (0, null, yylloc);
        yystack.push (0, null, yyerrloc);
        yyloc = yylloc (yystack, 2);
        yystack.pop (2);

        /* Shift the error token.  */

        yystate = yyn;
        yystack.push (yyn, yylval, yyloc);
        label = YYNEWSTATE;
        break;

        /* Accept.  */
      case YYACCEPT:
        return true;

        /* Abort.  */
      case YYABORT:
        return false;
      }
}




  /**
   * Information needed to get the list of expected tokens and to forge
   * a syntax error diagnostic.
   */
  public static final class Context {
    Context(FParser parser, YYStack stack, SymbolKind token, Location loc) {
      yyparser = parser;
      yystack = stack;
      yytoken = token;
      yylocation = loc;
    }

    private FParser yyparser;
    private YYStack yystack;


    /**
     * The symbol kind of the lookahead token.
     */
    public final SymbolKind getToken() {
      return yytoken;
    }

    private SymbolKind yytoken;

    /**
     * The location of the lookahead.
     */
    public final Location getLocation() {
      return yylocation;
    }

    private Location yylocation;
    static final int NTOKENS = FParser.YYNTOKENS_;

    /**
     * Put in YYARG at most YYARGN of the expected tokens given the
     * current YYCTX, and return the number of tokens stored in YYARG.  If
     * YYARG is null, return the number of expected tokens (guaranteed to
     * be less than YYNTOKENS).
     */
    int getExpectedTokens(SymbolKind yyarg[], int yyargn) {
      return getExpectedTokens (yyarg, 0, yyargn);
    }

    int getExpectedTokens(SymbolKind yyarg[], int yyoffset, int yyargn) {
      int yycount = yyoffset;
      int yyn = yypact_[this.yystack.stateAt(0)];
      if (!yyPactValueIsDefault(yyn))
        {
          /* Start YYX at -YYN if negative to avoid negative
             indexes in YYCHECK.  In other words, skip the first
             -YYN actions for this state because they are default
             actions.  */
          int yyxbegin = yyn < 0 ? -yyn : 0;
          /* Stay within bounds of both yycheck and yytname.  */
          int yychecklim = YYLAST_ - yyn + 1;
          int yyxend = yychecklim < NTOKENS ? yychecklim : NTOKENS;
          for (int yyx = yyxbegin; yyx < yyxend; ++yyx)
            if (yycheck_[yyx + yyn] == yyx && yyx != SymbolKind.S_YYerror.getCode()
                && !yyTableValueIsError(yytable_[yyx + yyn]))
              {
                if (yyarg == null)
                  yycount += 1;
                else if (yycount == yyargn)
                  return 0; // FIXME: this is incorrect.
                else
                  yyarg[yycount++] = SymbolKind.get(yyx);
              }
        }
      if (yyarg != null && yycount == yyoffset && yyoffset < yyargn)
        yyarg[yycount] = null;
      return yycount - yyoffset;
    }
  }




  private int yysyntaxErrorArguments(Context yyctx, SymbolKind[] yyarg, int yyargn) {
    /* There are many possibilities here to consider:
       - If this state is a consistent state with a default action,
         then the only way this function was invoked is if the
         default action is an error action.  In that case, don't
         check for expected tokens because there are none.
       - The only way there can be no lookahead present (in tok) is
         if this state is a consistent state with a default action.
         Thus, detecting the absence of a lookahead is sufficient to
         determine that there is no unexpected or expected token to
         report.  In that case, just report a simple "syntax error".
       - Don't assume there isn't a lookahead just because this
         state is a consistent state with a default action.  There
         might have been a previous inconsistent state, consistent
         state with a non-default action, or user semantic action
         that manipulated yychar.  (However, yychar is currently out
         of scope during semantic actions.)
       - Of course, the expected token list depends on states to
         have correct lookahead information, and it depends on the
         parser not to perform extra reductions after fetching a
         lookahead from the scanner and before detecting a syntax
         error.  Thus, state merging (from LALR or IELR) and default
         reductions corrupt the expected token list.  However, the
         list is correct for canonical LR with one exception: it
         will still contain any token that will not be accepted due
         to an error action in a later state.
    */
    int yycount = 0;
    if (yyctx.getToken() != null)
      {
        if (yyarg != null)
          yyarg[yycount] = yyctx.getToken();
        yycount += 1;
        yycount += yyctx.getExpectedTokens(yyarg, 1, yyargn);
      }
    return yycount;
  }


  /**
   * Build and emit a "syntax error" message in a user-defined way.
   *
   * @param ctx  The context of the error.
   */
  private void yyreportSyntaxError(Context yyctx) {
      if (yyErrorVerbose) {
          final int argmax = 5;
          SymbolKind[] yyarg = new SymbolKind[argmax];
          int yycount = yysyntaxErrorArguments(yyctx, yyarg, argmax);
          String[] yystr = new String[yycount];
          for (int yyi = 0; yyi < yycount; ++yyi) {
              yystr[yyi] = yyarg[yyi].getName();
          }
          String yyformat;
          switch (yycount) {
              default:
              case 0: yyformat = "syntax error"; break;
              case 1: yyformat = "syntax error, unexpected {0}"; break;
              case 2: yyformat = "syntax error, unexpected {0}, expecting {1}"; break;
              case 3: yyformat = "syntax error, unexpected {0}, expecting {1} or {2}"; break;
              case 4: yyformat = "syntax error, unexpected {0}, expecting {1} or {2} or {3}"; break;
              case 5: yyformat = "syntax error, unexpected {0}, expecting {1} or {2} or {3} or {4}"; break;
          }
          yyerror(yyctx.yylocation, new MessageFormat(yyformat).format(yystr));
      } else {
          yyerror(yyctx.yylocation, "syntax error");
      }
  }

  /**
   * Whether the given <code>yypact_</code> value indicates a defaulted state.
   * @param yyvalue   the value to check
   */
  private static boolean yyPactValueIsDefault(int yyvalue) {
    return yyvalue == yypact_ninf_;
  }

  /**
   * Whether the given <code>yytable_</code>
   * value indicates a syntax error.
   * @param yyvalue the value to check
   */
  private static boolean yyTableValueIsError(int yyvalue) {
    return yyvalue == yytable_ninf_;
  }

  private static final byte yypact_ninf_ = -16;
  private static final byte yytable_ninf_ = -1;

/* YYPACT[STATE-NUM] -- Index in YYTABLE of the portion describing
   STATE-NUM.  */
  private static final byte[] yypact_ = yypact_init();
  private static final byte[] yypact_init()
  {
    return new byte[]
    {
      84,    68,    84,   -16,   -16,   -16,   -16,   -16,    37,   -16,
     -16,   -16,   -16,   -16,   -16,   -16,   -16,   -16,   -16,   -16,
     -16,    84,   -15,   -14,    -8,    -7,    84,    84,    84,     5,
     -16,     6,    84,   -16,   -16,   -16,     9,    84,    -8,   -11,
      84,     4,    84,    84,    84,    10,   -16,   -16,   -16,   -16,
      11,    84,   -16,    15,     0,    16,    13,   -16,    19,     4,
     -16,   -16,    -4,    76,    20,   -16,   -16,    21,   -16,   -16,
     -16,    84,   -16,   -16,   -16,   -16,   -16,    22,   -16,   -16,
      25,   -16,   -16
    };
  }

/* YYDEFACT[STATE-NUM] -- Default reduction number in state STATE-NUM.
   Performed when YYTABLE does not specify something else to do.  Zero
   means the default is an error.  */
  private static final byte[] yydefact_ = yydefact_init();
  private static final byte[] yydefact_init()
  {
    return new byte[]
    {
       0,    23,     0,    11,     8,     4,     9,    10,     0,     2,
       5,     7,     6,    15,    16,    17,    18,    19,    20,    21,
      22,     0,     0,     0,     0,     0,     0,     0,     0,     0,
      25,     0,    24,    12,     1,     3,     0,     0,     0,    44,
       0,    38,     0,     0,     0,     0,    35,    14,    26,    13,
       0,     0,    46,     0,    45,     0,     0,    42,     0,    39,
      40,    48,     0,     0,     0,    34,    27,     0,    36,    47,
      29,     0,    37,    41,    30,    49,    31,     0,    33,    28,
       0,    32,    43
    };
  }

/* YYPGOTO[NTERM-NUM].  */
  private static final byte[] yypgoto_ = yypgoto_init();
  private static final byte[] yypgoto_init()
  {
    return new byte[]
    {
     -16,   -16,    -1,   -16,   -16,   -16,   -16,   -16,   -16,   -16,
     -16,   -16,   -16,   -16,   -16,   -16,     2,   -16,   -16,   -16,
     -13,   -16,   -16,   -16
    };
  }

/* YYDEFGOTO[NTERM-NUM].  */
  private static final byte[] yydefgoto_ = yydefgoto_init();
  private static final byte[] yydefgoto_init()
  {
    return new byte[]
    {
       0,     8,     9,    10,    11,    12,    31,    32,    13,    14,
      15,    16,    17,    18,    19,    20,    40,    42,    58,    59,
      60,    53,    54,    62
    };
  }

/* YYTABLE[YYPACT[STATE-NUM]] -- What to do in state STATE-NUM.  If
   positive, shift that token.  If negative, reduce the rule whose
   number is the opposite.  If YYTABLE_NINF, syntax error.  */
  private static final byte[] yytable_ = yytable_init();
  private static final byte[] yytable_init()
  {
    return new byte[]
    {
      30,    33,    37,    38,    39,    41,    52,    35,     1,    74,
       2,     3,     4,     5,     6,     7,    56,    69,    46,    47,
      36,    57,    49,    65,    66,    43,    44,    45,    68,    70,
      71,    48,    72,    78,    79,    81,    50,    34,    82,    55,
      51,    61,    63,    64,     0,     0,    73,     0,     0,     1,
      67,     2,     3,     4,     5,     6,     7,     0,     0,     0,
       0,    75,    77,     0,     0,     0,     0,     0,     0,     0,
      80,    21,    22,    23,    24,    25,    26,    27,    28,    29,
       1,     0,     2,     3,     4,     5,     6,     7,     1,    76,
       2,     3,     4,     5,     6,     7,     1,     0,     2,     3,
       4,     5,     6,     7
    };
  }

private static final byte[] yycheck_ = yycheck_init();
  private static final byte[] yycheck_init()
  {
    return new byte[]
    {
       1,     2,    17,    17,    12,    12,    17,     8,    12,    13,
      14,    15,    16,    17,    18,    19,    12,    17,    13,    13,
      21,    17,    13,    13,    13,    26,    27,    28,    13,    13,
      17,    32,    13,    13,    13,    13,    37,     0,    13,    40,
      38,    42,    43,    44,    -1,    -1,    59,    -1,    -1,    12,
      51,    14,    15,    16,    17,    18,    19,    -1,    -1,    -1,
      -1,    62,    63,    -1,    -1,    -1,    -1,    -1,    -1,    -1,
      71,     3,     4,     5,     6,     7,     8,     9,    10,    11,
      12,    -1,    14,    15,    16,    17,    18,    19,    12,    13,
      14,    15,    16,    17,    18,    19,    12,    -1,    14,    15,
      16,    17,    18,    19
    };
  }

/* YYSTOS[STATE-NUM] -- The symbol kind of the accessing symbol of
   state STATE-NUM.  */
  private static final byte[] yystos_ = yystos_init();
  private static final byte[] yystos_init()
  {
    return new byte[]
    {
       0,    12,    14,    15,    16,    17,    18,    19,    21,    22,
      23,    24,    25,    28,    29,    30,    31,    32,    33,    34,
      35,     3,     4,     5,     6,     7,     8,     9,    10,    11,
      22,    26,    27,    22,     0,    22,    22,    17,    17,    12,
      36,    12,    37,    22,    22,    22,    13,    13,    22,    13,
      22,    36,    17,    41,    42,    22,    12,    17,    38,    39,
      40,    22,    43,    22,    22,    13,    13,    22,    13,    17,
      13,    17,    13,    40,    13,    22,    13,    22,    13,    13,
      22,    13,    13
    };
  }

/* YYR1[RULE-NUM] -- Symbol kind of the left-hand side of rule RULE-NUM.  */
  private static final byte[] yyr1_ = yyr1_init();
  private static final byte[] yyr1_init()
  {
    return new byte[]
    {
       0,    20,    21,    21,    22,    22,    22,    22,    23,    23,
      23,    23,    24,    24,    25,    25,    25,    25,    25,    25,
      25,    25,    25,    26,    26,    27,    27,    28,    29,    30,
      31,    32,    32,    33,    34,    35,    36,    37,    38,    38,
      39,    39,    40,    40,    41,    41,    42,    42,    43,    43
    };
  }

/* YYR2[RULE-NUM] -- Number of symbols on the right-hand side of rule RULE-NUM.  */
  private static final byte[] yyr2_ = yyr2_init();
  private static final byte[] yyr2_init()
  {
    return new byte[]
    {
       0,     2,     1,     2,     1,     1,     1,     1,     1,     1,
       1,     1,     2,     4,     3,     1,     1,     1,     1,     1,
       1,     1,     1,     0,     1,     1,     2,     5,     6,     5,
       5,     5,     6,     5,     4,     3,     3,     3,     0,     1,
       1,     2,     1,     4,     0,     1,     1,     2,     1,     2
    };
  }




  /* YYTRANSLATE_(TOKEN-NUM) -- Symbol number corresponding to TOKEN-NUM
     as returned by yylex, with out-of-bounds checking.  */
  private static final SymbolKind yytranslate_(int t)
  {
    // Last valid token kind.
    int code_max = 274;
    if (t <= 0)
      return SymbolKind.S_YYEOF;
    else if (t <= code_max)
      return SymbolKind.get(yytranslate_table_[t]);
    else
      return SymbolKind.S_YYUNDEF;
  }
  private static final byte[] yytranslate_table_ = yytranslate_table_init();
  private static final byte[] yytranslate_table_init()
  {
    return new byte[]
    {
       0,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     2,     2,     2,     2,
       2,     2,     2,     2,     2,     2,     1,     2,     3,     4,
       5,     6,     7,     8,     9,    10,    11,    12,    13,    14,
      15,    16,    17,    18,    19
    };
  }


  private static final int YYLAST_ = 103;
  private static final int YYEMPTY_ = -2;
  private static final int YYFINAL_ = 34;
  private static final int YYNTOKENS_ = 20;

/* Unqualified %code blocks.  */
/* "bison/FParser.y":35  */

    private Program astRoot;

    public Program getAstRoot() {
        return astRoot;
    }

    private static ListExpr append(ListExpr list, Expression expression) {
        List<Expression> elements = new ArrayList<>(list.elements());
        elements.add(expression);
        return new ListExpr(elements, list.position());
    }

    private static Program append(Program program, Expression expression) {
        List<Expression> expressions = new ArrayList<>(program.expressions());
        expressions.add(expression);
        return new Program(expressions, program.position());
    }

    private static List<LocalBinding> append(List<LocalBinding> bindings, LocalBinding binding) {
        List<LocalBinding> result = new ArrayList<>(bindings);
        result.add(binding);
        return result;
    }


/* "app/src/main/java/ru/lapolitia/parser/FParser.java":1599  */

}
/* "bison/FParser.y":227  */

