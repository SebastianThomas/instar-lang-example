package theatre

import instar.syntax.*
import instar.syntax.Expr.*

object V03ResidualHelper extends Lesson:
  val title = "03 — Retain a chorus helper, then inline it"
  val explanation = "Same play, but chorus is now a generated function. Inlining exposes arithmetic to CSE; DCE removes the unused helper."

  def program: Expr = script(withKnownEncorePolicy = false)

  // Later lessons reuse this exact script; only V04 adds the redundant policy guard.
  def script(withKnownEncorePolicy: Boolean): Expr =
    val prologue = EBinOp2("+", EBinOp2("+", ENum2(10), ENum2(20)), EVar("applause"))
    val chorus = ELift(ELam("a", EBinOp2("+", ENum2(60), EVar("a"))))
    def chorusCall = EApp2(EVar("chorus"), EVar("applause"))
    val requestedEncore = ECond2(EVar("encore"),
      EBinOp2("+", ENum2(20), EVar("applause")), ENum2(0))
    val extra =
      if withKnownEncorePolicy then ECond2(EBool2(true), requestedEncore, ENum2(0))
      else requestedEncore
    ELift(ELam("applause", ELift(ELam("encore",
      ELet("chorus", chorus,
        EBinOp2("+", EBinOp2("+", prologue, EBinOp2("+", chorusCall, chorusCall)), extra))))))

  val optimizationVariants = List(
    "CSE conservatively retains both calls" -> Seq("rewriting", "cse"),
    "Inline, renormalize, and share" -> Seq("rewriting", "cse", "fun-inline"),
    "Eliminate the unused helper" -> Seq("rewriting", "cse", "fun-inline", "dce"))
