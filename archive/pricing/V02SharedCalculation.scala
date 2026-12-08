package pricing

import instar.syntax.*
import instar.syntax.Expr.*

object V02SharedCalculation extends Lesson:
  val title = "02 — Two rules use the same adjusted subtotal"
  val explanation = "Two pricing components each use subtotal + serviceFee. CSE shares their calculation."

  def program: Expr =
    // 2 + 3 at compile time
    // def adjusted = EBinOp2("+", EVar("subtotal"), EBinOp2("+", ENum2(2), ENum2(3)))
    // 2 + 3 at runtime
    def adjusted = EBinOp2("+", EVar("subtotal"), ELift(EBinOp1("+", ENum2(2), ENum2(3))))

    ELift(ELam("subtotal", EBinOp2("+", adjusted, adjusted)))

  val optimizationVariants = List(
    "Let-insertion" -> Seq(),
    "Folding only" -> Seq("rewriting"),
    "Share duplicate arithmetic" -> Seq("rewriting", "cse"))

  def reference(subtotal: Int): Int = 2 * (subtotal + 5)
