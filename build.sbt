val scala3Version = "3.3.3"

lazy val root = project
  .in(file("."))
  .settings(
    name         := "password-vault",
    version      := "0.1.0",
    scalaVersion := scala3Version,

    libraryDependencies ++= Seq(
      "org.http4s"             %% "http4s-ember-server"       % "0.23.27",
      "org.http4s"             %% "http4s-circe"              % "0.23.27",
      "org.http4s"             %% "http4s-dsl"                % "0.23.27",
      "io.circe"               %% "circe-generic"             % "0.14.7",
      "io.circe"               %% "circe-literal"             % "0.14.7",
      "org.tpolecat"           %% "doobie-core"               % "1.0.0-RC5",
      "org.tpolecat"           %% "doobie-postgres"           % "1.0.0-RC5",
      "org.tpolecat"           %% "doobie-hikari"             % "1.0.0-RC5",
      "com.github.pureconfig"  %% "pureconfig-core"           % "0.17.6",
      "com.github.pureconfig"  %% "pureconfig-cats-effect"    % "0.17.6",
      "org.flywaydb"           %  "flyway-core"               % "10.10.0",
      "org.flywaydb"           %  "flyway-database-postgresql" % "10.10.0",
      "org.typelevel"          %% "log4cats-slf4j"            % "2.6.0",
      "ch.qos.logback"         %  "logback-classic"           % "1.5.6",
    ),

    assembly / mainClass       := Some("app.Main"),
    assembly / assemblyJarName := "password-vault.jar",
    assembly / assemblyMergeStrategy := {
      case PathList("META-INF", "services", _*) => MergeStrategy.concat
      case PathList("META-INF", _*)             => MergeStrategy.discard
      case "reference.conf"                     => MergeStrategy.concat
      case _                                    => MergeStrategy.first
    },
  )
