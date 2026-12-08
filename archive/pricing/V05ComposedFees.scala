package pricing

import instar.syntax.*
import instar.syntax.Expr.*

object V05ComposedFees extends Lesson:
  val title = "05 — Compose fee rules with partially static arithmetic"
  val explanation = "Handling adds 2, packaging adds 3. Ordinary folding cannot combine constants separated by the dynamic subtotal; the ring algebra can."

  def program: Expr =
    val shipping = ECond2(EBinOp2(">=", EVar("subtotal"), ENum2(100)), ENum2(0), ENum2(5))
    ELift(ELam("subtotal",
      ELet("shipping", shipping,
        EBinOp2("+", EVar("shipping"),
          EBinOp2("+", ENum2(2), EBinOp2("+", ENum2(3), EVar("subtotal")))))))

  val optimizationVariants = List(
    "Ordinary folding" -> Seq("rewriting", "cse", "dce"),
    "Normalize partially static arithmetic" -> Seq("rewriting", "cse", "dce", "ps"))

  def reference(subtotal: Int): Int = subtotal + 5 + (if subtotal >= 100 then 0 else 5)
