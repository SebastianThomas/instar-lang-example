package pricing

import instar.syntax.*
import instar.syntax.Expr.*

object V06HoistedHelper extends Lesson:
  val title = "06 — Keep a helper, but move it outside the quote function"
  val explanation = "The helper depends only on its own argument and fixed policy. Hoisting moves its binding outside the per-quote lambda."

  def program: Expr = ELift(ELam("subtotal",
    ELet("shipping", ELift(ELam("amount",
      ECond2(EBinOp2(">=", EVar("amount"), ENum2(100)), ENum2(0), ENum2(5)))),
      EBinOp2("+", EVar("subtotal"), EApp2(EVar("shipping"), EVar("subtotal"))))))

  val optimizationVariants = List(
    "Helper inside quote" -> Seq("rewriting", "cse", "dce"),
    "Hoisted helper (inlining deliberately disabled)" -> Seq("rewriting", "cse", "dce", "lam-hoist"))

  def reference(subtotal: Int): Int = subtotal + (if subtotal >= 100 then 0 else 5)
