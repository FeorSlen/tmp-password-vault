package app.service

import app.domain.Password
import app.http.dto.CreatePasswordRequest
import app.repository.PasswordRepository
import java.util.UUID

// Слой бизнес-логики — здесь будет валидация, шифрование и т.д.
class PasswordService[F[_]](repo: PasswordRepository[F]):

  def getAll: F[List[Password]] =
    repo.findAll

  def getById(id: UUID): F[Option[Password]] =
    repo.findById(id)

  def create(req: CreatePasswordRequest): F[Password] =
    // TODO: зашифровать req.password перед сохранением
    repo.create(req)

  def update(id: UUID, req: CreatePasswordRequest): F[Option[Password]] =
    repo.update(id, req)

  def delete(id: UUID): F[Boolean] =
    repo.delete(id)
