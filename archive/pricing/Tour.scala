package pricing

object Tour:
  val lessons: List[Lesson] = List(V01FixedFee, V02SharedCalculation, V03HelperFunction,
    V04ConditionalPolicy, V05ComposedFees, V06HoistedHelper)

  def main(args: Array[String]): Unit = lessons.foreach(_.main(args))

/** Regression checks against direct Scala specifications, including threshold boundaries. */
object Verify:
  def main(args: Array[String]): Unit =
    var checks = 0
    for lesson <- Tour.lessons; (label, flags) <- lesson.optimizationVariants do
      val code = lesson.residual(flags)
      for subtotal <- -2 to 202 do
        assert(lesson.execute(code, subtotal) == lesson.reference(subtotal),
          s"${lesson.title} / $label / $subtotal")
        checks += 1
    CpsComparison.verify()
    println(s"Passed $checks quote checks plus cross-evaluator checks.")
