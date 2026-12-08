package theatre

object V04Encore extends Lesson:
  val title = "04 — The script permits an encore; the audience decides"
  val explanation = "A known true policy guard disappears. The later audience decision and its branch-local duration calculation remain."
  def program = V03ResidualHelper.script(withKnownEncorePolicy = true)
  val optimizationVariants = List(
    "Retain both policy and audience conditions" -> Seq("rewriting", "cse", "fun-inline", "dce"),
    "Simplify the known policy" -> Seq("rewriting", "cse", "fun-inline", "dce", "simp-cond"))
