package theatre

import instar.syntax.*
import instar.syntax.Expr.*

object V02Composition extends Lesson:
  val title = "02 — Specialize scene, sequence, and twice"
  val explanation = "Nonrecursive higher-order combinators run at the first stage. The fixed script disappears; CSE shares the chorus duration."

  def program: Expr =
    // scene(seconds) = applause => seconds + applause
    // seconds is a first-stage integer; applause will be a code value.
    val scene = ELam("seconds", ELam("a",
      EBinOp2("+", ELift(EVar("seconds")), EVar("a"))))
    // sequence(left, right) = applause => left(applause) + right(applause)
    val sequence = ELam("left", ELam("right", ELam("a",
      EBinOp2("+", EApp1(EVar("left"), EVar("a")), EApp1(EVar("right"), EVar("a"))))))
    // twice(part) = sequence(part, part); no recursion.
    val twice = ELam("part", EApp1(EApp1(EVar("sequence"), EVar("part")), EVar("part")))
    val mainAct = EApp1(
      EApp1(EVar("sequence"), EApp1(EVar("scene"), EBinOp1("+", ENum1(10), ENum1(20)))),
      EApp1(EVar("twice"), EApp1(EVar("scene"), ENum1(60))))

    ELet("scene", scene,
      ELet("sequence", sequence,
        ELet("twice", twice,
          ELet("mainAct", mainAct,
            ELift(ELam("applause", ELift(ELam("encore",
              EBinOp2("+", EApp1(EVar("mainAct"), EVar("applause")),
                ECond2(EVar("encore"),
                  EApp1(EApp1(EVar("scene"), ENum1(20)), EVar("applause")),
                  ENum2(0)))))))))))

  val optimizationVariants = List(
    "Static composition (no residual inlining needed)" -> Seq.empty[String],
    "Share repeated chorus arithmetic" -> Seq("cse"))
