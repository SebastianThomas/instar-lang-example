package theatre

import instar.syntax.*
import instar.syntax.Expr.*

object V01Script extends Lesson:
  val title = "01 — A fixed script, a later audience"
  val explanation = "Choose the chorus count while generating the calculator. Each performance supplies applause and encore."

  def program: Expr =
    val generate = ELam("repeatChorus",
      ELift(ELam("applause",
        ELift(ELam("encore", {
          val prologue = EBinOp2("+",
            ELift(EBinOp1("+", ENum1(10), ENum1(20))),
            EVar("applause"))
          def chorus =
            EBinOp2("+", ENum2(60), EVar("applause"))
          val choruses = ECond1(EVar("repeatChorus"),
            EBinOp2("+", chorus, chorus), chorus)
          val extra = ECond2(EVar("encore"),
            EBinOp2("+", ENum2(20), EVar("applause")),
            ENum2(0))
          EBinOp2("+",
            EBinOp2("+", prologue, choruses), extra)
        })))))
    EApp1(generate, EBool1(true))

  val optimizationVariants = List(
    "Explicit staging" -> Seq.empty[String],
    "With rewriting" -> Seq("rewriting"))
