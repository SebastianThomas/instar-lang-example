package theatre

import instar.syntax.*
import instar.syntax.Expr.*
import instar.syntax.Value.*
import instar.twocpsopt.{Opt, eval}

/** Printing/execution shared by the lessons; no compiler implementation here. */
trait Lesson:
  def title: String
  def explanation: String
  def program: Expr
  def optimizationVariants: List[(String, Seq[String])]

  final def residual(flags: Seq[String]): Expr =
    Staging.residual(program, flags)

  final def execute(code: Expr, applause: Int, encore: Boolean): Int =
    Opt.disableAll
    // Apply the already generated closed AST, without running the generator again.
    eval(EApp1(EApp1(code, ENum1(applause)), EBool1(encore)))._1 match
      case VNum(seconds) => seconds
      case other => sys.error(s"Expected a duration, received $other")

  final def main(args: Array[String]): Unit =
    require(args.length <= 2, "Usage: [applauseSeconds] [true|false]")
    val applause = args.headOption.map(_.toInt).getOrElse(5)
    require(applause >= 0, "Applause duration must be non-negative")
    val encore = args.lift(1).map(_.toBoolean).getOrElse(true)
    println(s"\n$title\n$explanation")
    optimizationVariants.foreach { (label, flags) =>
      val code = residual(flags)
      val result = execute(code, applause, encore)
      assert(result == Play.duration(applause, encore), s"$label: incorrect duration")
      println(s"\n$label [${flags.mkString(", ")}]:\n${show(VCode(code))}")
      println(s"Duration(applause=$applause, encore=$encore) = $result seconds")
    }

object Play:
  // A direct specification shared by every version, independent of the staged AST.
  def duration(applause: Int, encore: Boolean): Int =
    val prologue = (10 + 20) + applause
    val chorus = 60 + applause
    val extra = if encore then 20 + applause else 0
    prologue + chorus + chorus + extra
