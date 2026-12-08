package pricing

import instar.syntax.*
import instar.syntax.Expr.*

object V03HelperFunction extends Lesson:
  val title = "03 — Package the adjustment in a reusable function"
  val explanation = "Same price as version 02, expressed with a residual helper. Inlining exposes CSE; DCE removes the unused helper."

  def program: Expr = ELift(ELam("subtotal",
    ELet("adjust", ELift(ELam("amount",
      EBinOp2("+", EVar("amount"), EBinOp2("+", ENum2(2), ENum2(3))))),
      EBinOp2("+",
        EApp2(EVar("adjust"), EVar("subtotal")),
        EApp2(EVar("adjust"), EVar("subtotal"))))))

  val optimizationVariants = List(
    "Calls remain (CSE does not assume calls are pure)" -> Seq("rewriting", "cse"),
    "Inline and share arithmetic" -> Seq("rewriting", "cse", "fun-inline"),
    "Remove unused helper binding" -> Seq("rewriting", "cse", "fun-inline", "dce"))

  def reference(subtotal: Int): Int = 2 * (subtotal + 5)
