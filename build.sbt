val scala3Version = "3.8.0"

// The paper artifact is not published to Maven Central.  Use the authors'
// sbt project as a source dependency, pinned to the inspected ICFP 2026 commit.
lazy val instar = RootProject(
  uri("https://github.com/instar-lang/instar-lang.git#8b105035216df225ce76471bdacf02ecf3a45155")
)

lazy val root = project
  .in(file("."))
  .dependsOn(instar)
  .settings(
    name := "instar-lang-example",
    version := "0.1.0-SNAPSHOT",
    scalaVersion := scala3Version,
    Compile / run / mainClass := Some("theatre.Tour")
  )

