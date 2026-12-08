package pricing

import instar.syntax.*
import instar.syntax.Expr.*

object V04ConditionalPolicy extends Lesson:
  val title = "04 — Threshold shipping and an optional policy"
  val explanation = "Shipping depends on the later subtotal. A known express toggle selects a residual helper; an unused audit calculation exercises DCE."

  def program: Expr =
    val shipping = ELift(ELam("amount",
      ECond2(EBinOp2(">=", EVar("amount"), ENum2(100)),
        ENum2(0), EBinOp2("+", ENum2(2), ENum2(3)))))
    ELift(ELam("subtotal",
      ELet("shipping", shipping,
        ELet("audit", EBinOp2("*", EVar("subtotal"), ENum2(99)),
          ELet("fee", ECond2(EBool2(false),
            EBinOp2("+", EApp2(EVar("shipping"), EVar("subtotal")), ENum2(20)),
            EApp2(EVar("shipping"), EVar("subtotal"))),
            EBinOp2("+", EVar("subtotal"), EVar("fee")))))))

  val optimizationVariants = List(
    "Inline helper, retain both conditionals" -> Seq("rewriting", "cse", "fun-inline"),
    "Simplify known condition" -> Seq("rewriting", "cse", "fun-inline", "simp-cond"),
    "Remove unused pure computations" -> Seq("rewriting", "cse", "fun-inline", "simp-cond", "dce"))

  def reference(subtotal: Int): Int = subtotal + (if subtotal >= 100 then 0 else 5)
