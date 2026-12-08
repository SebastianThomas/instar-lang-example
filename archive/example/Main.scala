package example

import instar.syntax.*
import instar.syntax.Expr.*
import instar.twocpsopt.{Opt, eval}

object Main:

  /**
   * Build a residual scoring function for a weight known when the generator
   * runs.  The generated function still accepts its input at the later stage.
   *
   * score(input) = input * weight + input * weight + (1 + 2)
   */
  def scoringKernel(weight: Int): Expr =
    val weightedInput =
      EBinOp2("*", EVar("input"), ENum2(weight))

    ELift(
      ELam(
        "input",
        EBinOp2(
          "+",
          EBinOp2("+", weightedInput, weightedInput),
          EBinOp2("+", ENum2(1), ENum2(2))
        )
      )
    )

  private def generate(term: Expr, optimizations: String*): Value =
    Opt.disableAll
    Opt.enable(optimizations *)
    val (result, _) = eval(term)
    result

  def main(args: Array[String]): Unit =
    val weight = args.headOption.map(_.toInt).getOrElse(7)
    val sampleInput = args.drop(1).headOption.map(_.toInt).getOrElse(10)
    val kernel = scoringKernel(weight)

    val plain = generate(kernel)
    val optimized = generate(kernel, "rewriting", "cse", "dce")

    println(s"Generating a scoring function with static weight = $weight")
    println("\nWithout optional optimizations:")
    println(show(plain))
    println("\nWith constant folding, CSE, and DCE:")
    println(show(optimized))

    // ERun crosses back from code to a value.  Applying the residual lambda at
    // the static stage lets this small interpreter execute the generated code.
    val runGenerated =
      EApp1(ERun(kernel), ENum1(sampleInput))
    val result = generate(runGenerated, "rewriting", "cse", "dce")

    println(s"\nGenerated function applied to $sampleInput:")
    println(show(result))

