package app.repository

import app.domain.Password
import app.http.dto.CreatePasswordRequest
import cats.effect.MonadCancelThrow
import doobie.*
import doobie.implicits.*
import doobie.postgres.implicits.*
import java.util.UUID

class PostgresPasswordRepository[F[_]: MonadCancelThrow](xa: Transactor[F])
    extends PasswordRepository[F]:

  def findAll: F[List[Password]] =
    sql"""
      SELECT id, name, url, username, password, created_at
      FROM passwords
    """.query[Password].to[List].transact(xa)

  def findById(id: UUID): F[Option[Password]] =
    sql"""
      SELECT id, name, url, username, password, created_at
      FROM passwords WHERE id = $id
    """.query[Password].option.transact(xa)

  def create(req: CreatePasswordRequest): F[Password] =
    sql"""
      INSERT INTO passwords (name, url, username, password)
      VALUES (${req.name}, ${req.url}, ${req.username}, ${req.password})
      RETURNING id, name, url, username, password, created_at
    """.query[Password].unique.transact(xa)

  def update(id: UUID, req: CreatePasswordRequest): F[Option[Password]] =
    // TODO: реализовать UPDATE ... RETURNING
    ???

  def delete(id: UUID): F[Boolean] =
    // TODO: реализовать DELETE и вернуть true если строка была удалена
    ???
