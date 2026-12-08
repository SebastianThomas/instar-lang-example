package pricing

import instar.syntax.*
import instar.syntax.Expr.*

object V01FixedFee extends Lesson:
  val title = "01 — Static policy, dynamic subtotal"
  val explanation = "A service fee consists of 2 + 3 units. Folding removes that addition from each quote."

  def program: Expr =
    ELift(
      ELam("subtotal",
        EBinOp2("+", 
          EVar("subtotal"), 
          EBinOp2("+", ENum2(2), ENum2(3)))))

  val optimizationVariants: List[(String, Seq[String])] = List("Let-insertion" -> Seq(), "Fold known arithmetic" -> Seq("rewriting"))

  def reference(subtotal: Int): Int = subtotal + 5
