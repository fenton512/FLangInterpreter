
%language "Java"
%define api.parser.class {FParser}
%define api.package {ru.lapolitia.parser}
%define api.parser.public
%define parse.error detailed
%define api.position.type {ru.lapolitia.lexer.SourcePosition}
%locations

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
}

%code {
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

}

%token QUOTE SETQ FUNC LAMBDA PROG COND WHILE RETURN BREAK
%token LEFT_PAREN RIGHT_PAREN QUOTE_SYM
%token NULL
%token <NumberToken> NUMBER
%token <String> IDENTIFIER
%token <Boolean> TRUE FALSE

%type <Program> program
%type <Expression> element literal list
%type <QuoteExpr> quoted_element
%type <ListExpr> element_list_opt element_list parameter_list identifier_list_opt
%type <ListExpr> identifier_list element_sequence
%type <List<LocalBinding>> local_binding_list_opt local_binding_list local_binding_list_items
%type <LocalBinding> local_binding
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
    : element { astRoot = new Program(List.of($1), @1.begin); $$ = astRoot; }
    | program element { astRoot = append($1, $2); $$ = astRoot; }
    ;

/* Atoms, literals, and lists are all elements. */
element
    : IDENTIFIER { $$ = new Identifier($1, @1.begin); }
    | literal { $$ = $1; }
    | list { $$ = $1; }
    | quoted_element { $$ = $1; }
    ;

/* Literals. The lexer may include the sign in NUMBER. */
literal
    : NUMBER { $$ = new NumberLiteral($1.value(), $1.isInt(), @1.begin); }
    | TRUE { $$ = new BooleanLiteral($1, @1.begin); }
    | FALSE { $$ = new BooleanLiteral($1, @1.begin); }
    | NULL { $$ = new NullLiteral(@1.begin); }
    ;

/* Quote syntax: 'element or (quote element). */
quoted_element
    : QUOTE_SYM element { $$ = new QuoteExpr($2, @1.begin); }
    | LEFT_PAREN QUOTE element RIGHT_PAREN { $$ = new QuoteExpr($3, @1.begin); }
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
    : %empty { $$ = new ListExpr(List.of(), null); }
    | element_list { $$ = $1; }
    ;

element_list
    : element { $$ = new ListExpr(List.of($1), @1.begin); }
    | element_list element { $$ = append($1, $2); }
    ;

/* Special forms with their required argument counts. */
setq_form
        : LEFT_PAREN SETQ IDENTIFIER element RIGHT_PAREN
            { $$ = new SetQ(new Identifier($3, @3.begin), $4, @1.begin); }
    ;

func_form
        : LEFT_PAREN FUNC IDENTIFIER parameter_list element RIGHT_PAREN
            { $$ = new Func(new Identifier($3, @3.begin), $4, $5, @1.begin); }
    ;

lambda_form
        : LEFT_PAREN LAMBDA parameter_list element RIGHT_PAREN
            { $$ = new Lambda($3, $4, @1.begin); }
    ;

prog_form
        : LEFT_PAREN PROG local_binding_list element_sequence RIGHT_PAREN
            { $$ = new Prog($3, $4, @1.begin); }
    ;

cond_form
        : LEFT_PAREN COND element element RIGHT_PAREN
            { $$ = new Cond($3, $4, Optional.empty(), @1.begin); }
        | LEFT_PAREN COND element element element RIGHT_PAREN
            { $$ = new Cond($3, $4, Optional.of($5), @1.begin); }
    ;

while_form
        : LEFT_PAREN WHILE element element RIGHT_PAREN
            { $$ = new While($3, $4, @1.begin); }
    ;

return_form
        : LEFT_PAREN RETURN element RIGHT_PAREN
            { $$ = new Return($3, @1.begin); }
    ;

break_form
        : LEFT_PAREN BREAK RIGHT_PAREN
            { $$ = new Break(@1.begin); }
    ;

/* Parameter/local-variable list: (x y z) or (). */
parameter_list
    : LEFT_PAREN identifier_list_opt RIGHT_PAREN { $$ = $2; }
    ;

/* Prog local declarations: (x (y init-form) z) or (). */
local_binding_list
    : LEFT_PAREN local_binding_list_opt RIGHT_PAREN { $$ = $2; }
    ;

local_binding_list_opt
    : %empty { $$ = List.of(); }
    | local_binding_list_items { $$ = $1; }
    ;

local_binding_list_items
    : local_binding { $$ = List.of($1); }
    | local_binding_list_items local_binding { $$ = append($1, $2); }
    ;

local_binding
    : IDENTIFIER
        { $$ = new LocalBinding(new Identifier($1, @1.begin), Optional.empty(), @1.begin); }
    | LEFT_PAREN IDENTIFIER element RIGHT_PAREN
        { $$ = new LocalBinding(new Identifier($2, @2.begin), Optional.of($3), @1.begin); }
    ;

identifier_list_opt
    : %empty { $$ = new ListExpr(List.of(), null); }
    | identifier_list { $$ = $1; }
    ;

identifier_list
    : IDENTIFIER { $$ = new ListExpr(List.of(new Identifier($1, @1.begin)), @1.begin); }
    | identifier_list IDENTIFIER { $$ = append($1, new Identifier($2, @2.begin)); }
    ;

/* Non-empty sequence of elements, used by prog. */
element_sequence
    : element { $$ = new ListExpr(List.of($1), @1.begin); }
    | element_sequence element { $$ = append($1, $2); }
    ;

%%
