package theatre

import instar.syntax.*
import instar.syntax.Expr.*
import instar.syntax.Value.VCode

object Playground:
  // (fun@2(x: Int@2) => (10 +@2 x) +@2 30)(5)@2
  def program: Expr =
    val x = EVar("x")
    val body = EBinOp2("+", EBinOp2("+", ENum2(10), x), ENum2(30))
    val function = ELift(ELam("x", body))
    EApp2(function, ENum2(5))

  def main(args: Array[String]): Unit =
    val code = Staging.residual(program, args.toSeq)
    println(show(VCode(code)))
