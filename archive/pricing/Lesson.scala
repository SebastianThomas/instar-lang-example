package pricing

import instar.syntax.*
import instar.syntax.Value.*
import instar.twocpsopt.{Opt, eval}

/** Shared presentation/execution only; each lesson owns its staged program. */
trait Lesson:
  def title: String

  def explanation: String

  def program: Expr

  def optimizationVariants: List[(String, Seq[String])]

  def reference(subtotal: Int): Int

  final def residual(flags: Seq[String]): Expr =
    Opt.enable(flags *) // enable replaces, rather than adds to, the flag set
    try
      eval(program)._1 match
        case VCode(code) => code
        case other => sys.error(s"Expected generated code, received $other")
    finally Opt.disableAll

  final def execute(code: Expr, subtotal: Int): Int =
    // Execute the already generated, closed residual AST. No regeneration.
    Opt.disableAll
    eval(EApp1(code, ENum1(subtotal)))._1 match
      case VNum(n) => n
      case other => sys.error(s"Expected a numeric quote, received $other")

  final def main(args: Array[String]): Unit =
    val subtotal = args.headOption.map(_.toInt).getOrElse(80)
    println(s"\n$title\n$explanation")
    optimizationVariants.foreach { (label, flags) =>
      val code = residual(flags)
      val result = execute(code, subtotal)
      assert(result == reference(subtotal), s"$label: wrong quote for $subtotal")
      println(s"\n$label [${flags.mkString(", ")}]:\n${show(VCode(code))}")
      println(s"Quote($subtotal) = $result")
    }
