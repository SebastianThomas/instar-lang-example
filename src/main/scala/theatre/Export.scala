package theatre

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Path}
import instar.syntax.*
import instar.syntax.Value.*

/** Reproducible snapshots for diff and slides. Run from the repository root. */
object Export:
  private def write(path: Path, text: String): Unit =
    Files.createDirectories(path.getParent)
    Files.writeString(path, text.stripTrailing() + "\n", UTF_8)

  private def flags(values: Seq[String]): String =
    if values.isEmpty then "none (baseline staging)" else values.mkString(", ")

  def main(args: Array[String]): Unit =
    require(args.length <= 1, "Usage: [outputDirectory]")
    val directory = Path.of(args.headOption.getOrElse("outputs"))
    val index = new StringBuilder("# Generated theatre examples\n\n")
    index.append("Regenerate with `sbt 'runMain theatre.Export'`. These files are generated; edit the Scala sources instead.\n\n")
    index.append("`before` is each lesson's first optimization variant; `after` is its last. The baseline can already enable earlier optimizations.\n")
    index.append("All files, including the slide examples, use Instar's exact pretty-printer and fresh names. Suffixes may change when optimization removes bindings.\n\n")
    index.append("| Lesson / output files | Before flags | After flags |\n|---|---|---|\n")

    Tour.lessons.zip(SlideExamples.all).foreach { (lesson, slide) =>
      val variants = lesson.optimizationVariants.map { (label, options) =>
        (label, options, lesson.residual(options))
      }
      variants.foreach { (_, _, code) =>
        for encore <- List(false, true) do
          assert(lesson.execute(code, 5, encore) == Play.duration(5, encore))
      }
      write(directory.resolve(s"${slide.id}.before.txt"), show(VCode(variants.head._3)))
      write(directory.resolve(s"${slide.id}.after.txt"), show(VCode(variants.last._3)))
      // Preserve every step without putting labels/flags into the diffable code files.
      variants.zipWithIndex.foreach { case ((_, _, code), i) =>
        val number = f"${i + 1}%02d"
        write(directory.resolve(s"variants/${slide.id}.$number.txt"), show(VCode(code)))
      }
      index.append(s"| ${slide.id}: [before](${slide.id}.before.txt) / [after](${slide.id}.after.txt) | ${flags(variants.head._2)} | ${flags(variants.last._2)} |\n")
    }
    index.append("\n## Intermediate variants\n\n")
    Tour.lessons.zip(SlideExamples.all).foreach { (lesson, slide) =>
      lesson.optimizationVariants.zipWithIndex.foreach { case ((label, options), i) =>
        val number = f"${i + 1}%02d"
        index.append(s"- [${slide.id}.$number](variants/${slide.id}.$number.txt): $label — ${flags(options)}\n")
      }
    }
    index.append("\n## Small examples\n\nSee [SLIDES.md](SLIDES.md) and `slides/*.before.txt` / `slides/*.after.txt`. These isolate fragments of the play, not the full duration.\n")
    write(directory.resolve("README.md"), index.toString)

    val slides = new StringBuilder("# Small theatre examples for slides\n\n")
    slides.append("Generated from runnable ASTs in `src/main/scala/theatre/SlideExamples.scala`. The programs are small, but there is no line-count limit on their output.\n\n")
    slides.append("Every block uses Instar's original pretty-printer, preserving all generated lets, returned variables, scopes, and fresh names. Only the evaluator's selected optimizations can remove bindings; presentation performs no simplification. The files in `slides/raw/` are identical copies retained for existing links.\n\n")
    slides.append("These are small parts of the same theatre story. V02 isolates CSE after composition; run the full V02 lesson to demonstrate static specialization.\n\n")
    SlideExamples.all.foreach { example =>
      example.verify()
      val before = example.before
      val after = example.after
      write(directory.resolve(s"slides/${example.id}.before.txt"), show(VCode(before)))
      write(directory.resolve(s"slides/${example.id}.after.txt"), show(VCode(after)))
      write(directory.resolve(s"slides/raw/${example.id}.before.txt"), show(VCode(before)))
      write(directory.resolve(s"slides/raw/${example.id}.after.txt"), show(VCode(after)))
      slides.append(s"## ${example.id}\n\n${example.explanation}\n\n")
      slides.append(s"Before — ${flags(example.beforeFlags)}:\n\n```text\n${show(VCode(before))}\n```\n\n")
      slides.append(s"After — ${flags(example.afterFlags)}:\n\n```text\n${show(VCode(after))}\n```\n\n")
    }
    write(directory.resolve("SLIDES.md"), slides.toString)
    println(s"Exported six full before/after pairs, all intermediate variants, and six slide pairs to $directory")
