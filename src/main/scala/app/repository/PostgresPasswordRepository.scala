package app.repository

import app.domain.*
import app.http.dto.{CreatePasswordRequest, UpdatePasswordRequest}
import cats.effect.MonadCancelThrow
import cats.syntax.functor.*
import doobie.*
import doobie.implicits.*
import doobie.postgres.implicits.*
import doobie.util.fragments.whereAndOpt
import java.util.UUID

class PostgresPasswordRepository[F[_]: MonadCancelThrow](xa: Transactor[F]):

  private val select = fr"""
    SELECT id, password_name, login, password, comment, is_active, created_at
    FROM passwords
  """


  def findFiltered(f: PasswordFilter): F[List[ModelPassword]] =
    val filters = whereAndOpt(
      Some(fr"is_active = true"),
      f.name.map(n     => fr"password_name ILIKE ${s"%$n%"}"),
      f.login.map(l    => fr"login ILIKE ${s"%$l%"}"),
      f.password.map(p => fr"password ILIKE ${s"%$p%"}"),
      f.comment.map(c  => fr"comment ILIKE ${s"%$c%"}")
    )
    (select ++ filters ++ fr"ORDER BY password_name").query[ModelPassword].to[List].transact(xa)


  def findHistory: F[List[ModelPassword]] =
    (select ++ fr"WHERE is_active = false ORDER BY created_at DESC")
      .query[ModelPassword].to[List].transact(xa)


  def findById(id: UUID): F[Option[ModelPassword]] =
    sql"""
      SELECT id, password_name, login, password, comment, is_active, created_at
      FROM passwords WHERE id = $id
    """.query[ModelPassword].option.transact(xa)


  def create(req: CreatePasswordRequest): F[ModelPassword] =
    sql"""
      INSERT INTO passwords (password_name, login, password, comment)
      VALUES (${req.passwordName}, ${req.login}, ${req.password}, ${req.comment})
      RETURNING id, password_name, login, password, comment, is_active, created_at
    """.query[ModelPassword].unique.transact(xa)


  def update(id: UUID, req: UpdatePasswordRequest): F[Option[ModelPassword]] =
    val sets = List(
      req.passwordName.map(v => fr"password_name = $v"),
      req.login.map(v        => fr"login = $v"),
      req.password.map(v     => fr"password = $v"),
      req.comment.map(v      => fr"comment = $v")
    ).flatten

    if sets.isEmpty then findById(id)
    else
      val setClause = sets.reduce(_ ++ fr"," ++ _)
      (fr"UPDATE passwords SET" ++ setClause ++ fr"WHERE id = $id RETURNING id, password_name, login, password, comment, is_active, created_at")
        .query[ModelPassword].option.transact(xa)


  def deactivate(id: UUID): F[Boolean] =
    sql"""
      UPDATE passwords SET is_active = false WHERE id = $id AND is_active = true
    """.update.run.transact(xa).map(_ > 0)

  def delete(id: UUID): F[Boolean] =
    sql"""
      DELETE FROM passwords WHERE id = $id
    """.update.run.transact(xa).map(_ > 0)
