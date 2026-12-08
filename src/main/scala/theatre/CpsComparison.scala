package theatre

/** The same play, expressed in the core AST shared by the early evaluators. */
object CpsComparison:
  import instar.*
  import instar.Expr.*

  def program: Expr =
    val prologue = EBinOp2("+", EBinOp2("+", ENum2(10), ENum2(20)), EVar("applause"))
    def chorus = EBinOp2("+", ENum2(60), EVar("applause"))
    val extra = ECond2(EVar("encore"),
      EBinOp2("+", ENum2(20), EVar("applause")), ENum2(0))
    ELift(ELam("applause", ELift(ELam("encore",
      EBinOp2("+", EBinOp2("+", prologue, EBinOp2("+", chorus, chorus)), extra)))))

  val evaluators: List[(String, Expr => Value)] = List(
    "Stateful" -> (e => instar.wadlerfest.eval(e)),
    "1-CPS" -> (e => instar.onecps.eval(e)),
    "2-CPS" -> (e => instar.twocps.eval(e)))

  def verify(): Unit =
    val outputs = evaluators.map((_, run) => show(run(program)))
    assert(outputs.distinct.size == 1, "Core evaluator outputs differ")
    for (name, run) <- evaluators; applause <- List(0, 1, 5, 30, 100); encore <- List(false, true) do
      val result = run(EApp1(EApp1(ERun(program), ENum1(applause)), EBool1(encore)))
      assert(result == Value.VNum(Play.duration(applause, encore)), name)

  def main(args: Array[String]): Unit =
    verify()
    evaluators.foreach((name, run) => println(s"\n$name:\n${show(run(program))}"))
    println("Identical core residual code and durations. See WALKTHROUGH.md for the continuation trace.")
