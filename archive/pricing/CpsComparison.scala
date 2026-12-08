package pricing

/** Core-language companion to V04. All three evaluators use this identical AST. */
object CpsComparison:

  import instar.*
  import instar.Expr.*

  def program: Expr = ELift(ELam("subtotal",
    ELet("shipping",
      ECond2(EBinOp2(">=", EVar("subtotal"), ENum2(100)),
        ENum2(0), EBinOp2("+", ENum2(2), ENum2(3))),
      EBinOp2("+", EVar("subtotal"), EVar("shipping")))))

  val evaluators: List[(String, Expr => Value)] = List(
    "Stateful" -> (e => instar.wadlerfest.eval(e)),
    "1-CPS" -> (e => instar.onecps.eval(e)),
    "2-CPS" -> (e => instar.twocps.eval(e)))

  def verify(): Unit =
    val outputs = evaluators.map((_, run) => show(run(program)))
    assert(outputs.distinct.size == 1, "Evaluator outputs differ")
    for (name, run) <- evaluators; n <- List(0, 80, 99, 100, 101, 200) do
      assert(run(EApp1(ERun(program), ENum1(n))) == Value.VNum(n + (if n >= 100 then 0 else 5)), name)

  def main(args: Array[String]): Unit =
    verify()
    evaluators.foreach((name, run) => println(s"\n$name:\n${show(run(program))}"))
    println("Identical code and prices. See WALKTHROUGH.md for the different control flow.")
