package theatre

object V05CollectedTimings extends Lesson:
  val title = "05 — Collect known timings across unknown applause"
  val explanation = "The ring algebra combines 30 + applause + 2 * (60 + applause) into 150 + 3 * applause."
  def program = V04Encore.program
  val optimizationVariants = List(
    "Local folding, inlining, and sharing" -> Seq("rewriting", "cse", "fun-inline", "dce", "simp-cond"),
    "Normalize partially static arithmetic" -> Seq("rewriting", "cse", "fun-inline", "dce", "simp-cond", "ps"))
