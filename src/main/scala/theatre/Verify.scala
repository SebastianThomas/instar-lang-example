package theatre

import instar.syntax.*
import instar.syntax.Expr.*

object Verify:
  private def count(e: Expr)(matches: Expr => Boolean): Int =
    (if matches(e) then 1 else 0) + e.productIterator.collect {
      case child: Expr => count(child)(matches)
    }.sum

  private def calls(e: Expr) = count(e) { case EApp(_, _, _) => true; case _ => false }
  private def lambdas(e: Expr) = count(e) { case ELam(_, _) => true; case _ => false }
  private def conditions(e: Expr) = count(e) { case ECond(_, _, _, _) => true; case _ => false }
  private def arithmetic(e: Expr) = count(e) { case EBinOp(_, _, _, _) => true; case _ => false }

  private def leadingLambdas(e: Expr): Int = e match
    case ELet(_, _: ELam, body) => 1 + leadingLambdas(body)
    case ELet(_, _, body) => leadingLambdas(body)
    case _ => 0

  def main(args: Array[String]): Unit =
    var checks = 0
    for lesson <- Tour.lessons; (label, flags) <- lesson.optimizationVariants do
      val code = lesson.residual(flags)
      for applause <- 0 to 100; encore <- List(false, true) do
        assert(lesson.execute(code, applause, encore) == Play.duration(applause, encore),
          s"${lesson.title} / $label / applause=$applause / encore=$encore")
        checks += 1

    def variants(lesson: Lesson) = lesson.optimizationVariants.map((_, flags) => lesson.residual(flags))
    val direct = variants(V01Script)
    assert(conditions(direct.head) == 1, "Only the audience's encore decision should survive generation")
    assert(direct.last == direct.head, "The explicit static prologue should need no folding")
    val composition = variants(V02Composition)
    assert(composition.forall(calls(_) == 0), "Static combinators must leave no function calls")
    assert(arithmetic(composition.last) < arithmetic(composition.head), "CSE must share chorus arithmetic")
    val helper = variants(V03ResidualHelper)
    assert(calls(helper.head) == 2 && calls(helper(1)) == 0, "Inlining must remove both helper calls")
    assert(lambdas(helper.last) < lambdas(helper(1)), "DCE must remove the unused helper")
    val encore = variants(V04Encore)
    assert(conditions(encore.head) == 2 && conditions(encore.last) == 1,
      "Only the audience conditional must survive simplification")
    val algebra = variants(V05CollectedTimings)
    assert(arithmetic(algebra.last) < arithmetic(algebra.head), "PS must simplify beyond local folding")
    val hoisting = variants(V06HoistedHelper)
    assert(leadingLambdas(hoisting.last) > leadingLambdas(hoisting.head),
      "Hoisting must move the helper outside the audience lambdas")
    CpsComparison.verify()
    SlideExamples.all.foreach(_.verify())
    println(s"Passed $checks duration checks, optimization-shape checks, cross-evaluator checks, and slide examples.")
