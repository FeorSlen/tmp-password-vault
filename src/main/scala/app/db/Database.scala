package app.db

import app.config.DatabaseConfig
import cats.effect.*
import doobie.hikari.HikariTransactor
import org.flywaydb.core.Flyway

object Database:

  // Пул соединений — живёт всё время работы приложения, отдаём через Resource
  def transactor[F[_]: Async](cfg: DatabaseConfig): Resource[F, HikariTransactor[F]] =
    HikariTransactor.newHikariTransactor[F](
      cfg.driver,
      cfg.url,
      cfg.user,
      cfg.password,
      scala.concurrent.ExecutionContext.global
    )

  // Flyway ищет миграции в src/main/resources/db/migration/
  def migrate(cfg: DatabaseConfig): IO[Unit] =
    IO {
      Flyway
        .configure()
        .dataSource(cfg.url, cfg.user, cfg.password)
        .load()
        .migrate()
    }.void
