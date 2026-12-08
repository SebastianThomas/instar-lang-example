package theatre

object V06HoistedHelper extends Lesson:
  val title = "06 — Keep the chorus helper and hoist its definition"
  val explanation = "An alternative to inlining: move the helper outside the audience lambdas because it captures neither audience input."
  def program = V04Encore.program
  val optimizationVariants = List(
    "Helper remains inside the calculator" -> Seq("rewriting", "cse", "dce", "simp-cond"),
    "Hoist independent bindings (inlining disabled)" -> Seq("rewriting", "cse", "dce", "simp-cond", "lam-hoist"))
