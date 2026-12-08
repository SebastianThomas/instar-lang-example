package theatre

import instar.syntax.*
import instar.syntax.Value.*
import instar.twocpsopt.{Opt, eval}

/** Shared entry point for the full lessons and their small slide companions. */
object Staging:
  def residual(program: Expr, flags: Seq[String]): Expr =
    Opt.enable(flags*)
    try
      eval(program)._1 match
        case VCode(code) => code
        case other => sys.error(s"Expected generated code, received $other")
    finally Opt.disableAll
