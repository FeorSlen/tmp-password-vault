package app.config

import pureconfig.*
import pureconfig.generic.derivation.default.*

case class DatabaseConfig(
  url:      String,
  user:     String,
  password: String,
  driver:   String
) derives ConfigReader

case class ServerConfig(
  host: String,
  port: Int
) derives ConfigReader

case class AppConfig(
  database:      DatabaseConfig,
  server:        ServerConfig,
  csvImportPath: Option[String] = None
) derives ConfigReader
