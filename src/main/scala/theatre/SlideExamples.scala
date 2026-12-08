package theatre

import instar.syntax.*
import instar.syntax.Expr.*
import instar.syntax.Value.*
import instar.twocpsopt.eval

case class SlideExample(
    id: String, explanation: String, program: Expr,
    beforeFlags: Seq[String], afterFlags: Seq[String],
    cases: List[(Expr, Int)]):
  def before: Expr = Staging.residual(program, beforeFlags)
  def after: Expr = Staging.residual(program, afterFlags)

  def verify(): Unit =
    for code <- List(before, after); (input, expected) <- cases do
      assert(eval(EApp1(code, input))._1 == VNum(expected), s"$id: incorrect result for $input")
    assert(show(VCode(before)) != show(VCode(after)), s"$id: no visible transformation")

object SlideExamples:
  private def numbers(f: Int => Int) = (0 to 100).map(a => ENum1(a) -> f(a)).toList
  private val none = Seq.empty[String]

  // Each program isolates one part of the play. These are fragments, not the full duration.
  val folding = SlideExample("V01Script", "Fold the known prologue timing.",
    ELift(ELam("applause", EBinOp2("+",
      EBinOp2("+", ENum2(10), ENum2(20)), EVar("applause")))),
    none, Seq("rewriting"), numbers(a => (10 + 20) + a))

  val sharing = SlideExample("V02Composition", "Calculate the repeated chorus duration once; count it twice.",
    ELift(ELam("applause", EBinOp2("+",
      EBinOp2("+", ENum2(60), EVar("applause")),
      EBinOp2("+", ENum2(60), EVar("applause"))))),
    none, Seq("cse"), numbers(a => 2 * (60 + a)))

  val inlining = SlideExample("V03ResidualHelper", "Inline a chorus helper and remove its unused definition.",
    ELift(ELam("applause", EApp2(
      ELift(ELam("a", EBinOp2("+", ENum2(60), EVar("a")))), EVar("applause")))),
    none, Seq("fun-inline", "dce"), numbers(a => 60 + a))

  val conditional = SlideExample("V04Encore", "Remove the known permission check; retain the audience decision.",
    ELift(ELam("encore", ECond2(EBool2(true),
      ECond2(EVar("encore"), ENum2(20), ENum2(0)), ENum2(0)))),
    none, Seq("simp-cond", "dce"), List(EBool1(false) -> 0, EBool1(true) -> 20))

  val algebra = SlideExample("V05CollectedTimings", "Combine scene constants separated by unknown applause.",
    ELift(ELam("applause", EBinOp2("+", EBinOp2("+", ENum2(10), ENum2(20)),
      EBinOp2("+", ENum2(60), EVar("applause"))))),
    Seq("rewriting", "dce"), Seq("ps", "dce"), numbers(a => 90 + a))

  val hoisting = SlideExample("V06HoistedHelper", "Move the retained chorus helper outside the applause lambda.",
    inlining.program,
    none, Seq("lam-hoist"), numbers(a => 60 + a))

  val all = List(folding, sharing, inlining, conditional, algebra, hoisting)

  def main(args: Array[String]): Unit =
    require(args.length <= 1, "Usage: [V01Script|V02Composition|...]")
    val selected = args.headOption.fold(all)(id => all.filter(_.id == id))
    require(selected.nonEmpty, s"Unknown slide example: ${args.mkString}")
    selected.foreach { example =>
      example.verify()
      println(s"\n${example.id}: ${example.explanation}")
      println(s"Before:\n${show(VCode(example.before))}")
      println(s"After:\n${show(VCode(example.after))}")
    }
