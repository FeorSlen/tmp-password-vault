package app

import app.config.AppConfig
import app.db.Database
import app.http.PasswordRoutes
import app.repository.PostgresPasswordRepository
import app.service.PasswordService
import cats.effect.*
import com.comcast.ip4s.*
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.server.middleware.Logger
import pureconfig.ConfigSource
import pureconfig.generic.derivation.default.*

object Main extends IOApp.Simple:

  def run: IO[Unit] =
    for
      cfg <- IO(ConfigSource.default.loadOrThrow[AppConfig])
      _   <- Database.migrate(cfg.database)
      _   <- serve(cfg).useForever
    yield ()

  private def serve(cfg: AppConfig): Resource[IO, Unit] =
    for
      xa <- Database.transactor[IO](cfg.database)

      // Сборка слоёв: repo → service → routes
      repo    = PostgresPasswordRepository[IO](xa)
      service = PasswordService[IO](repo)
      routes  = PasswordRoutes[IO](service).routes

      logged = Logger.httpRoutes(logHeaders = true, logBody = false)(routes)

      _ <- EmberServerBuilder
             .default[IO]
             .withHost(Host.fromString(cfg.server.host).getOrElse(host"0.0.0.0"))
             .withPort(Port.fromInt(cfg.server.port).getOrElse(port"8080"))
             .withHttpApp(logged.orNotFound)
             .build
    yield ()
