./# FLangInterpreter
> by LaPolicia

# How to launch
You can use convenient `run.sh` script:
```shell
./run.sh  # prompt mode
./run.sh sc-examples/1.txt
```

Without flags the interpreter prints only the execution results. Use stage flags to
additionally print the intermediate outputs of the pipeline (flags can be combined):

| Flag | Long form | Output |
|------|-----------|--------|
| `-l` | `--lexer` | tokens produced by the lexer |
| `-p` | `--parser` | AST produced by the parser |
| `-s` | `--semantics` | optimized AST after semantic analysis |
| `-v` | `--verbose` | all stages (`-l -p -s`) |

```shell
./run.sh -l sc-examples/1.txt   # tokens + results
./run.sh -p -s sc-examples/1.txt # AST, optimized AST, results
./run.sh -lps sc-examples/1.txt  # combined short flags
```

In prompt mode the semantic stage is skipped (as is the semantic analysis itself), so `-s`
produces no output there.

# Code Formatting
***PLEASE*** use Spotless before commiting
```shell
./gradlew spotlessCheck  # show inconsistencies
./gradlew spotlessApply  # fix them
```
