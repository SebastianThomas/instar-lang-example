package theatre

object Tour:
  val lessons: List[Lesson] = List(V01Script, V02Composition, V03ResidualHelper,
    V04Encore, V05CollectedTimings, V06HoistedHelper)
  def main(args: Array[String]): Unit = lessons.foreach(_.main(args))
