
%language "Java"
%define api.parser.class {FParser}
%define api.package {ru.lapolitia.parser}
%define api.parser.public
%define parse.error detailed

%code imports {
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
import ru.lapolitia.ast.NullLiteral;
import ru.lapolitia.ast.NumberLiteral;
import ru.lapolitia.ast.Program;
import ru.lapolitia.ast.QuoteExpr;
import ru.lapolitia.ast.Return;
import ru.lapolitia.ast.SetQ;
import ru.lapolitia.ast.While;
import ru.lapolitia.ast.Prog;
import ru.lapolitia.lexer.NumberToken;
}

%code {
    private Program astRoot;

    public Program getAstRoot() {
        return astRoot;
    }

    private static ListExpr append(ListExpr list, Expression expression) {
        List<Expression> elements = new ArrayList<>(list.elements());
        elements.add(expression);
        return new ListExpr(elements);
    }

    private static Program append(Program program, Expression expression) {
        List<Expression> expressions = new ArrayList<>(program.expressions());
        expressions.add(expression);
        return new Program(expressions);
    }

}

%token QUOTE SETQ FUNC LAMBDA PROG COND WHILE RETURN BREAK
%token LEFT_PAREN RIGHT_PAREN QUOTE_SYM
%token NULL
%token <NumberToken> NUMBER
%token <String> IDENTIFIER
%token <Boolean> TRUE FALSE

%type <Program> programOP_PLUS,
    OP_MINUS,
    OP_TIMES,
    OP_DIVIDE,
    HEAD,
    TAIL,
    CONS,
    EQUAL,
    NONEQUAL,
    LESS,
    LESSEQ,
    GREATER,
    GREATEREQ,

    ISINT,
    ISREAL,
    ISBOOL,
    ISNULL,
    ISATOM,
    ISLIST,

    AND,
    OR,
    XOR,
    NOT,
%type <Expression> element literal list
%type <QuoteExpr> quoted_element
%type <ListExpr> element_list_opt element_list parameter_list identifier_list_opt
%type <ListExpr> identifier_list element_sequence
%type <SetQ> setq_form
%type <Func> func_form
%type <Lambda> lambda_form
%type <Prog> prog_form
%type <Cond> cond_form
%type <While> while_form
%type <Return> return_form
%type <Break> break_form

%start program

%%

/* A program consists of one or more elements. */
program
    : element { astRoot = new Program(List.of($1)); $$ = astRoot; }
    | program element { astRoot = append($1, $2); $$ = astRoot; }
    ;

/* Atoms, literals, and lists are all elements. */
element
    : IDENTIFIER { $$ = new Identifier($1); }
    | literal { $$ = $1; }
    | list { $$ = $1; }
    | quoted_element { $$ = $1; }
    ;

/* Literals. The lexer may include the sign in NUMBER. */
literal
    : NUMBER { $$ = new NumberLiteral($1.value(), $1.isInt()); }
    | TRUE { $$ = new BooleanLiteral($1); }
    | FALSE { $$ = new BooleanLiteral($1); }
    | NULL { $$ = new NullLiteral(); }
    ;

/* Quote syntax: 'element or (quote element). */
quoted_element
    : QUOTE_SYM element { $$ = new QuoteExpr($2); }
    | LEFT_PAREN QUOTE element RIGHT_PAREN { $$ = new QuoteExpr($3); }
    ;

/* General lists and special forms. */
list
    : LEFT_PAREN element_list_opt RIGHT_PAREN { $$ = $2; }
    | setq_form { $$ = $1; }
    | func_form { $$ = $1; }
    | lambda_form { $$ = $1; }
    | prog_form { $$ = $1; }
    | cond_form { $$ = $1; }
    | while_form { $$ = $1; }
    | return_form { $$ = $1; }
    | break_form { $$ = $1; }
    ;

/* Zero or more elements, allowing () and (func-name ...). */
element_list_opt
    : %empty { $$ = new ListExpr(List.of()); }
    | element_list { $$ = $1; }
    ;

element_list
    : element { $$ = new ListExpr(List.of($1)); }
    | element_list element { $$ = append($1, $2); }
    ;

/* Special forms with their required argument counts. */
setq_form
        : LEFT_PAREN SETQ IDENTIFIER element RIGHT_PAREN
            { $$ = new SetQ(new Identifier($3), $4); }
    ;

func_form
        : LEFT_PAREN FUNC IDENTIFIER parameter_list element RIGHT_PAREN
            { $$ = new Func(new Identifier($3), $4, $5); }
    ;

lambda_form
        : LEFT_PAREN LAMBDA parameter_list element RIGHT_PAREN
            { $$ = new Lambda($3, $4); }
    ;

prog_form
        : LEFT_PAREN PROG parameter_list element_sequence RIGHT_PAREN
            { $$ = new Prog($3, $4); }
    ;

cond_form
        : LEFT_PAREN COND element element RIGHT_PAREN
            { $$ = new Cond($3, $4, Optional.empty()); }
        | LEFT_PAREN COND element element element RIGHT_PAREN
            { $$ = new Cond($3, $4, Optional.of($5)); }
    ;

while_form
        : LEFT_PAREN WHILE element element RIGHT_PAREN
            { $$ = new While($3, $4); }
    ;

return_form
        : LEFT_PAREN RETURN element RIGHT_PAREN
            { $$ = new Return($3); }
    ;

break_form
        : LEFT_PAREN BREAK RIGHT_PAREN
            { $$ = new Break(); }
    ;

/* Parameter/local-variable list: (x y z) or (). */
parameter_list
    : LEFT_PAREN identifier_list_opt RIGHT_PAREN { $$ = $2; }
    ;

identifier_list_opt
    : %empty { $$ = new ListExpr(List.of()); }
    | identifier_list { $$ = $1; }
    ;

identifier_list
    : IDENTIFIER { $$ = new ListExpr(List.of(new Identifier($1))); }
    | identifier_list IDENTIFIER { $$ = append($1, new Identifier($2)); }
    ;

/* Non-empty sequence of elements, used by prog. */
element_sequence
    : element { $$ = new ListExpr(List.of($1)); }
    | element_sequence element { $$ = append($1, $2); }
    ;

%%
