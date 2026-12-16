import sbt.*

object Dependencies {

  val test: Seq[ModuleID] = Seq(
    "uk.gov.hmrc"   %% "performance-test-runner" % "6.3.0",
    "ch.qos.logback" % "logback-classic"         % "1.5.34"
  ).map(_ % Test)

}
