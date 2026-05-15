package app.db

import app.config.DatabaseConfig
import cats.effect.*
import doobie.hikari.HikariTransactor
import doobie.util.ExecutionContexts
import org.flywaydb.core.Flyway

object Database:

  // Пул соединений
  def transactor[F[_]: Async](cfg: DatabaseConfig): Resource[F, HikariTransactor[F]] =
    for
      ec <- ExecutionContexts.fixedThreadPool[F](8)
      xa <- HikariTransactor.newHikariTransactor[F](cfg.driver, cfg.url, cfg.user, cfg.password, ec)
    yield xa

  //миграции в src/main/resources/db/migration/ ну для проекта одна конкретная с созданием табличек
  def migrate(cfg: DatabaseConfig): IO[Unit] =
    IO {
      Flyway
        .configure()
        .dataSource(cfg.url, cfg.user, cfg.password)
        .load()
        .migrate()
    }.void
