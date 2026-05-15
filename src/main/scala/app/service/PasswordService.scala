package app.service

import app.domain.*
import app.http.dto.{CreatePasswordRequest, UpdatePasswordRequest}
import app.repository.PostgresPasswordRepository
import cats.Monad
import cats.syntax.all.*
import java.util.UUID


class PasswordService[F[_]: Monad](repo: PostgresPasswordRepository[F]):

  def getAll(filter: PasswordFilter): F[List[ModelPassword]] =
    repo.findFiltered(filter)

  def getHistory: F[List[ModelPassword]] =
    repo.findHistory

  def getById(id: UUID): F[Option[ModelPassword]] =
    repo.findById(id)

  def create(req: CreatePasswordRequest): F[ModelPassword] =
    for
        existing <- repo.findFiltered(PasswordFilter(name = Some(req.passwordName), login = Some(req.login)))
        _        <- existing.traverse_(p => repo.deactivate(p.id))
        result   <- repo.create(req)
    yield result

  def update(id: UUID, req: UpdatePasswordRequest): F[Option[ModelPassword]] =
    if req.passwordName.isDefined || req.login.isDefined then
      for
        current <- repo.findById(id)
        result  <- current match
          case None => Monad[F].pure(None)
          case Some(old) =>
            val merged = CreatePasswordRequest(
              passwordName = req.passwordName.getOrElse(old.passwordName),
              login        = req.login.getOrElse(old.login),
              password     = req.password.getOrElse(old.password),
              comment      = req.comment.orElse(old.comment)
            )
            for
              _  <- repo.deactivate(id)
              p  <- create(merged)
            yield Some(p)
      yield result
    else
      repo.update(id, req)

  def delete(id: UUID): F[Boolean] =
    repo.delete(id)
